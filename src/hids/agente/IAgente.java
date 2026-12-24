/* Interfaz del agente, define métodos que invoca servidor en los equipos que se vigilan. */

package hids.agente;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IAgente extends Remote {

    void ejecutarBloqueo(String ip) throws RemoteException;

    void ejecutarDesbloqueo(String ip) throws RemoteException;
}
