/* Esta clase recibe llamadas remotas y las reenvía al registro y/o al motor. */

package hids.servidor;

import hids.agente.IAgente;
import hids.modelo.Incidente;
import hids.remoto.IGestorCentral;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class GestorCentralImpl extends UnicastRemoteObject implements IGestorCentral {

    private static final long serialVersionUID = 1L;

    private RegistroAgentesSeguro registro;
    private MotorDecisionHIDS motor;

    // Constructor para conectar el registro de agentes con el motor de decisiones
    public GestorCentralImpl(RegistroAgentesSeguro registro, MotorDecisionHIDS motor) throws RemoteException {
        super();
        this.registro = registro;
        this.motor = motor;
    }

    // Da de alta o sustituye un agente en la lista del servidor
    @Override
    public synchronized void registrarAgente(String id, IAgente agente) throws RemoteException {
        RegistroAgentesSeguro r = this.registro;
        r.registrarAgente(id, agente);
    }

    // Un agente avisa de un posible ataque, el motor decide qué hacer
    @Override
    public synchronized void reportarIncidente(Incidente inc) throws RemoteException {
        MotorDecisionHIDS m = this.motor;
        m.procesarAlerta(inc);
    }

    // Vuelve a permitir la escritura en los agentes que se indiquen por IP
    @Override
    public synchronized void permitirIp(String ip) throws RemoteException {
        motor.permitirIp(ip);
    }
}
