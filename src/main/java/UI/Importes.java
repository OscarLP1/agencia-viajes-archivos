package UI;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

final class Importes {
    private Importes() {}

    // Los componentes Swing se actualizan en el hilo de eventos.
    private static final DecimalFormat FORMATO = new DecimalFormat("#,##0.00",
            DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-CO")));

    static String mostrar(double importe) {
        return FORMATO.format(importe);
    }

    static void formatearColumnas(JTable tabla) {
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            if (tabla.getColumnName(i).startsWith("Precio")) {
                DefaultTableCellRenderer celda = new DefaultTableCellRenderer() {
                    @Override protected void setValue(Object valor) {
                        super.setValue(valor instanceof Number n ? mostrar(n.doubleValue()) : valor);
                    }
                };
                celda.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
                tabla.getColumnModel().getColumn(i).setCellRenderer(celda);
            }
        }
    }
}
