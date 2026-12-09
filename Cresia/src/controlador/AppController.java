package controlador;

import java.awt.Desktop;
import java.net.URI;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.JOptionPane;
import repositorio.ClienteRepository;
import servicios.AuthService;
import servicios.PrestamoService;
import servicios.ValidacionService;
import vista.LoginView;
import vista.MainView;

/**
 * CONTROLADOR: conecta las vistas con los servicios y el repositorio.
 * Las vistas no conocen las reglas y los servicios no conocen las ventanas.
 */
public class AppController {

    // Cambia esta URL por el video corporativo real
    private static final String URL_VIDEO = "https://www.youtube.com/watch?v=lFgwsthueOA";

    private final LoginView login = new LoginView();
    private final MainView principal = new MainView();

    private final AuthService auth = new AuthService();
    private final PrestamoService prestamo = new PrestamoService();
    private final ValidacionService validacion = new ValidacionService();
    private final ClienteRepository repositorio = new ClienteRepository();

    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void iniciar() {
        moneda.setMaximumFractionDigits(0);

        login.addIngresarListener(e -> ingresar());
        principal.addGuardarListener(e -> guardar());
        principal.addSolicitarPrestamoListener(e -> solicitarPrestamo());
        principal.addClienteSeleccionListener(this::seleccionarClientePrestamo);
        principal.addVideoListener(e -> abrirVideo());
        principal.addCerrarSesionListener(this::cerrarSesion);

        actualizarListado();
        login.limpiar();
        login.setVisible(true);
    }

    private void ingresar() {
        if (auth.validar(login.getUsuario(), login.getClave())) {
            login.setVisible(false);
            principal.irAInicio();
            principal.setVisible(true);   // se despliega automáticamente la segunda ventana
        } else {
            login.mostrarError("Usuario o contraseña incorrectos. Revisa los datos e inténtalo de nuevo.");
        }
    }

    private void cerrarSesion() {
        principal.irAInicio();
        principal.setVisible(false);
        login.limpiar();
        login.setVisible(true);
    }

    private void abrirVideo() {
        try {
            Desktop.getDesktop().browse(new URI(URL_VIDEO));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(principal, "No se pudo abrir el video: " + URL_VIDEO,
                    "Video corporativo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void guardar() {
        String nombre = principal.getNombre();
        String profesion = principal.getProfesion();
        String[] salarios = principal.getSalarios();

        String[] errores = new String[6];
        errores[0] = validacion.validarNombre(nombre);
        errores[1] = validacion.validarFecha(principal.getFecha());
        errores[2] = validacion.validarTexto(profesion);
        for (int i = 0; i < 3; i++) {
            errores[3 + i] = validacion.validarSalario(salarios[i]);
        }
        principal.mostrarErrores(errores);

        for (String error : errores) {
            if (!error.isEmpty()) {
                principal.ocultarResultado();
                return;
            }
        }

        double[] valores = new double[3];
        for (int i = 0; i < 3; i++) {
            valores[i] = validacion.aNumero(salarios[i]);
        }
        double promedio = prestamo.promedio(valores);
        String fecha = validacion.aLocalDate(principal.getFecha()).format(formatoFecha);

        if (!repositorio.guardar(nombre, fecha, profesion, promedio)) {
            JOptionPane.showMessageDialog(principal,
                    "Los vectores están llenos (máximo " + ClienteRepository.CAPACIDAD + " clientes).",
                    "Sin espacio", JOptionPane.WARNING_MESSAGE);
            return;
        }

        principal.mostrarRegistroGuardado();
        actualizarListado();
        principal.limpiarFormulario();
    }

    private void seleccionarClientePrestamo(int indice) {
        String[] nombres = repositorio.getNombres();
        double[] promedios = repositorio.getPromedios();
        if (indice < 0 || indice >= nombres.length) {
            principal.mostrarClienteSeleccionado(null, "", false);
            return;
        }

        double promedio = promedios[indice];
        principal.mostrarClienteSeleccionado(nombres[indice], moneda.format(promedio),
                prestamo.esAprobado(promedio));
    }

    private void solicitarPrestamo() {
        int indice = principal.getClienteSeleccionado();
        String[] nombres = repositorio.getNombres();
        double[] promedios = repositorio.getPromedios();
        if (indice < 0 || indice >= nombres.length) {
            principal.mostrarErrorMonto("Selecciona un cliente registrado.");
            return;
        }
        if (!prestamo.esAprobado(promedios[indice])) {
            principal.mostrarClienteSeleccionado(nombres[indice], moneda.format(promedios[indice]), false);
            principal.mostrarErrorMonto("El promedio salarial debe superar los $3.000.000.");
            return;
        }

        String monto = principal.getMontoSolicitado();
        String error = validacion.validarMontoPrestamo(monto);
        if (!error.isEmpty()) {
            principal.mostrarErrorMonto(error);
            return;
        }

        principal.mostrarResultadoPrestamo(true,
                "<html>Solicitud aprobada para " + nombres[indice] + ": "
                + moneda.format(validacion.aNumero(monto)) + ".</html>");
    }

    private void actualizarListado() {
        String[] nombres = repositorio.getNombres();
        String[] fechas = repositorio.getFechas();
        String[] profesiones = repositorio.getProfesiones();
        double[] promedios = repositorio.getPromedios();

        Object[][] filas = new Object[nombres.length][];
        long[] redondeados = new long[promedios.length];
        for (int i = 0; i < nombres.length; i++) {
            redondeados[i] = Math.round(promedios[i]);
            filas[i] = new Object[]{i, nombres[i], fechas[i], profesiones[i],
                    moneda.format(promedios[i]),
                    prestamo.esAprobado(promedios[i]) ? "Aprobado" : "Rechazado"};
        }

        String vectores = "nombres     = " + Arrays.toString(nombres) + "\n"
                + "fechas      = " + Arrays.toString(fechas) + "\n"
                + "profesiones = " + Arrays.toString(profesiones) + "\n"
                + "promedios   = " + Arrays.toString(redondeados);
        principal.actualizarListado(filas, vectores);
    }
}
