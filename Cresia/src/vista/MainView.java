package vista;

import java.awt.*;
import java.awt.event.ActionListener;
import java.util.Calendar;
import java.util.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import util.Estilos;

/**
 * CAPA DE PRESENTACIÓN: segunda ventana con 3 pestañas
 * (Quiénes somos, Registro de clientes y Cerrar sesión).
 * No calcula nada: solo muestra datos y avisa al controlador.
 */
public class MainView extends JFrame {

    private static final int TAB_CERRAR = 2;

    private final JTabbedPane pestanas = new JTabbedPane();
    private final JButton btnVideo = Estilos.boton("Ver video corporativo", Estilos.DORADO, Estilos.TEXTO);

    // Formulario
    private final JTextField txtNombre = Estilos.campo(new JTextField());
    private final JTextField txtProfesion = Estilos.campo(new JTextField());
    private final JTextField txtS1 = Estilos.campo(new JTextField());
    private final JTextField txtS2 = Estilos.campo(new JTextField());
    private final JTextField txtS3 = Estilos.campo(new JTextField());
    private final JSpinner spFecha = new JSpinner(new SpinnerDateModel());
    private final JButton btnCalendario = Estilos.boton("Calendario", Estilos.AZUL_CLARO, Estilos.BLANCO);
    private final JLabel[] lblErr = new JLabel[6];
    private final JButton btnGuardar = Estilos.boton("Guardar cliente", Estilos.DORADO, Estilos.TEXTO);
    private final JButton btnCresia = Estilos.boton("Solicitar préstamo", Estilos.VERDE, Estilos.BLANCO);
    private final JLabel lblResultado = new JLabel(" ");
    private final JLabel lblClienteSeleccionado = new JLabel("Selecciona un cliente de la tabla para continuar.");
    private final JLabel lblErrorMonto = Estilos.error();
    private final JLabel lblResultadoPrestamo = new JLabel(" ");
    private final JTextField txtMontoSolicitado = Estilos.campo(new JTextField());

    // Listado y vectores
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"Índice", "Nombre", "Nacimiento", "Profesión", "Promedio", "Elegibilidad"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modeloTabla);
    private final JTextArea txtVectores = new JTextArea(5, 40);

    public MainView() {
        setTitle("Cresia - Gestión de clientes");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 740);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Estilos.FONDO);

        for (int i = 0; i < lblErr.length; i++) {
            lblErr[i] = Estilos.error();
        }

        JPanel encabezado = new Estilos.Fondo(new FlowLayout(FlowLayout.LEFT, 24, 8));
        encabezado.add(new Estilos.Logo(true));
        add(encabezado, BorderLayout.NORTH);

        pestanas.setUI(new Estilos.PestanasUI());
        pestanas.setOpaque(true);
        pestanas.setBackground(Estilos.FONDO);
        pestanas.setFont(Estilos.SUBTITULO);
        pestanas.addTab("Quiénes somos", panelQuienesSomos());
        JScrollPane scroll = new JScrollPane(panelRegistro());
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        pestanas.addTab("Registro de clientes", scroll);
        pestanas.addTab("Cerrar sesión", new JPanel());
        pestanas.setForegroundAt(TAB_CERRAR, Estilos.ROJO);
        add(pestanas, BorderLayout.CENTER);
    }

    // ---------- Pestaña 1: Quiénes somos ----------
    private JPanel panelQuienesSomos() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Estilos.FONDO);
        p.setBorder(new EmptyBorder(20, 24, 24, 24));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 18, 0);

        // Banner: título y lema a la izquierda, botón de video a la derecha
        JPanel banner = new Estilos.Fondo(new BorderLayout(20, 0));
        banner.setBorder(new EmptyBorder(26, 32, 26, 32));
        JLabel titulo = new JLabel("Quiénes somos");
        titulo.setFont(Estilos.TITULO.deriveFont(32f));
        titulo.setForeground(Estilos.BLANCO);
        JLabel lema = new JLabel("<html>Crédito 100 % digital: <font color='#3EE6B8'>claro</font>, "
                + "<font color='#F5B841'>rápido</font> y sin letra menuda.</html>");
        lema.setFont(Estilos.NORMAL.deriveFont(15f));
        lema.setForeground(new Color(255, 255, 255, 210));
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 6));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(lema);
        JPanel derecha = new JPanel(new GridBagLayout());
        derecha.setOpaque(false);
        derecha.add(btnVideo);
        banner.add(textos, BorderLayout.CENTER);
        banner.add(derecha, BorderLayout.EAST);
        g.gridy = 0;
        p.add(banner, g);

        // Misión y visión lado a lado
        JPanel fila = new JPanel(new GridLayout(1, 2, 18, 0));
        fila.setOpaque(false);
        fila.add(bloqueTexto("Misión",
                "Ofrecer préstamos de dinero 100 % digitales, claros y rápidos, para que cada persona "
              + "pueda resolver su necesidad financiera sin filas, sin sucursales y sin letra menuda.",
                Estilos.VERDE, new Color(0xE0F6EE)));
        fila.add(bloqueTexto("Visión",
                "Ser en 2030 la empresa de crédito digital más confiable de Colombia, reconocida por "
              + "su transparencia y por acompañar el crecimiento de sus clientes.",
                new Color(0xC98A0B), new Color(0xFFF3D6)));
        g.gridy = 1;
        p.add(fila, g);

        // Valores en tres tarjetas de color
        JLabel lblValores = new JLabel("Lo que nos mueve");
        lblValores.setFont(Estilos.TITULO);
        lblValores.setForeground(Estilos.AZUL);
        g.gridy = 2;
        g.insets = new Insets(4, 0, 10, 0);
        p.add(lblValores, g);

        JPanel valores = new JPanel(new GridLayout(1, 3, 18, 0));
        valores.setOpaque(false);
        valores.add(valor("01", "Transparencia", "Condiciones claras desde el primer día.",
                Estilos.VERDE, new Color(0xD3F2E5)));
        valores.add(valor("02", "Rapidez", "Todo en línea, sin filas ni sucursales.",
                new Color(0xC98A0B), new Color(0xFFE9B8)));
        valores.add(valor("03", "Confianza", "Te acompañamos mientras creces.",
                Estilos.AZUL_CLARO, new Color(0xD9E2F7)));
        g.gridy = 3;
        g.weighty = 1;
        g.anchor = GridBagConstraints.NORTH;
        g.insets = new Insets(0, 0, 0, 0);
        p.add(valores, g);
        return p;
    }

    private JPanel bloqueTexto(String titulo, String contenido, Color acento, Color fondo) {
        Estilos.Tarjeta b = new Estilos.Tarjeta(new BorderLayout(0, 8), fondo, 22);
        b.acento(acento).acolchado(18, 28, 18, 22);
        JLabel t = new JLabel(titulo);
        t.setFont(Estilos.TITULO);
        t.setForeground(acento);
        JLabel a = new JLabel("<html><div style='width:270px'>" + contenido + "</div></html>");
        a.setFont(Estilos.NORMAL.deriveFont(15f));
        a.setForeground(Estilos.TEXTO);
        a.setVerticalAlignment(SwingConstants.TOP);
        b.add(t, BorderLayout.NORTH);
        b.add(a, BorderLayout.CENTER);
        return b;
    }

    private JPanel valor(String numero, String titulo, String detalle, Color acento, Color fondo) {
        Estilos.Tarjeta v = new Estilos.Tarjeta(new BorderLayout(0, 2), fondo, 22);
        v.acolchado(16, 22, 16, 20);
        JLabel n = new JLabel(numero);
        n.setFont(Estilos.TITULO.deriveFont(34f));
        n.setForeground(acento);
        JLabel t = new JLabel(titulo);
        t.setFont(Estilos.SUBTITULO);
        t.setForeground(Estilos.AZUL);
        JLabel d = new JLabel("<html><div style='width:170px'>" + detalle + "</div></html>");
        d.setFont(Estilos.NORMAL);
        d.setForeground(Estilos.TEXTO);
        JPanel centro = new JPanel(new BorderLayout(0, 4));
        centro.setOpaque(false);
        centro.add(t, BorderLayout.NORTH);
        centro.add(d, BorderLayout.CENTER);
        v.add(n, BorderLayout.NORTH);
        v.add(centro, BorderLayout.CENTER);
        return v;
    }

    // ---------- Pestaña 2: Registro ----------
    private JPanel panelRegistro() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Estilos.FONDO);
        p.setBorder(new EmptyBorder(20, 24, 24, 24));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 18, 0);

        g.gridy = 0;
        p.add(seccion("Registro de clientes", construirFormulario()), g);

        Estilos.tabla(tabla);
        JScrollPane st = new JScrollPane(tabla);
        st.setBorder(new LineBorder(Estilos.LINEA, 1, true));
        st.getViewport().setBackground(Estilos.BLANCO);
        st.setPreferredSize(new Dimension(500, 170));
        g.gridy = 1;
        p.add(seccion("Clientes guardados", st), g);

        g.gridy = 2;
        p.add(seccion("Solicitar préstamo", construirSolicitudPrestamo()), g);

        txtVectores.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        txtVectores.setEditable(false);
        JScrollPane sv = new JScrollPane(txtVectores);
        g.gridy = 3;
        g.weighty = 1;
        g.anchor = GridBagConstraints.NORTH;
        p.add(seccion("Los 4 vectores en memoria", sv), g);
        return p;
    }

    private JPanel seccion(String titulo, JComponent contenido) {
        Estilos.Tarjeta s = new Estilos.Tarjeta(new BorderLayout(0, 12), Estilos.BLANCO, 22);
        s.acolchado(18, 24, 18, 24);
        JLabel t = new JLabel(titulo);
        t.setFont(Estilos.TITULO);
        t.setForeground(Estilos.AZUL);
        s.add(t, BorderLayout.NORTH);
        s.add(contenido, BorderLayout.CENTER);
        return s;
    }

    private JPanel construirFormulario() {
        // Fecha por defecto: 01/01/2000 con formato dd/MM/yyyy
        Calendar c = Calendar.getInstance();
        c.set(2000, Calendar.JANUARY, 1);
        spFecha.setValue(c.getTime());
        spFecha.setEditor(new JSpinner.DateEditor(spFecha, "dd/MM/yyyy"));
        spFecha.setFont(Estilos.NORMAL);
        spFecha.setPreferredSize(new Dimension(150, 34));
        JPanel selectorFecha = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        selectorFecha.setOpaque(false);
        selectorFecha.add(spFecha);
        selectorFecha.add(btnCalendario);
        btnCalendario.addActionListener(e -> {
            LocalDate fecha = DatePickerDialog.seleccionar(this, getFecha().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate());
            if (fecha != null) {
                spFecha.setValue(Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            }
        });

        JPanel f = new JPanel(new GridBagLayout());
        f.setOpaque(false);
        int y = 0;
        y = fila(f, y, "Primer nombre", txtNombre, lblErr[0]);
        y = fila(f, y, "Fecha de nacimiento", selectorFecha, lblErr[1]);
        y = fila(f, y, "Profesión", txtProfesion, lblErr[2]);
        y = fila(f, y, "Salario mes 1 (COP)", txtS1, lblErr[3]);
        y = fila(f, y, "Salario mes 2 (COP)", txtS2, lblErr[4]);
        y = fila(f, y, "Salario mes 3 (COP)", txtS3, lblErr[5]);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 1;
        g.gridy = y;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(10, 0, 0, 0);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acciones.setOpaque(false);
        acciones.add(btnGuardar);
        f.add(acciones, g);

        lblResultado.setOpaque(true);
        lblResultado.setFont(Estilos.NEGRITA);
        lblResultado.setBorder(new EmptyBorder(12, 14, 12, 14));
        lblResultado.setVisible(false);
        g.gridy = y + 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(14, 0, 0, 0);
        f.add(lblResultado, g);
        return f;
    }

    private JPanel construirSolicitudPrestamo() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        lblClienteSeleccionado.setFont(Estilos.NORMAL);
        lblClienteSeleccionado.setForeground(Estilos.TEXTO);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 8, 0);
        panel.add(lblClienteSeleccionado, g);

        g.gridy = 1;
        g.gridwidth = 1;
        g.weightx = 0;
        g.insets = new Insets(4, 0, 0, 16);
        panel.add(Estilos.etiqueta("Monto que desea pedir (COP)"), g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 0, 0);
        txtMontoSolicitado.setPreferredSize(new Dimension(260, 34));
        txtMontoSolicitado.setEnabled(false);
        panel.add(txtMontoSolicitado, g);

        g.gridx = 1;
        g.gridy = 2;
        g.insets = new Insets(2, 0, 0, 0);
        panel.add(lblErrorMonto, g);

        g.gridy = 3;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.NONE;
        g.insets = new Insets(10, 0, 0, 0);
        btnCresia.setEnabled(false);
        panel.add(btnCresia, g);

        lblResultadoPrestamo.setOpaque(true);
        lblResultadoPrestamo.setFont(Estilos.NEGRITA);
        lblResultadoPrestamo.setBorder(new EmptyBorder(10, 12, 10, 12));
        lblResultadoPrestamo.setVisible(false);
        g.gridy = 4;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(12, 0, 0, 0);
        panel.add(lblResultadoPrestamo, g);
        return panel;
    }

    private int fila(JPanel p, int y, String texto, JComponent campo, JLabel err) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = y;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(8, 0, 0, 16);
        p.add(Estilos.etiqueta(texto), g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 0, 0, 0);
        campo.setPreferredSize(new Dimension(260, 34));
        p.add(campo, g);

        g.gridy = y + 1;
        g.insets = new Insets(2, 0, 0, 0);
        p.add(err, g);
        return y + 2;
    }

    // ---------- Métodos públicos para el controlador ----------
    public String getNombre() { return txtNombre.getText().trim(); }
    public Date getFecha() { return (Date) spFecha.getValue(); }
    public String getProfesion() { return txtProfesion.getText().trim(); }
    public String getMontoSolicitado() { return txtMontoSolicitado.getText().trim(); }
    public int getClienteSeleccionado() {
        int filaVista = tabla.getSelectedRow();
        return filaVista < 0 ? -1 : tabla.convertRowIndexToModel(filaVista);
    }
    public String[] getSalarios() {
        return new String[]{txtS1.getText().trim(), txtS2.getText().trim(), txtS3.getText().trim()};
    }

    /** Recibe 6 textos de error (vacío = sin error), uno por campo. */
    public void mostrarErrores(String[] errores) {
        for (int i = 0; i < lblErr.length; i++) {
            lblErr[i].setText(errores[i].isEmpty() ? " " : errores[i]);
        }
    }

    public void ocultarResultado() { lblResultado.setVisible(false); }

    public void mostrarRegistroGuardado() {
        lblResultado.setBackground(Estilos.VERDE_FONDO);
        lblResultado.setForeground(Estilos.VERDE);
        lblResultado.setText("Cliente registrado. Selecciónalo en la tabla para solicitar un préstamo.");
        lblResultado.setVisible(true);
    }

    public void mostrarClienteSeleccionado(String nombre, String promedio, boolean elegible) {
        txtMontoSolicitado.setText("");
        lblErrorMonto.setText(" ");
        lblResultadoPrestamo.setVisible(false);
        txtMontoSolicitado.setEnabled(elegible);
        btnCresia.setEnabled(elegible);
        if (nombre == null) {
            lblClienteSeleccionado.setText("Selecciona un cliente de la tabla para continuar.");
        } else if (elegible) {
            lblClienteSeleccionado.setText("<html>Cliente: <b>" + nombre + "</b> — Promedio salarial: "
                    + promedio + ". Puedes ingresar el monto solicitado.</html>");
        } else {
            lblClienteSeleccionado.setText("<html>Cliente: <b>" + nombre + "</b> — Promedio salarial: "
                    + promedio + ". No cumple el requisito de superar $3.000.000.</html>");
        }
    }

    public void mostrarErrorMonto(String error) {
        lblErrorMonto.setText(error);
        lblResultadoPrestamo.setVisible(false);
    }

    public void mostrarResultadoPrestamo(boolean aprobado, String mensaje) {
        lblErrorMonto.setText(" ");
        lblResultadoPrestamo.setBackground(aprobado ? Estilos.VERDE_FONDO : Estilos.ROJO_FONDO);
        lblResultadoPrestamo.setForeground(aprobado ? Estilos.VERDE : Estilos.ROJO);
        lblResultadoPrestamo.setText(mensaje);
        lblResultadoPrestamo.setVisible(true);
    }

    public void limpiarFormulario() {
        txtNombre.setText("");
        txtProfesion.setText("");
        txtS1.setText("");
        txtS2.setText("");
        txtS3.setText("");
    }

    public void actualizarListado(Object[][] filas, String textoVectores) {
        tabla.clearSelection();
        modeloTabla.setRowCount(0);
        for (Object[] fila : filas) {
            modeloTabla.addRow(fila);
        }
        txtVectores.setText(textoVectores);
    }

    public void irAInicio() { pestanas.setSelectedIndex(0); }

    public void addGuardarListener(ActionListener l) { btnGuardar.addActionListener(l); }

    public void addSolicitarPrestamoListener(ActionListener l) { btnCresia.addActionListener(l); }

    public void addClienteSeleccionListener(IntConsumer listener) {
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                listener.accept(getClienteSeleccionado());
            }
        });
    }

    public void addVideoListener(ActionListener l) { btnVideo.addActionListener(l); }

    /** Ejecuta la acción cuando el usuario hace clic en la pestaña "Cerrar sesión". */
    public void addCerrarSesionListener(Runnable accion) {
        pestanas.addChangeListener(e -> {
            if (pestanas.getSelectedIndex() == TAB_CERRAR) {
                accion.run();
            }
        });
    }
}
