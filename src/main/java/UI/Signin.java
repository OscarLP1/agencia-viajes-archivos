package UI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import logica.AgenciaDeViajes;
import logica.Usuario;

/** Formulario de registro de clientes. */
public class Signin extends JPanel {

    private final AgenciaDeViajes agencia = new AgenciaDeViajes();
    private final JTextField txtCedula = entrada();
    private final JTextField txtNombre = entrada();
    private final JTextField txtApellido = entrada();
    private final JTextField txtCorreo = entrada();
    private final JPasswordField txtContraseña = new JPasswordField();
    private final Runnable alIniciarSesion;

    public Signin() {
        this(() -> { });
    }

    public Signin(Runnable alIniciarSesion) {
        this.alIniciarSesion = alIniciarSesion;
        setOpaque(true);
        setBackground(Color.WHITE);
        setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(430, 570));

        JLabel titulo = new JLabel("Crea tu cuenta");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titulo.setForeground(EstiloAplicacion.TINTA);
        titulo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel("Tus próximos viajes empiezan aquí.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitulo.setForeground(new Color(105, 119, 139));
        subtitulo.setAlignmentX(LEFT_ALIGNMENT);

        configurarEntrada(txtContraseña);
        txtContraseña.setToolTipText("Contraseña");

        add(titulo);
        add(javax.swing.Box.createVerticalStrut(7));
        add(subtitulo);
        add(javax.swing.Box.createVerticalStrut(22));
        add(fila(campo("CÉDULA", txtCedula), campo("NOMBRE", txtNombre)));
        add(javax.swing.Box.createVerticalStrut(14));
        add(fila(campo("APELLIDO", txtApellido), campo("CORREO ELECTRÓNICO", txtCorreo)));
        add(javax.swing.Box.createVerticalStrut(14));
        add(campo("CONTRASEÑA", txtContraseña));
        add(javax.swing.Box.createVerticalStrut(22));

        Login.BotonPrincipal registrar = new Login.BotonPrincipal("Crear cuenta");
        registrar.addActionListener(event -> registrar());
        add(registrar);

        JPanel pie = new JPanel(new GridLayout(1, 2, 0, 0));
        pie.setOpaque(false);
        pie.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        JLabel pregunta = new JLabel("¿Ya tienes cuenta?");
        pregunta.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pregunta.setForeground(new Color(105, 119, 139));
        JButton iniciar = new JButton("Inicia sesión");
        iniciar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        iniciar.setForeground(EstiloAplicacion.AZUL);
        iniciar.setBorderPainted(false);
        iniciar.setContentAreaFilled(false);
        iniciar.setFocusPainted(false);
        iniciar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        iniciar.setHorizontalAlignment(SwingConstants.LEFT);
        iniciar.addActionListener(event -> alIniciarSesion.run());
        pie.add(pregunta);
        pie.add(iniciar);
        add(pie);
    }

    private void registrar() {
        String cedulaTexto = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String correo = txtCorreo.getText().trim();
        char[] contraseña = txtContraseña.getPassword();

        if (cedulaTexto.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty() || contraseña.length == 0) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos para crear tu cuenta.", "Faltan datos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Pattern.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", correo)) {
            JOptionPane.showMessageDialog(this, "Revisa el formato del correo electrónico.", "Correo no válido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final int cedula;
        try {
            cedula = Integer.parseInt(cedulaTexto);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cédula debe contener solo números.", "Cédula no válida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        agencia.leerUsuarios();
        for (Usuario cliente : agencia.getClientes()) {
            if (cliente.getCedula() == cedula) {
                JOptionPane.showMessageDialog(this, "Ya existe una cuenta con esa cédula.", "Cuenta existente", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (cliente.getCorreo().equalsIgnoreCase(correo)) {
                JOptionPane.showMessageDialog(this, "Ya existe una cuenta con ese correo.", "Cuenta existente", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Usuario cliente = new Usuario();
        cliente.setCedula(cedula);
        cliente.setNombre(nombre);
        cliente.setApellido(apellido);
        cliente.setCorreo(correo);
        cliente.setPassword(new String(contraseña));
        agencia.getClientes().add(cliente);
        agencia.crearUsuario(agencia.getClientes());
        Arrays.fill(contraseña, '\0');

        JOptionPane.showMessageDialog(this, "Tu cuenta quedó creada. Ya puedes iniciar sesión.", "Registro listo", JOptionPane.INFORMATION_MESSAGE);
        txtCedula.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtCorreo.setText("");
        txtContraseña.setText("");
        alIniciarSesion.run();
    }

    private static JTextField entrada() {
        JTextField entrada = new JTextField();
        configurarEntrada(entrada);
        return entrada;
    }

    private static void configurarEntrada(JTextField entrada) {
        entrada.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        entrada.setForeground(EstiloAplicacion.TINTA);
        entrada.setBackground(new Color(249, 251, 254));
        entrada.setBorder(Login.bordeCampo());
        entrada.setPreferredSize(new Dimension(200, 44));
    }

    private static JPanel fila(JPanel izquierda, JPanel derecha) {
        JPanel fila = new JPanel(new GridLayout(1, 2, 14, 0));
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        fila.setAlignmentX(LEFT_ALIGNMENT);
        fila.add(izquierda);
        fila.add(derecha);
        return fila;
    }

    private static JPanel campo(String rotulo, JTextField entrada) {
        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel etiqueta = new JLabel(rotulo);
        etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 12));
        etiqueta.setForeground(new Color(80, 96, 118));
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(entrada, BorderLayout.CENTER);
        return panel;
    }
}
