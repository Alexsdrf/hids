/* Clase principal del servidor, arranca el registro RMI y arranca el sistema instanciando las entidades correspondientes. */

package hids.servidor;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;

public class ServidorCentral {

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Uso: java hids.servidor.ServidorCentral <IP_host> <puerto>");
            return;
        }

        String hostnamePublico = args[0].trim();
        int puerto = Integer.parseInt(args[1].trim());

        if (hostnamePublico.isBlank()) {
            System.err.println("El host no puede estar vacío.");
            return;
        }

        // Para que los agentes en otra máquina puedan identificar el servidor
        System.setProperty("java.rmi.server.hostname", hostnamePublico);
        System.out.println("java.rmi.server.hostname=" + hostnamePublico);

        try {
            LocateRegistry.createRegistry(puerto);
            System.out.println("Registro RMI creado en puerto " + puerto + " (mismo proceso que el servidor).");
        } catch (RemoteException e) {
            System.err.println("[ERROR RMI] Error de comunicación., puerto " + puerto + " ocupado.");
            e.printStackTrace();
            return;
        }

        try {
            // Instancia las entidades del escenario
            RegistroAgentesSeguro registro = new RegistroAgentesSeguro();
            GestorLogs logs = new GestorLogs();
            MotorDecisionHIDS motor = new MotorDecisionHIDS(logs, registro);
            GestorCentralImpl srv = new GestorCentralImpl(registro, motor);
            String bindUrl = "rmi://localhost:" + puerto + "/HIDS_SERVER";
            Naming.rebind(bindUrl, srv);
            System.out.println("Gestor central registrado como HIDS_SERVER en puerto " + puerto);

            BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            // Bucle infinito pendiente de que se quiera habilitar el acceso a un equipo
            for (;;) {
                System.out.println("Introduzca la IP que desea habilitar acceso(permitir <ip>): ");
                System.out.flush();
                String linea = in.readLine();
                if (linea == null)
                    break;
                linea = linea.trim();
                if (linea.length() == 0)
                    continue;

                String ip = linea;
                String low = linea.toLowerCase();
                if (low.startsWith("permitir ")) {
                    ip = linea.substring("permitir ".length());
                    ip = ip.trim();
                }
                if (ip.length() > 0) {
                    try {
                        srv.permitirIp(ip);
                        System.out.println("Permiso enviado para IP: " + ip);
                    } catch (RemoteException e) {
                        System.err.println("[ERROR] permitirIp fallo: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
