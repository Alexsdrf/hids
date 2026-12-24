/* Interfaz del servidor central. */

package hids.remoto;

import hids.agente.IAgente;
import hids.modelo.Incidente;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IGestorCentral extends Remote {

    void reportarIncidente(Incidente inc) throws RemoteException;

    void registrarAgente(String id, IAgente agente) throws RemoteException;

    void permitirIp(String ip) throws RemoteException;
}
