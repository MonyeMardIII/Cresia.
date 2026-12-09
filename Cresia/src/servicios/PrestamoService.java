package servicios;

/** CAPA DE NEGOCIO: cálculo del promedio y decisión del préstamo. */
public class PrestamoService {

    /** Promedio mínimo (en pesos colombianos) que el cliente debe superar. */
    public static final double LIMITE = 3000000;
    /** Monto de préstamo mínimo: la solicitud debe ser superior a este valor. */
    public static final double MONTO_MINIMO = 1000000;

    public double promedio(double[] salarios) {
        double suma = 0;
        for (double s : salarios) {
            suma += s;
        }
        return suma / salarios.length;
    }

    /** Aprobado solo si el promedio es MAYOR que el límite (igual se rechaza). */
    public boolean esAprobado(double promedio) {
        return promedio > LIMITE;
    }
}
