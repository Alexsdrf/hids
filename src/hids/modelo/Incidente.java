/* Clase que define los datos de un incidente de seguridad y que se utilizan en el archivo de logs del servidor. */

package hids.modelo;

import java.io.Serializable;

public class Incidente implements Serializable {

    private static final long serialVersionUID = 1L;

    private String agente;
    private String tipo;
    private String ip;
    private long timestamp;
    private int nivelRiesgo;

    // Constructor que usa riesgo fijo y la hora actual (el que usa el agente al detectar el evento)
    public Incidente(String agente, String tipo, String ip) {
        long t = System.currentTimeMillis();
        this.agente = agente;
        this.tipo = tipo;
        this.ip = ip;
        this.nivelRiesgo = 8;
        this.timestamp = t;
    }


    // Texto que escribe GestorLogs en el archivo de incidentes
    @Override
    public String toString() {
        String msg = "[" + timestamp + "] agente=" + agente + " | ip=" + ip + " | tipo=" + tipo + " | riesgo=" + nivelRiesgo;
        return msg;
    }

    // Lo usa el motor para decidir si hay que bloquear según el umbral
    public int getNivelRiesgo() {
        return nivelRiesgo;
    }

    // Lo usa el motor para saber qué IP hay que bloquear o desbloquear en los agentes
    public String getIp() {
        return ip;
    }
}
