package vista;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import util.Estilos;

/** CAPA DE PRESENTACIÓN: ventana de inicio de sesión. Solo dibuja, no valida. */
public class LoginView extends JFrame {

    private final JTextField txtUsuario = Estilos.campo(new JTextField());
    private final JPasswordField txtClave = Estilos.campo(new JPasswordField());
    private final JButton btnIngresar = Estilos.boton("Ingresar", Estilos.DORADO, Estilos.TEXTO);
    private final JLabel lblError = Estilos.error();

    public LoginView() {
        setTitle("Cresia - Iniciar sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 700);
        setLocationRelativeTo(null);

        JPanel fondo = new Estilos.Fondo(new GridBagLayout());

        Estilos.Tarjeta tarjeta = new Estilos.Tarjeta(new GridBagLayout(), Estilos.BLANCO, 30);
        tarjeta.acolchado(30, 36, 30, 36);
        tarjeta.setPreferredSize(new Dimension(420, 530));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;

        JPanel logo = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        logo.setOpaque(false);
        logo.add(new Estilos.Logo(false));
        g.gridy = 0;
        g.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(logo, g);

        JLabel bienvenida = new JLabel("Bienvenido de nuevo", SwingConstants.CENTER);
        bienvenida.setFont(Estilos.TITULO);
        bienvenida.setForeground(Estilos.AZUL);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 2, 0);
        tarjeta.add(bienvenida, g);

        JLabel sub = new JLabel("Ingresa a tu panel de gestión de clientes", SwingConstants.CENTER);
        sub.setFont(Estilos.NORMAL);
        sub.setForeground(Estilos.GRIS);
        g.gridy = 2;
        g.insets = new Insets(0, 0, 22, 0);
        tarjeta.add(sub, g);

        g.insets = new Insets(6, 0, 6, 0);
        g.gridy = 3;
        tarjeta.add(Estilos.etiqueta("Usuario"), g);
        g.insets = new Insets(0, 0, 0, 0);
        g.gridy = 4;
        tarjeta.add(txtUsuario, g);

        g.insets = new Insets(14, 0, 6, 0);
        g.gridy = 5;
        tarjeta.add(Estilos.etiqueta("Contraseña"), g);
        g.insets = new Insets(0, 0, 0, 0);
        g.gridy = 6;
        tarjeta.add(txtClave, g);   // JPasswordField oculta los caracteres

        g.insets = new Insets(10, 0, 0, 0);
        g.gridy = 7;
        tarjeta.add(lblError, g);

        g.insets = new Insets(14, 0, 0, 0);
        g.gridy = 8;
        tarjeta.add(btnIngresar, g);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        fondo.add(tarjeta, c);

        JLabel pie = new JLabel("© Cresia · Préstamos sin filas, sin sucursales", SwingConstants.CENTER);
        pie.setFont(Estilos.PEQUENA);
        pie.setForeground(new Color(255, 255, 255, 170));
        c.gridy = 1;
        c.insets = new Insets(18, 0, 0, 0);
        fondo.add(pie, c);

        setContentPane(fondo);
        getRootPane().setDefaultButton(btnIngresar);   // Enter = Ingresar
    }

    public String getUsuario() { return txtUsuario.getText().trim(); }

    public String getClave() { return new String(txtClave.getPassword()); }

    public void mostrarError(String mensaje) {
        lblError.setText("<html>" + mensaje + "</html>");
    }

    public void limpiar() {
        txtUsuario.setText("");
        txtClave.setText("");
        lblError.setText(" ");
        txtUsuario.requestFocusInWindow();
    }

    public void addIngresarListener(ActionListener l) {
        btnIngresar.addActionListener(l);
    }
}
