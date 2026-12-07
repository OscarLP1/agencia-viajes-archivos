package UI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import logica.AgenciaDeViajes;

/** Formulario de acceso de clientes y administración. */
public class Login extends JPanel {

    private final AgenciaDeViajes agencia = new AgenciaDeViajes();
    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField pwdContraseña = new JPasswordField();

    public Login() {
        this(() -> { });
    }

    public Login(Runnable alRegistrar) {
        setOpaque(true);
        setBackground(Color.WHITE);
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(420, 430));

        JLabel titulo = new JLabel("Inicia sesión");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titulo.setForeground(EstiloAplicacion.TINTA);

        JLabel subtitulo = new JLabel("Ingresa a tu cuenta para continuar.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitulo.setForeground(new Color(105, 119, 139));

        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtUsuario.setForeground(EstiloAplicacion.TINTA);
        txtUsuario.setBackground(new Color(249, 251, 254));
        txtUsuario.setBorder(bordeCampo());
        txtUsuario.setPreferredSize(new Dimension(420, 48));
        txtUsuario.setToolTipText("Correo electrónico");

        pwdContraseña.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        pwdContraseña.setForeground(EstiloAplicacion.TINTA);
        pwdContraseña.setBackground(new Color(249, 251, 254));
        pwdContraseña.setBorder(bordeCampo());
        pwdContraseña.setPreferredSize(new Dimension(420, 48));
        pwdContraseña.setToolTipText("Contraseña");

        agregar(titulo, 0, 5);
        agregar(subtitulo, 1, 34);
        agregar(campo("CORREO ELECTRÓNICO", txtUsuario), 2, 18);
        agregar(campo("CONTRASEÑA", pwdContraseña), 3, 26);

        BotonPrincipal ingresar = new BotonPrincipal("Iniciar sesión");
        ingresar.addActionListener(event -> iniciarSesion());
        agregar(ingresar, 4, 16);
        txtUsuario.addActionListener(event -> pwdContraseña.requestFocusInWindow());
        pwdContraseña.addActionListener(event -> iniciarSesion());

        JPanel pie = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        pie.setOpaque(false);
        JLabel pregunta = new JLabel("¿Aún no tienes cuenta?");
        pregunta.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pregunta.setForeground(new Color(105, 119, 139));
        JButton crearCuenta = new JButton("Regístrate");
        crearCuenta.setFont(new Font("Segoe UI", Font.BOLD, 14));
        crearCuenta.setForeground(EstiloAplicacion.AZUL);
        crearCuenta.setBorderPainted(false);
        crearCuenta.setContentAreaFilled(false);
        crearCuenta.setFocusPainted(false);
        crearCuenta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        crearCuenta.setHorizontalAlignment(SwingConstants.LEFT);
        crearCuenta.addActionListener(event -> alRegistrar.run());
        pie.add(pregunta);
        pie.add(crearCuenta);
        agregar(pie, 5, 0);
    }

    private void agregar(java.awt.Component componente, int fila, int espacioInferior) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridx = 0;
        restricciones.gridy = fila;
        restricciones.weightx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.insets = new Insets(0, 0, espacioInferior, 0);
        add(componente, restricciones);
    }

    private void iniciarSesion() {
        char[] password = pwdContraseña.getPassword();
        if ("admin@gmail.com".equalsIgnoreCase(txtUsuario.getText().trim())
                && Arrays.equals("12345".toCharArray(), password)) {
            Admin manager = new Admin();
            manager.setLocationRelativeTo(this);
            manager.setVisible(true);
            return;
        }

        if (txtUsuario.getText().isBlank() || password.length == 0) {
            JOptionPane.showMessageDialog(this, "Escribe tu correo y contraseña para continuar.", "Faltan datos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        agencia.leerUsuarios();
        int indice = -1;
        for (int i = 0; i < agencia.getClientes().size(); i++) {
            var cliente = agencia.getClientes().get(i);
            if (cliente.getCorreo().equalsIgnoreCase(txtUsuario.getText().trim())
                    && Arrays.equals(cliente.getPassword().toCharArray(), password)) {
                indice = i;
                break;
            }
        }

        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "No encontramos una cuenta con esos datos.", "No se pudo iniciar sesión", JOptionPane.ERROR_MESSAGE);
            Arrays.fill(password, '\0');
            return;
        }

        agencia.guardarUsuarioActual(agencia.getClientes().get(indice));
        OpcionesSeleccionarUno ventana = new OpcionesSeleccionarUno();
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
        txtUsuario.setText("");
        pwdContraseña.setText("");
        Arrays.fill(password, '\0');
    }

    private static JPanel campo(String rotulo, JTextField entrada) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        JLabel etiqueta = new JLabel(rotulo);
        etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 12));
        etiqueta.setForeground(new Color(80, 96, 118));
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(entrada, BorderLayout.CENTER);
        return panel;
    }

    static javax.swing.border.Border bordeCampo() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(216, 225, 237), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    static final class BotonPrincipal extends JButton {

        private boolean sobre;

        BotonPrincipal(String texto) {
            super(texto);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setAlignmentX(LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(420, 50));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent event) {
                    sobre = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent event) {
                    sobre = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(sobre ? new Color(29, 78, 216) : EstiloAplicacion.AZUL);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
