/* Clase encargada de escribir cada incidente en un fichero de texto del servidor. */

package hids.servidor;

import hids.modelo.Incidente;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class GestorLogs {

    private String nombreArchivo;

    // Nombre por defecto del fichero de logs
    public GestorLogs() {
        nombreArchivo = "log_seguridad.txt";
    }

    // Permite cambiar el nombre del fichero si es necesario
    public GestorLogs(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    // Añade una línea con el incidente al final del archivo
    public synchronized void guardarIncidente(Incidente i) {
        FileWriter fw = null;
        PrintWriter out = null;
        try {
            fw = new FileWriter(nombreArchivo, true);
            out = new PrintWriter(fw);
            String s = i.toString();
            out.println(s);
            out.flush();
            out.close();
            out = null;
            fw.close();
            fw = null;
        } catch (IOException e) {
            System.err.println("Error de escritura: " + e.getMessage());
        } finally {
            try {
                if (out != null)
                    out.close();
            } catch (Exception e2) {}
            try {
                if (fw != null)
                    fw.close();
            } catch (Exception e3) {}
        }
    }
}
