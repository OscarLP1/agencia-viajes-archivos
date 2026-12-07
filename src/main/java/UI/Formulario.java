package UI;

import java.awt.*;
import javax.swing.*;
import static UI.EstiloAplicacion.*;

/** Reutiliza controles y eventos del formulario en filas de ancho adaptable. */
final class Formulario extends JPanel {
    Formulario(JPanel pagina) {
        super(new GridBagLayout());
        pagina.removeAll();
        pagina.setLayout(new BorderLayout());
        pagina.setPreferredSize(null);
        pagina.add(this);
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(4,12,12,12));
    }

    @Override public Dimension getPreferredSize() {
        return new Dimension(1, super.getPreferredSize().height);
    }

    private void fila(Component control, double peso) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = getComponentCount();
        c.weightx = 1;
        c.weighty = peso;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(10,0,2,0);
        add(control,c);
    }

    void titulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI",Font.BOLD,17));
        label.setForeground(TINTA);
        fila(label,0);
    }

    void grupo(String nombres, JComponent... controles) {
        String[] etiquetas = nombres.split("/");
        boolean acciones = controles[0] instanceof JButton;
        GridLayout layout = new GridLayout(0,controles.length,12,10);
        JPanel grupo = new JPanel(layout) {
            @Override public Dimension getPreferredSize() {
                return new Dimension(1, super.getPreferredSize().height);
            }
            @Override public Dimension getMinimumSize() {
                return getPreferredSize();
            }
        };
        grupo.setOpaque(false);
        for (int i=0; i<controles.length; i++) {
            JComponent control = controles[i];
            control.setPreferredSize(new Dimension(1,40));
            if (control instanceof JButton b) {
                b.setIcon(null);
                b.setText(etiquetas[i]);
                b.setContentAreaFilled(true);
                b.setBorderPainted(true);
                b.putClientProperty("secundario", i>0 || etiquetas[i].startsWith("Eliminar"));
                grupo.add(b);
            } else {
                JPanel campo = new JPanel(new BorderLayout(0,5));
                campo.setOpaque(false);
                JLabel label = new JLabel(etiquetas[i]);
                label.setForeground(new Color(71,89,116));
                label.setLabelFor(control);
                campo.add(label,BorderLayout.NORTH);
                campo.add(control);
                if (control instanceof JLabel valor) {
                    valor.setOpaque(true);
                    valor.setBackground(FONDO);
                    valor.setForeground(AZUL);
                    valor.setHorizontalAlignment(SwingConstants.CENTER);
                    valor.setFont(new Font("Segoe UI",Font.BOLD,15));
                }
                grupo.add(campo);
            }
        }
        grupo.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                int columnas = Math.min(controles.length,Math.max(1,(grupo.getWidth()+12)/(acciones ? 197 : 210)));
                if (controles.length == 4 && columnas == 3) columnas = 2;
                if (layout.getColumns()!=columnas) {
                    layout.setColumns(columnas);
                    grupo.revalidate();
                }
            }
        });
        fila(grupo,0);
    }

    void tabla(String nombre, JScrollPane scroll) {
        titulo(nombre);
        JTable tabla = (JTable) scroll.getViewport().getView();
        tabla.setFillsViewportHeight(true);
        scroll.setPreferredSize(new Dimension(1,172));
        scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                int ancho = 0;
                for (int i=0;i<tabla.getColumnCount();i++) {
                    var columna = tabla.getColumnModel().getColumn(i);
                    int base = Math.max(135,tabla.getFontMetrics(tabla.getTableHeader().getFont())
                            .stringWidth(tabla.getColumnName(i))+32);
                    columna.setPreferredWidth(base);
                    ancho += columna.getPreferredWidth();
                }
                tabla.setAutoResizeMode(ancho > scroll.getViewport().getWidth()
                        ? JTable.AUTO_RESIZE_OFF : JTable.AUTO_RESIZE_ALL_COLUMNS);
            }
        });
        fila(scroll,1);
    }

    void espacio() { fila(Box.createVerticalGlue(),1); }
}
