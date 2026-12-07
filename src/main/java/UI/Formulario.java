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
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,3,0,0,TURQUESA),
                BorderFactory.createEmptyBorder(2,10,2,0)));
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
        if (acciones && controles.length == 1) {
            JPanel pie = new JPanel(new BorderLayout());
            pie.setOpaque(false);
            controles[0].setPreferredSize(new Dimension(208,42));
            pie.add(controles[0],BorderLayout.EAST);
            fila(pie,0);
        } else fila(grupo,0);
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

    static Formulario ventana(JFrame frame, String titulo, int ancho, int alto) {
        JPanel pagina = new JPanel();
        Formulario vista = new Formulario(pagina);
        JScrollPane scroll = new JScrollPane(pagina);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        JPanel fondo = new JPanel(new BorderLayout(0,14));
        fondo.setBorder(BorderFactory.createEmptyBorder(18,20,20,20));
        JLabel encabezado = new JLabel(titulo);
        encabezado.setFont(new Font("Segoe UI",Font.BOLD,23));
        encabezado.setForeground(AZUL);
        fondo.add(encabezado, BorderLayout.NORTH);
        fondo.add(scroll);
        frame.setContentPane(fondo);
        frame.setTitle("Maracaibo Viajes · " + titulo);
        frame.setResizable(true);
        frame.setMinimumSize(new Dimension(400,300));
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setSize(Math.min(ancho,pantalla.width),Math.min(alto,pantalla.height));
        frame.setLocationRelativeTo(null);
        return vista;
    }

    static void detalleAsientos(JFrame frame, String titulo, JPanel asientos,
            JLabel asiento, JLabel clase, JLabel estado, JLabel precio, JButton... botones) {
        ventana(frame, titulo, 760, 680);
        JPanel fondo = (JPanel) frame.getContentPane();
        asientos.setLayout(null);
        Rectangle limites = null;
        for (Component c : asientos.getComponents()) {
            limites = limites == null ? c.getBounds() : limites.union(c.getBounds());
        }
        if (limites != null) {
            for (Component c : asientos.getComponents()) {
                c.setLocation(c.getX()-limites.x+8, c.getY()-limites.y+8);
            }
            asientos.setPreferredSize(new Dimension(limites.width+16, limites.height+16));
        }
        JPanel cabina = new JPanel(new GridBagLayout());
        cabina.setBackground(SUPERFICIE);
        cabina.add(asientos);
        JScrollPane mapa = new JScrollPane(cabina);
        mapa.getVerticalScrollBar().setUnitIncrement(30);

        JPanel ficha = new JPanel();
        Formulario detalle = new Formulario(ficha);
        detalle.titulo("Detalle del asiento");
        detalle.grupo("Asiento/Clase/Estado/Precio", asiento, clase, estado, precio);
        if (botones.length > 0) detalle.grupo("Continuar/Al azar", botones);
        detalle.espacio();
        JScrollPane lateral = new JScrollPane(ficha);
        lateral.getVerticalScrollBar().setUnitIncrement(24);
        JPanel columnas = new JPanel(new BorderLayout(14,12));
        columnas.setOpaque(false);
        columnas.add(mapa, BorderLayout.CENTER);
        Runnable distribuir = () -> {
            boolean estrecha = columnas.getWidth() < 570;
            String posicion = estrecha ? BorderLayout.SOUTH : BorderLayout.EAST;
            BorderLayout layout = (BorderLayout) columnas.getLayout();
            if (!posicion.equals(layout.getConstraints(lateral))) {
                columnas.remove(lateral);
                lateral.setPreferredSize(estrecha ? new Dimension(1,215) : new Dimension(235,1));
                columnas.add(lateral,posicion);
                columnas.revalidate();
            }
        };
        columnas.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { distribuir.run(); }
        });
        BorderLayout layout = (BorderLayout) fondo.getLayout();
        fondo.remove(layout.getLayoutComponent(BorderLayout.CENTER));
        fondo.add(columnas, BorderLayout.CENTER);
        distribuir.run();
    }

    void espacio() { fila(Box.createVerticalGlue(),1); }
}
