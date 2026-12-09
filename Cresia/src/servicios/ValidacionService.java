package servicios;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;

/**
 * CAPA DE NEGOCIO: validaciones del formulario.
 * Cada método devuelve un texto de error, o "" si el dato es válido.
 */
public class ValidacionService {

    public String validarNombre(String nombre) {
        if (nombre.isEmpty()) {
            return "El primer nombre es obligatorio.";
        }
        if (!nombre.matches("\\p{L}+")) {
            return "Escribe solo letras, sin espacios ni números.";
        }
        return "";
    }

    public String validarTexto(String texto) {
        return texto.isEmpty() ? "Este campo es obligatorio." : "";
    }

    public LocalDate aLocalDate(Date fecha) {
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public String validarFecha(Date fecha) {
        LocalDate nacimiento = aLocalDate(fecha);
        LocalDate hoy = LocalDate.now();
        if (nacimiento.isAfter(hoy)) {
            return "La fecha no puede ser futura.";
        }
        if (Period.between(nacimiento, hoy).getYears() < 18) {
            return "El cliente debe ser mayor de edad.";
        }
        return "";
    }

    public String validarSalario(String texto) {
        if (texto.isEmpty()) {
            return "Ingresa el salario.";
        }
        if (!texto.matches("[0-9.,\\s$]+")) {
            return "Usa solo números.";
        }
        if (aNumero(texto) <= 0) {
            return "El salario debe ser mayor que 0.";
        }
        return "";
    }

    public String validarMontoPrestamo(String texto) {
        if (texto.isEmpty()) {
            return "Ingresa el monto que deseas solicitar.";
        }
        if (!texto.matches("[0-9.,\\s$]+")) {
            return "Usa solo números.";
        }
        if (aNumero(texto) <= PrestamoService.MONTO_MINIMO) {
            return "El monto está por debajo del mínimo de préstamo: debe ser mayor a $1.000.000.";
        }
        return "";
    }

    /** Convierte "3.200.000" o "3200000" en 3200000.0 (solo enteros, como en COP). */
    public double aNumero(String texto) {
        String limpio = texto.replaceAll("[^0-9]", "");
        return limpio.isEmpty() ? 0 : Double.parseDouble(limpio);
    }
}
