package vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import util.Estilos;

final class DatePickerDialog extends JDialog {

    private static final Locale LOCALE = Locale.forLanguageTag("es-CO");
    private final LocalDate hoy = LocalDate.now();
    private final JComboBox<String> meses = new JComboBox<String>();
    private final JSpinner anio = new JSpinner(new SpinnerNumberModel(hoy.getYear(), 1, hoy.getYear(), 1));
    private final JPanel dias = new JPanel(new GridLayout(0, 7, 4, 4));
    private final LocalDate fechaInicial;
    private LocalDate fechaElegida;

    private DatePickerDialog(Window owner, LocalDate fechaInicial) {
        super(owner, "Seleccionar fecha de nacimiento", ModalityType.APPLICATION_MODAL);
        this.fechaInicial = fechaInicial.isAfter(hoy) ? hoy : fechaInicial;

        for (int mes = 1; mes <= 12; mes++) {
            meses.addItem(YearMonth.of(hoy.getYear(), mes).getMonth().getDisplayName(TextStyle.FULL, LOCALE));
        }
        meses.setSelectedIndex(this.fechaInicial.getMonthValue() - 1);
        anio.setValue(this.fechaInicial.getYear());
        ((JSpinner.DefaultEditor) anio.getEditor()).getTextField().setColumns(4);
        anio.addChangeListener(e -> actualizarDias());
        meses.addActionListener(e -> actualizarDias());

        JPanel encabezado = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        encabezado.add(meses);
        encabezado.add(anio);

        add(encabezado, BorderLayout.NORTH);
        dias.setBorder(BorderFactory.createEmptyBorder(4, 10, 10, 10));
        add(dias, BorderLayout.CENTER);
        actualizarDias();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setMinimumSize(new Dimension(320, getHeight()));
        setLocationRelativeTo(owner);
    }

    static LocalDate seleccionar(Component parent, LocalDate fechaInicial) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        DatePickerDialog dialogo = new DatePickerDialog(owner, fechaInicial);
        dialogo.setVisible(true);
        return dialogo.fechaElegida;
    }

    private void actualizarDias() {
        if (dias == null || meses.getSelectedIndex() < 0) {
            return;
        }
        dias.removeAll();
        String[] nombresDias = {"L", "M", "X", "J", "V", "S", "D"};
        for (String nombre : nombresDias) {
            JLabel etiqueta = new JLabel(nombre, SwingConstants.CENTER);
            etiqueta.setFont(Estilos.NEGRITA);
            dias.add(etiqueta);
        }

        YearMonth mes = YearMonth.of((Integer) anio.getValue(), meses.getSelectedIndex() + 1);
        for (int i = 1; i < mes.atDay(1).getDayOfWeek().getValue(); i++) {
            dias.add(new JLabel());
        }
        for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {
            LocalDate fecha = mes.atDay(dia);
            JButton boton = new JButton(Integer.toString(dia));
            boton.setFont(Estilos.NORMAL);
            boton.setEnabled(!fecha.isAfter(hoy));
            boton.setFocusPainted(false);
            if (fecha.equals(fechaInicial)) {
                boton.setBackground(Estilos.VERDE_FONDO);
            }
            boton.addActionListener(e -> {
                fechaElegida = fecha;
                dispose();
            });
            dias.add(boton);
        }
        dias.revalidate();
        dias.repaint();
    }
}
