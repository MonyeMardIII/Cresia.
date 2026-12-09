package repositorio;

import java.util.Arrays;

/**
 * CAPA DE DATOS.
 * Guarda la información de los clientes en 4 vectores (arreglos).
 * El cliente número i está en la posición i de los cuatro vectores.
 */
public class ClienteRepository {

    public static final int CAPACIDAD = 100;

    private final String[] nombres = new String[CAPACIDAD];
    private final String[] fechas = new String[CAPACIDAD];
    private final String[] profesiones = new String[CAPACIDAD];
    private final double[] promedios = new double[CAPACIDAD];
    private int total = 0;

    /** Devuelve false si los vectores están llenos. */
    public boolean guardar(String nombre, String fecha, String profesion, double promedio) {
        if (total >= CAPACIDAD) {
            return false;
        }
        nombres[total] = nombre;
        fechas[total] = fecha;
        profesiones[total] = profesion;
        promedios[total] = promedio;
        total++;
        return true;
    }

    public int total() {
        return total;
    }

    // Copias con solo las posiciones usadas
    public String[] getNombres() { return Arrays.copyOf(nombres, total); }
    public String[] getFechas() { return Arrays.copyOf(fechas, total); }
    public String[] getProfesiones() { return Arrays.copyOf(profesiones, total); }
    public double[] getPromedios() { return Arrays.copyOf(promedios, total); }
}
