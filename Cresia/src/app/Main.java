package app;

import controlador.AppController;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import util.Estilos;

/** Punto de entrada de la aplicación. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Look and feel multiplataforma: respeta los colores del diseño
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignorada) {
                // Si falla, Java usa el estilo por defecto
            }
            Estilos.aplicarTema();
            new AppController().iniciar();
        });
    }
}
