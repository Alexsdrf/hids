/* Clase que implementa la lógica de decisión según riesgo y guarda incidente. */

package hids.servidor;

import hids.agente.IAgente;
import hids.modelo.Incidente;

import java.rmi.RemoteException;
import java.util.List;

public class MotorDecisionHIDS {

    private GestorLogs gestorLogs;
    private RegistroAgentesSeguro registro;
    private int umbralCritico;

    // Constructor para crear el motor, con umbral por defecto 7
    public MotorDecisionHIDS(GestorLogs gestorLogs, RegistroAgentesSeguro registro) {
        int def = 7;
        this.gestorLogs = gestorLogs;
        this.registro = registro;
        this.umbralCritico = def;
    }

    // Guarda el incidente y si el riesgo supera el umbral ordena bloqueo e informa a todos los agentes
    public void procesarAlerta(Incidente i) throws RemoteException {
        gestorLogs.guardarIncidente(i);
        int nivel = i.getNivelRiesgo();
        if (nivel > umbralCritico)
            difundirBloqueo(i.getIp());
    }

    // Informa el desbloqueo de equipo con IP X a todos los agentes
    public void permitirIp(String ip) throws RemoteException {
        difundirDesbloqueo(ip);
    }

    // Este método se encarga de recorrer los agentes presentes y llama a ejecutarBloqueo en cada agente, si algo falla conserva la primera excepción para relanzarla
    private void difundirBloqueo(String ip) throws RemoteException {
        List<IAgente> agentes = registro.copiaAgentesParaIterar();
        RemoteException primera = null;
        for (int k = 0; k < agentes.size(); k++) {
            IAgente agente = agentes.get(k);
            try {
                agente.ejecutarBloqueo(ip);
            } catch (RemoteException e) {
                if (primera == null)
                    primera = e;
                System.err.println("[ERROR] No se ha podido ejecutar el bloqueo correctamente de la ip: " + ip);
                e.printStackTrace();
            }
        }
        if (primera != null)
            throw primera;
    }

    // Este método se encarga de recorrer los agentes presentes y llama a ejecutarDesbloqueo en cada agente, si algo falla conserva la primera excepción para relanzarla
    private void difundirDesbloqueo(String ip) throws RemoteException {
        List<IAgente> lista = registro.copiaAgentesParaIterar();
        RemoteException primeraEx = null;
        for (IAgente agente : lista) {
            try {
                agente.ejecutarDesbloqueo(ip);
            } catch (RemoteException e) {
                if (primeraEx == null)
                    primeraEx = e;
                System.err.println("[ERROR] No se ha podido ejecutar el desbloqueo correctamente de la ip: " + ip);
                e.printStackTrace();
            }
        }
        if (primeraEx != null)
            throw primeraEx;
    }
}
