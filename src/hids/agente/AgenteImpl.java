/* Clase que define el objeto remoto del agente. */

package hids.agente;

import java.io.File;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Set;

public class AgenteImpl extends UnicastRemoteObject implements IAgente {
    private String nombreAgente;
    private String ipLocal;
    private Set<String> ipsLocales;
    private File archivoSistema = new File("system.log");

    // Constructor para crear el objeto agente
    public AgenteImpl(String nombre, String ipLocal) throws RemoteException {
        super();
        this.nombreAgente = nombre;
        this.ipLocal = ipLocal;
        LinkedHashSet<String> tmp = recogerIpsLocales(ipLocal);
        this.ipsLocales = Collections.unmodifiableSet(tmp); // Es imprescindible que no se puedan modificar
    }

    // Este método es el encargado de ejecutar el cambio de permisos para fichero monitoreado en caso de que se detecte el ataque
    @Override
    public void ejecutarBloqueo(String ip) throws RemoteException {
        System.out.println("\n[ALERTA] Orden de bloqueo recibida del Servidor para " + nombreAgente + ".");
        System.err.println(">>> BLOQUEANDO ACCESO A LA IP: " + ip + " (este equipo=" + ipLocal + ")");
        if (ip == null) {
            System.out.println("[INFO] En este equipo no se aplica bloqueo de system.log (solo afecta a la IP indicada).");
            return;
        }
        if (coincideConEsteEquipo(ip) == false) {
            System.out.println("[INFO] En este equipo no se aplica bloqueo de system.log (solo afecta a la IP indicada).");
            return;
        }
        boolean ok = cambiarPermisoEscritura(false);
        if (ok == true) {
            System.out.println("system.log bloqueado para escritura [OK], canWrite=" + archivoSistema.canWrite());
        } else {
            System.out.println("No se pudo bloquear escritura de system.log");
        }
    }

    // Este método se utiliza tras orden del servidor para volver a cambiar los permisos del fichero monitoreado
    @Override
    public void ejecutarDesbloqueo(String ip) throws RemoteException {
        System.out.println("\n[INFO] Orden de desbloqueo recibida del Servidor para " + nombreAgente + ".");
        System.out.println(">>> PERMITIENDO DE NUEVO LA IP: " + ip + " (este equipo=" + ipLocal + ")");
        if (ip == null) {
            System.out.println("[INFO] En este equipo no se aplica desbloqueo de system.log (solo afecta a la IP indicada).");
            return;
        }
        if (coincideConEsteEquipo(ip) == false) {
            System.out.println("[INFO] En este equipo no se aplica desbloqueo de system.log (solo afecta a la IP indicada).");
            return;
        }
        boolean ok = cambiarPermisoEscritura(true);
        if (ok)
            System.out.println("system.log habilitado para escritura [OK], canWrite=" + archivoSistema.canWrite());
        else
            System.out.println("No se pudo habilitar escritura de system.log");
    }

    // Este método escanea las interfaces de red del equipo para almacenarlas en una lista
    private static LinkedHashSet<String> recogerIpsLocales(String ipPreferida) {
        LinkedHashSet<String> out = new LinkedHashSet<String>();
        if (ipPreferida != null) {
            if (ipPreferida.isBlank() == false)
                out.add(ipPreferida.trim());
        }
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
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
                        String ip = dir.getHostAddress();
                        if (ip != null) {
                            if (ip.startsWith("127.") == false)
                                out.add(ip);

                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out;
    }

    // Este método se usa para comprobar si el bloqueo se ha realizado al equipo donde está el agente en cuestión, es únicamente informativo
    private boolean coincideConEsteEquipo(String ip) {
        if (ip == null)
            return false;

        String objetivo = ip.trim();
        for (String local : ipsLocales) {
            if (objetivo.equals(local))
                return true;

        }
        try { //  Comprueba utilizando la clase InetAddress por si el texto no coincide exactamente
            InetAddress aObj = InetAddress.getByName(objetivo);
            for (String local : ipsLocales) {
                InetAddress aLoc = InetAddress.getByName(local);
                boolean iguales = aObj.equals(aLoc);
                if (iguales)
                    return true;

            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    // Este método es el encargado de cambiar los permisos del archivo monitoreado para protegerlo, "divide" el código según si SO es Windows o Linux
    private boolean cambiarPermisoEscritura(boolean permitir) {
        try {
            Path ruta = archivoSistema.toPath();
            if (Files.exists(ruta) == false)
                Files.createFile(ruta);

            String os = System.getProperty("os.name");
            os = os.toLowerCase();
            if (os.contains("win")) { // Comprueba si SO es Windows y establece permisos
                Files.setAttribute(ruta, "dos:readonly", !permitir);
                archivoSistema.setWritable(permitir, false);
                boolean escribible = Files.isWritable(ruta);
                if (permitir) {
                    if (escribible == false) {
                        System.err.println("[WARN] Tras desbloquear, el fichero sigue sin ser escribible (permisos NTFS / fichero abierto).");
                        return false;
                    }
                }
                if (permitir == false) {
                    if (escribible) {
                        System.err.println("[WARN] Tras bloquear, el fichero sigue siendo escribible.");
                        return false;
                    }
                }
                return true;
            }

            try { // Igual pero con SO Linux
                Set<PosixFilePermission> permisos = EnumSet.of(
                        PosixFilePermission.OWNER_READ,
                        PosixFilePermission.GROUP_READ,
                        PosixFilePermission.OTHERS_READ);
                if (permitir)
                    permisos.add(PosixFilePermission.OWNER_WRITE);

                Files.setPosixFilePermissions(ruta, permisos);
                return true;
            } catch (UnsupportedOperationException e) {
                boolean r = archivoSistema.setWritable(permitir, false);
                return r;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
