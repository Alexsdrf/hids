"""Prueba autocontenida del registro RMI, el sensor y las dos respuestas."""
import socket
import subprocess
import tempfile
import time
from pathlib import Path

root = Path(__file__).resolve().parents[1]


def esperar(path, texto):
    limite = time.monotonic() + 20
    while time.monotonic() < limite:
        if path.exists() and texto in path.read_text(errors="replace"):
            return
        time.sleep(0.1)
    raise RuntimeError(f"No se encontró {texto!r} en {path.name}")


with tempfile.TemporaryDirectory() as carpeta:
    tmp = Path(carpeta)
    with socket.socket() as sock:
        sock.bind(("127.0.0.1", 0))
        port = str(sock.getsockname()[1])
    subprocess.run(["javac", "-encoding", "UTF-8", "-d", str(tmp),
                    *map(str, (root / "src").rglob("*.java"))], check=True)
    procesos = []

    def iniciar(clase, nombre):
        log = tmp / nombre
        with log.open("wb") as salida:
            p = subprocess.Popen(
                ["java", "-cp", ".", clase, "127.0.0.1", port],
                cwd=tmp, stdin=subprocess.PIPE, stdout=salida,
                stderr=subprocess.STDOUT, text=True)
        procesos.append(p)
        return p, log

    try:
        servidor, central = iniciar("hids.servidor.ServidorCentral", "central.log")
        esperar(central, "registrado como HIDS_SERVER")
        _, agente = iniciar("hids.agente.MainAgente", "agente.log")
        esperar(agente, "Vigilando")
        evento = tmp / "system.log"
        limite = time.monotonic() + 5
        while not evento.exists() and time.monotonic() < limite:
            time.sleep(0.05)
        time.sleep(0.3)
        evento.write_text("ERROR_LOGIN demo\n")
        esperar(tmp / "log_seguridad.txt", "riesgo=8")
        esperar(agente, "Orden de bloqueo")
        servidor.stdin.write("permitir 127.0.0.1\n")
        servidor.stdin.flush()
        esperar(agente, "Orden de desbloqueo")
        print("OK: registro, evento de riesgo 8 y ambas llamadas de retorno")
    finally:
        for p in reversed(procesos):
            p.terminate()
            p.wait(timeout=10)
        if (tmp / "system.log").exists():
            (tmp / "system.log").chmod(0o600)
