/* Clase con la lista sincronizada de ids de agentes que evita modificar la misma lista mientras se difunden órdenes. */

package hids.servidor;

import hids.agente.IAgente;

import java.util.ArrayList;
import java.util.List;

public class RegistroAgentesSeguro {

    private ArrayList<String> ids = new ArrayList<String>();
    private ArrayList<IAgente> agentes = new ArrayList<IAgente>();

    // Si el id ya existía se quita el antiguo y se pone el nuevo al final
    public synchronized void registrarAgente(String agentID, IAgente stub) {
        if (agentID == null) {
            throw new IllegalArgumentException("agentID y stub no pueden ser null");
        }
        if (stub == null) {
            throw new IllegalArgumentException("agentID y stub no pueden ser null");
        }
        int i = 0;
        while (i < ids.size()) {
            if (agentID.equals(ids.get(i))) {
                ids.remove(i);
                agentes.remove(i);
                break;
            }
            i = i + 1;
        }
        ids.add(agentID);
        agentes.add(stub);
    }

    // Lista en copia dinámica para que el motor la recorra
    public synchronized List<IAgente> copiaAgentesParaIterar() {
        ArrayList<IAgente> copia = new ArrayList<IAgente>();
        for (int j = 0; j < agentes.size(); j++) {
            copia.add(agentes.get(j));
        }
        return copia;
    }
}
