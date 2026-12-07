package UI;

import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

/** Configuración visual compartida por las ventanas de la aplicación. */
public final class EstiloAplicacion {

    public static final Color TINTA = new Color(29, 40, 64);
    public static final Color AZUL = new Color(0, 107, 119);
    public static final Color TURQUESA = new Color(13, 148, 136);
    public static final Color FONDO = new Color(246, 248, 252);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color BORDE = new Color(213, 221, 232);
    private static boolean escuchaVentanasInstalado;

    private EstiloAplicacion() {
    }

    public static void aplicar() {
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (Exception ex) {
            // Si Nimbus no está disponible, la aplicación conserva el tema instalado.
        }

        Font texto = new Font("Segoe UI", Font.PLAIN, 14);
        Font boton = new Font("Segoe UI", Font.BOLD, 14);

        UIManager.put("defaultFont", texto);
        UIManager.put("control", FONDO);
        UIManager.put("controlText", TINTA);
        UIManager.put("text", TINTA);
        UIManager.put("nimbusBase", new Color(31, 58, 92));
        UIManager.put("nimbusBlueGrey", new Color(225, 231, 240));
        UIManager.put("nimbusLightBackground", SUPERFICIE);
        UIManager.put("nimbusFocus", TURQUESA);
        UIManager.put("nimbusSelectionBackground", AZUL);
        UIManager.put("nimbusSelectedText", SUPERFICIE);

        UIManager.put("Panel.background", FONDO);
        UIManager.put("Label.font", texto);
        UIManager.put("Label.foreground", TINTA);

        UIManager.put("Button.font", boton);
        UIManager.put("Button.background", AZUL);
        UIManager.put("Button.foreground", SUPERFICIE);
        UIManager.put("Button.focusPainted", false);
        UIManager.put("Button.contentMargins", new java.awt.Insets(3, 12, 3, 12));

        Border campo = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1),
                BorderFactory.createEmptyBorder(2, 9, 2, 9));
        UIManager.put("TextField.font", texto);
        UIManager.put("TextField.background", SUPERFICIE);
        UIManager.put("TextField.foreground", TINTA);
        UIManager.put("TextField.caretForeground", TURQUESA);
        UIManager.put("TextField.border", campo);
        UIManager.put("PasswordField.font", texto);
        UIManager.put("PasswordField.background", SUPERFICIE);
        UIManager.put("PasswordField.foreground", TINTA);
        UIManager.put("PasswordField.caretForeground", TURQUESA);
        UIManager.put("PasswordField.border", campo);
        UIManager.put("ComboBox.font", texto);
        UIManager.put("ComboBox.background", SUPERFICIE);
        UIManager.put("ComboBox.foreground", TINTA);

        UIManager.put("Table.font", texto);
        UIManager.put("Table.foreground", TINTA);
        UIManager.put("Table.background", SUPERFICIE);
        UIManager.put("Table.alternateRowColor", new Color(243, 247, 252));
        UIManager.put("Table.gridColor", new Color(231, 236, 243));
        UIManager.put("Table.selectionBackground", new Color(219, 234, 254));
        UIManager.put("Table.selectionForeground", TINTA);
        UIManager.put("TableHeader.font", boton);
        UIManager.put("TableHeader.background", new Color(235, 241, 249));
        UIManager.put("TableHeader.foreground", TINTA);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());

        if (!escuchaVentanasInstalado) {
            AWTEventListener escuchaVentanas = event -> {
                if (event instanceof WindowEvent ventana
                        && ventana.getID() == WindowEvent.WINDOW_OPENED
                        && !(ventana.getWindow() instanceof VistaPrincipal) && !(ventana.getWindow() instanceof OpcionesSeleccionarUno)) {
                    SwingUtilities.invokeLater(() -> aplicarA(ventana.getWindow()));
                }
            };
            Toolkit.getDefaultToolkit().addAWTEventListener(escuchaVentanas, AWTEvent.WINDOW_EVENT_MASK);
            escuchaVentanasInstalado = true;
        }
    }

    public static void aplicarA(Component componente) {
        if (componente instanceof JTextField campo) {
            campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            campo.setForeground(TINTA);
            campo.setBackground(SUPERFICIE);
            campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDE),
                    BorderFactory.createEmptyBorder(2, 9, 2, 9)));
        } else if (componente instanceof JPasswordField campo) {
            campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            campo.setForeground(TINTA);
            campo.setBackground(SUPERFICIE);
            campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDE),
                    BorderFactory.createEmptyBorder(2, 9, 2, 9)));
        } else if (componente instanceof JComboBox<?> lista) {
            lista.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            lista.setForeground(TINTA);
            lista.setBackground(SUPERFICIE);
        } else if (componente instanceof JButton boton
                && boton.getText() != null && !boton.getText().isBlank()) {
            boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            boolean secundario = Boolean.TRUE.equals(boton.getClientProperty("secundario"));
            boton.setForeground(secundario ? TINTA : SUPERFICIE);
            boton.setBackground(secundario ? new Color(225,241,240) : AZUL);
            boton.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                @Override public void paint(java.awt.Graphics g, JComponent c) {
                    var dibujo = (java.awt.Graphics2D) g.create();
                    dibujo.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                            java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    Color base = boton.getBackground();
                    dibujo.setColor(boton.getModel().isPressed() ? base.darker()
                            : boton.getModel().isRollover() ? (secundario ? new Color(201,229,228) : new Color(0,83,95)) : base);
                    dibujo.fillRoundRect(0,0,c.getWidth(),c.getHeight(),16,16);
                    if (boton.hasFocus()) {
                        dibujo.setColor(boton.getForeground());
                        dibujo.drawRoundRect(3,3,c.getWidth()-7,c.getHeight()-7,12,12);
                    }
                    super.paint(dibujo,c);
                    dibujo.dispose();
                }
            });
            boton.setOpaque(false);
            boton.setRolloverEnabled(true);
            boton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        } else if (componente instanceof JLabel etiqueta
                && etiqueta.getText() != null && !etiqueta.getText().isBlank()) {
            Font fuente = etiqueta.getFont();
            int tamaño = Math.max(13, Math.min(32, fuente.getSize()));
            etiqueta.setFont(new Font("Segoe UI", fuente.getStyle(), tamaño));
        } else if (componente instanceof JTable tabla) {
            tabla.setShowVerticalLines(false);
            tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            tabla.setRowHeight(Math.max(tabla.getRowHeight(), 30));
            tabla.setForeground(TINTA);
            tabla.setBackground(SUPERFICIE);
            tabla.setSelectionBackground(new Color(219, 234, 254));
            tabla.setSelectionForeground(TINTA);
            tabla.setGridColor(new Color(231, 236, 243));
            tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
            tabla.getTableHeader().setBackground(new Color(235, 241, 249));
            tabla.getTableHeader().setForeground(TINTA);
        } else if (componente instanceof JScrollPane scroll) {
            scroll.setBorder(BorderFactory.createEmptyBorder());
        }

        if (componente instanceof Container contenedor) {
            if (contenedor instanceof JComponent panel
                && !Boolean.TRUE.equals(panel.getClientProperty("estiloAplicacionInstalado"))) {
                panel.putClientProperty("estiloAplicacionInstalado", true);
                contenedor.addContainerListener(new ContainerAdapter() {
                    @Override
                    public void componentAdded(ContainerEvent event) {
                        SwingUtilities.invokeLater(() -> aplicarA(event.getChild()));
                    }
                });
            }
            for (Component hijo : contenedor.getComponents()) {
                aplicarA(hijo);
            }
        }
    }
}
