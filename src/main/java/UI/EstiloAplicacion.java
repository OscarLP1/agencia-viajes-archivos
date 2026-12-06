package UI;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

/** Configuración visual compartida por las ventanas de la aplicación. */
public final class EstiloAplicacion {

    private static final Color TINTA = new Color(29, 40, 64);
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color TURQUESA = new Color(13, 148, 136);
    private static final Color FONDO = new Color(246, 248, 252);
    private static final Color SUPERFICIE = Color.WHITE;
    private static final Color BORDE = new Color(213, 221, 232);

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
    }
}
