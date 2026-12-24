/* Clase encargada de arrancar el agente. */

package hids.agente;

import hids.remoto.IGestorCentral;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.rmi.Naming;
import java.util.Enumeration;

public class MainAgente {

    public static void main(String[] args) {
        try {
             if (args.length > 2) {
                System.err.println("Se ha excedido el número de parámetros. Uso: java hids.agente.MainAgente [hostServidor] [puertoRegistro]");
                return;
            }

            // Configuración del servidor, indica donde esta
            String hostServidor = "localhost";
            int puertoRegistro = 1099;

            String env = System.getenv("HIDS_SERVER");
            if (env != null) {
                if (env.isBlank() == false) {
                    int idx = env.indexOf(':');
                    if (idx > 0) {
                        hostServidor = env.substring(0, idx).trim();
                        String partePuerto = env.substring(idx + 1).trim();
                        puertoRegistro = Integer.parseInt(partePuerto);
                    } else {
                        hostServidor = env.trim();
                    }
                }
            }

            if (args.length >= 1) {
                if (args[0].isBlank() == false)
                    hostServidor = args[0].trim();
            }
            if (args.length >= 2) {
                if (args[1].isBlank() == false)
                    puertoRegistro = Integer.parseInt(args[1].trim());
            }

            // Asignación del identificador del agente
            int n = siguienteNumeroAgente();
            String id = "Agente_" + n;
            String ipLocal = InetAddress.getByName(hostServidor).isLoopbackAddress()
                ? "127.0.0.1" : elegirIpPreferida();
            String url = "rmi://" + hostServidor + ":" + puertoRegistro + "/HIDS_SERVER";
            IGestorCentral servidor = (IGestorCentral) Naming.lookup(url);
            System.setProperty("java.rmi.server.hostname", ipLocal);
            AgenteImpl miAgenteRemoto = new AgenteImpl(id, ipLocal);

            // Registro del agente en el servidor
            servidor.registrarAgente(id, miAgenteRemoto);
            System.out.println("Agente registrado correctamente en el servidor central: " + id + " (IP " + ipLocal + ")");
            System.out.println("Conexion al gestor: " + url);

            // Instancia el sensor para monitoreo
            SensorLog sensor = new SensorLog(servidor, id, ipLocal);
            sensor.start();
        } catch (Exception e) {
            System.err.println("Error al arrancar el agente: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // En éste método se usa el archivo agente_counter.txt para identificar cuantos agentes se han creado a lo largo del tiempo
    // para añadir el nuevo que se está creado
    private static int siguienteNumeroAgente() throws Exception {
        Path rutaContador = Path.of("agente_counter.txt");
        int ultimo = 0;
        boolean existe = Files.exists(rutaContador);
        if (existe) {
            String texto = Files.readString(rutaContador, StandardCharsets.UTF_8);
            texto = texto.trim();
            if (texto.isEmpty() == false) {
                ultimo = Integer.parseInt(texto);
            }
        }
        int nuevo = ultimo + 1;
        String paraEscribir = String.valueOf(nuevo);
        Files.writeString(rutaContador, paraEscribir, StandardCharsets.UTF_8);
        return nuevo;
    }

    // Este método se encarga de encontrar la dirección IP que usará el agente para identificarse con servidor
    private static String elegirIpPreferida() throws Exception {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        String candidata192 = null;
        String candidata10 = null;
        String candidata172 = null;
        String candidataOtra = null;

        while (interfaces.hasMoreElements()) {
            NetworkInterface ni = interfaces.nextElement();
            if (ni.isUp() == false)
                continue;
            if (ni.isLoopback())
                continue;

            Enumeration<InetAddress> direcciones = ni.getInetAddresses();
            while (direcciones.hasMoreElements()) {
                InetAddress dir = direcciones.nextElement();
                if (dir instanceof Inet4Address) {
                } else {
                    continue;
                }
                String ip = dir.getHostAddress();
                if (ip.startsWith("127."))
                    continue;
                if (ip.startsWith("192.168."))
                    candidata192 = ip;
                else {
                    if (ip.startsWith("10."))
                        candidata10 = ip;
                    else {
                        if (estaEntre17216y31(ip))
                            candidata172 = ip;
                        else {
                            if (candidataOtra == null)
                                candidataOtra = ip;
                        }
                    }
                }
            }
        }

        if (candidata192 != null)
            return candidata192;
        if (candidata10 != null)
            return candidata10;
        if (candidata172 != null)
            return candidata172;
        if (candidataOtra != null)
            return candidataOtra;


        InetAddress lh = InetAddress.getLocalHost();
        return lh.getHostAddress();
    }

    // Este método valida si la dirección IP está entre rango 172.16.0.0 a 172.31.255.255
    private static boolean estaEntre17216y31(String ip) {
        if (ip.startsWith("172.") == false)
            return false;
        int p = ip.indexOf('.', 4);

        if (p < 0)
            return false;
        try {
            String trozo = ip.substring(4, p);
            int segundo = Integer.parseInt(trozo);
            if (segundo >= 16 && segundo <= 31)
                return true;
            return false;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
