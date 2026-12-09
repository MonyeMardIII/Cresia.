package util;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

/**
 * Identidad visual de Cresia: paleta, tipografías, logo y componentes con estilo propio.
 * Solo contiene estilo visual: no tiene reglas de negocio.
 */
public final class Estilos {

    // ---------- Paleta: medianoche + esmeralda + ámbar ----------
    public static final Color AZUL = new Color(0x0B1B3A);        // azul medianoche
    public static final Color AZUL_CLARO = new Color(0x1A3470);  // azul real
    public static final Color VERDE = new Color(0x0FA37F);       // esmeralda
    public static final Color MENTA = new Color(0x3EE6B8);       // menta brillante (sobre fondos oscuros)
    public static final Color DORADO = new Color(0xF5B841);      // ámbar dorado
    public static final Color FONDO = new Color(0xF3F6FC);
    public static final Color BLANCO = Color.WHITE;
    public static final Color TEXTO = new Color(0x121B2D);
    public static final Color GRIS = new Color(0x64708A);
    public static final Color LINEA = new Color(0xDCE3F0);
    public static final Color ROJO = new Color(0xC62F3B);
    public static final Color ROJO_FONDO = new Color(0xFDECEE);
    public static final Color VERDE_FONDO = new Color(0xE0F6EE);

    // ---------- Tipografía: serif elegante para títulos + sans moderna para texto ----------
    // Se usa la primera familia instalada en el sistema; la última es el respaldo universal de Java.
    public static final String FUENTE_TITULO = familia("Georgia", "Palatino Linotype", "Cambria",
            "Constantia", "Book Antiqua", "Times New Roman", Font.SERIF);
    public static final String FUENTE = familia("Segoe UI", "Helvetica Neue", "Calibri",
            "Trebuchet MS", "Verdana", Font.SANS_SERIF);

    public static final Font TITULO = new Font(FUENTE_TITULO, Font.BOLD, 24);
    public static final Font SUBTITULO = new Font(FUENTE_TITULO, Font.BOLD, 17);
    public static final Font NORMAL = new Font(FUENTE, Font.PLAIN, 14);
    public static final Font NEGRITA = new Font(FUENTE, Font.BOLD, 14);
    public static final Font PEQUENA = new Font(FUENTE, Font.PLAIN, 12);

    private Estilos() { }

    private static String familia(String... candidatas) {
        Set<String> instaladas = new HashSet<String>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : candidatas) {
            if (instaladas.contains(f)) {
                return f;
            }
        }
        return candidatas[candidatas.length - 1];
    }

    private static Color mezclar(Color a, Color b, float t) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private static Graphics2D suave(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    /** Ajustes globales (diálogos, tipografías por defecto). Llamar una vez al iniciar. */
    public static void aplicarTema() {
        UIManager.put("OptionPane.messageFont", NORMAL);
        UIManager.put("OptionPane.buttonFont", NEGRITA);
        UIManager.put("OptionPane.background", BLANCO);
        UIManager.put("Panel.background", BLANCO);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("ToolTip.font", PEQUENA);
        UIManager.put("ComboBox.font", NORMAL);
        UIManager.put("Spinner.font", NORMAL);
        UIManager.put("Button.font", NEGRITA);
    }

    // ---------- Botones redondeados con degradado ----------
    private static class Boton extends JButton {
        private final Color base;

        Boton(String texto, Color fondo, Color letra) {
            super(texto);
            this.base = fondo;
            setFont(NEGRITA);
            setForeground(letra);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setBorder(new EmptyBorder(11, 26, 14, 26));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            Color c;
            if (!isEnabled()) {
                c = new Color(0xCBD3E1);
            } else if (getModel().isPressed()) {
                c = base.darker();
            } else if (getModel().isRollover()) {
                c = mezclar(base, Color.WHITE, 0.15f);
            } else {
                c = base;
            }
            int h = getHeight() - 4;
            if (isEnabled()) {
                g2.setColor(new Color(10, 30, 70, 38));
                g2.fillRoundRect(0, 3, getWidth(), h, 24, 24);
            }
            g2.setPaint(new GradientPaint(0, 0, mezclar(c, Color.WHITE, 0.14f), 0, h, c));
            g2.fillRoundRect(0, 0, getWidth(), h, 24, 24);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton boton(String texto, Color fondo, Color letra) {
        return new Boton(texto, fondo, letra);
    }

    // ---------- Campos de texto redondeados, con resalte al enfocar ----------
    /** Aplica el estilo de campo de texto (sirve también para JPasswordField). */
    public static <T extends JTextComponent> T campo(T campo) {
        campo.setFont(NORMAL);
        campo.setForeground(TEXTO);
        campo.setCaretColor(VERDE);
        campo.setSelectionColor(VERDE_FONDO);
        campo.setSelectedTextColor(TEXTO);
        final Border normal = new CompoundBorder(new LineBorder(LINEA, 1, true), new EmptyBorder(7, 11, 7, 11));
        final Border enfocado = new CompoundBorder(new LineBorder(VERDE, 2, true), new EmptyBorder(6, 10, 6, 10));
        campo.setBorder(normal);
        campo.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { campo.setBorder(enfocado); }
            @Override public void focusLost(FocusEvent e) { campo.setBorder(normal); }
        });
        return campo;
    }

    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(NEGRITA);
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel error() {
        JLabel l = new JLabel(" ");
        l.setFont(PEQUENA);
        l.setForeground(ROJO);
        return l;
    }

    // ---------- Fondo degradado con círculos decorativos ----------
    public static class Fondo extends JPanel {
        public Fondo(LayoutManager layout) {
            super(layout);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            int w = getWidth();
            int h = getHeight();
            int s = Math.max(w, h);
            g2.setPaint(new GradientPaint(0, 0, AZUL, w, h, AZUL_CLARO));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(62, 230, 184, 34));
            g2.fillOval(w - (int) (s * 0.30), -(int) (s * 0.18), (int) (s * 0.46), (int) (s * 0.46));
            g2.setColor(new Color(245, 184, 65, 36));
            g2.fillOval(-(int) (s * 0.12), h - (int) (s * 0.22), (int) (s * 0.36), (int) (s * 0.36));
            g2.setColor(new Color(255, 255, 255, 22));
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(w - (int) (s * 0.52), h - (int) (s * 0.30), (int) (s * 0.30), (int) (s * 0.30));
            g2.dispose();
        }
    }

    // ---------- Tarjeta redondeada con sombra suave ----------
    public static class Tarjeta extends JPanel {
        private static final int SOMBRA = 5;
        private final Color fondo;
        private final int arco;
        private Color acento;

        public Tarjeta(LayoutManager layout, Color fondo, int arco) {
            super(layout);
            this.fondo = fondo;
            this.arco = arco;
            setOpaque(false);
        }

        /** Franja de color en el borde izquierdo. */
        public Tarjeta acento(Color color) {
            this.acento = color;
            return this;
        }

        /** Margen interior; ya suma el espacio que ocupa la sombra. */
        public Tarjeta acolchado(int arriba, int izquierda, int abajo, int derecha) {
            setBorder(new EmptyBorder(arriba, izquierda, abajo + SOMBRA, derecha));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            int w = getWidth() - 1;
            int h = getHeight() - SOMBRA - 1;
            for (int i = 1; i <= SOMBRA; i++) {
                g2.setColor(new Color(15, 35, 85, 9));
                g2.fillRoundRect(i / 2, i, w - i, h, arco, arco);
            }
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, w, h, arco, arco);
            if (acento != null) {
                Shape anterior = g2.getClip();
                g2.clip(new RoundRectangle2D.Float(0, 0, w, h, arco, arco));
                g2.setColor(acento);
                g2.fillRect(0, 0, 8, h + 1);
                g2.setClip(anterior);
            }
            g2.setColor(LINEA);
            g2.drawRoundRect(0, 0, w, h, arco, arco);
            g2.dispose();
        }
    }

    // ---------- Pestañas tipo "píldora" ----------
    public static class PestanasUI extends BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(8, 26, 8, 26);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            contentBorderInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(12, 20, 6, 20);
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                          int x, int y, int w, int h, boolean seleccionada) {
            if (!seleccionada) {
                return;
            }
            Graphics2D g2 = suave(g);
            g2.setPaint(new GradientPaint(x, y, AZUL_CLARO, x + w, y + h, AZUL));
            g2.fillRoundRect(x + 2, y + 2, w - 4, h - 4, h - 4, h - 4);
            g2.dispose();
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                                 int tabIndex, String titulo, Rectangle rect, boolean seleccionada) {
            Graphics2D g2 = suave(g);
            g2.setFont(font);
            Color c = seleccionada ? BLANCO : GRIS;
            if (tabPane.getForegroundAt(tabIndex).equals(ROJO) && !seleccionada) {
                c = ROJO;
            }
            g2.setColor(c);
            g2.drawString(titulo, rect.x, rect.y + metrics.getAscent());
            g2.dispose();
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                      int x, int y, int w, int h, boolean seleccionada) { }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) { }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                           int tabIndex, Rectangle iconRect, Rectangle textRect,
                                           boolean seleccionada) { }
    }

    // ---------- Tabla moderna: encabezado azul, filas alternadas, estado en color ----------
    public static void tabla(JTable t) {
        t.setFont(NORMAL);
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(VERDE_FONDO);
        t.setSelectionForeground(TEXTO);

        JTableHeader cab = t.getTableHeader();
        cab.setReorderingAllowed(false);
        cab.setPreferredSize(new Dimension(0, 38));
        cab.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel,
                                                           boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(tb, v, false, false, fila, col);
                setOpaque(true);
                setBackground(AZUL);
                setForeground(BLANCO);
                setFont(NEGRITA);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });

        DefaultTableCellRenderer celdas = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel,
                                                           boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(tb, v, sel, false, fila, col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setFont(NORMAL);
                setForeground(TEXTO);
                setBackground(sel ? VERDE_FONDO : (fila % 2 == 0 ? BLANCO : new Color(0xF7F9FD)));
                if ("Aprobado".equals(v)) {
                    setForeground(VERDE);
                    setFont(NEGRITA);
                } else if ("Rechazado".equals(v)) {
                    setForeground(ROJO);
                    setFont(NEGRITA);
                }
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, celdas);
        t.setDefaultRenderer(Number.class, celdas);
    }

    // ---------- Logo ----------
    /**
     * Logo de Cresia dibujado con Java2D (no necesita archivo de imagen):
     * una moneda dorada con una flecha de crecimiento + palabra "Cres" en serif y "ia" en cursiva.
     */
    public static class Logo extends JPanel {
        private final boolean fondoOscuro;

        public Logo(boolean fondoOscuro) {
            this.fondoOscuro = fondoOscuro;
            setOpaque(false);
            setPreferredSize(new Dimension(215, 60));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = suave(g);

            int d = 48;
            int y = (getHeight() - d) / 2;

            // Moneda: aro dorado + centro azul
            g2.setPaint(new GradientPaint(2, y, new Color(0xFFD98A), d, y + d, new Color(0xE58F1E)));
            g2.fillOval(2, y, d, d);
            g2.setPaint(new GradientPaint(6, y + 4, AZUL_CLARO, d, y + d, AZUL));
            g2.fillOval(6, y + 4, d - 8, d - 8);
            g2.setColor(new Color(255, 255, 255, 40));
            g2.drawOval(10, y + 8, d - 16, d - 16);

            // Flecha de crecimiento
            int cx = 2 + d / 2;
            int cy = y + d / 2;
            g2.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(MENTA);
            Path2D flecha = new Path2D.Float();
            flecha.moveTo(cx - 9, cy + 9);
            flecha.lineTo(cx + 8, cy - 8);
            flecha.moveTo(cx - 1, cy - 8);
            flecha.lineTo(cx + 8, cy - 8);
            flecha.lineTo(cx + 8, cy + 1);
            g2.draw(flecha);
            g2.setColor(DORADO);
            g2.fillOval(cx - 12, cy - 12, 6, 6);

            // Nombre
            int x = 2 + d + 12;
            Font fPresta = new Font(FUENTE_TITULO, Font.BOLD, 27);
            Font fYa = new Font(FUENTE_TITULO, Font.BOLD | Font.ITALIC, 27);
            FontMetrics fm = g2.getFontMetrics(fPresta);
            int base = (getHeight() - 46) / 2 + fm.getAscent();
            g2.setFont(fPresta);
            g2.setColor(fondoOscuro ? BLANCO : AZUL);
            g2.drawString("Cres", x, base);
            g2.setFont(fYa);
            g2.setColor(fondoOscuro ? MENTA : VERDE);
            g2.drawString("ia", x + fm.stringWidth("Cres"), base);

            // Lema con letras espaciadas
            Map<TextAttribute, Object> atributos = new HashMap<TextAttribute, Object>();
            atributos.put(TextAttribute.TRACKING, 0.20f);
            g2.setFont(new Font(FUENTE, Font.BOLD, 9).deriveFont(atributos));
            g2.setColor(fondoOscuro ? new Color(255, 255, 255, 170) : GRIS);
            g2.drawString("CRÉDITO 100 % DIGITAL", x + 2, base + 15);
            g2.dispose();
        }
    }
}
