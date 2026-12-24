/* Hilo que monitorea el archivo 'system.log' y avisa al servidor cuando detecta actividad sospechosa. */

package hids.agente;

import hids.modelo.Incidente;
import hids.remoto.IGestorCentral;

import java.io.File;
import java.io.RandomAccessFile;

public class SensorLog extends Thread {
    private IGestorCentral servidor;
    private String idAgente;
    private String ipLocal;

    // Constructor del sensor, guarda referencias para el bucle de lectura del log
    public SensorLog(IGestorCentral servidor, String idAgente, String ipLocal) {
        this.servidor = servidor;
        this.idAgente = idAgente;
        this.ipLocal = ipLocal;
    }

    // Bucle infinito, lee solo el trozo nuevo del fichero y si aparece ERROR_LOGIN manda incidente al central
    @Override
    public void run() {
        System.out.println("Sensor de logs iniciado. Vigilando 'system.log'...");
        File archivo = new File("system.log");
        RandomAccessFile raf = null;
        try {
            if (archivo.exists() == false) {
                archivo.createNewFile();
            }
            long ultimaPosicion = archivo.length();
            while (true) {
                long longitudActual = archivo.length();
                // Si el fichero se ha truncado, se vuelve a leer desde el principio
                if (longitudActual < ultimaPosicion)
                    ultimaPosicion = 0;


                if (longitudActual > ultimaPosicion) {
                    raf = new RandomAccessFile(archivo, "r");
                    raf.seek(ultimaPosicion);
                    String linea = raf.readLine();
                    while (linea != null) {
                        boolean esLoginMal = linea.contains("ERROR_LOGIN");
                        if (esLoginMal) {
                            System.out.println("[!] Actividad sospechosa detectada: " + linea);
                            Incidente nuevoAtaque = new Incidente(idAgente, "Fuerza Bruta", ipLocal);
                            servidor.reportarIncidente(nuevoAtaque);
                        }
                        linea = raf.readLine();
                    }
                    ultimaPosicion = raf.getFilePointer();
                    raf.close();
                    raf = null;
                }
                Thread.sleep(200);
            }
        } catch (Exception e) {
            System.err.println("Error en el sensor: " + e.getMessage());
        } finally {
            if (raf != null) {
                try {
                    raf.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
