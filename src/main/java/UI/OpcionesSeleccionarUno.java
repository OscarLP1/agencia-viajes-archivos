package UI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import logica.AgenciaDeViajes;
import logica.TarjetaCredito;
import logica.Usuario;
import logica.Vuelo;

/** Dashboard del cliente y punto de entrada a las funciones de viaje. */
public class OpcionesSeleccionarUno extends JFrame {

    private static final Color TINTA = new Color(29, 40, 64);
    private static final Color AZUL = new Color(0, 107, 119);
    private static final Color FONDO = new Color(245, 248, 252);
    private static final Color TEXTO_SECUNDARIO = new Color(103, 119, 141);

    private final AgenciaDeViajes agencia = new AgenciaDeViajes();
    private final List<BotonNavegacion> botonesNavegacion = new ArrayList<>();
    private final JPanel barraLateral = new JPanel();
    private final JPanel areaTrabajo = new JPanel(new BorderLayout());
    private final JPanel panelAcciones = new JPanel();
    private final JLabel tituloBarra = new JLabel();
    private final JLabel nombreBarra = new JLabel();
    private final JLabel avatarBarra = new JLabel("V", SwingConstants.CENTER);
    private final JLabel nombreLateral = new JLabel("Viajero");
    private final JLabel avatarLateral = new JLabel("V", SwingConstants.CENTER);
    private String nombreCompleto = "Viajero";
    private String nombreCorto = "Viajero";
    private String iniciales = "V";
    private ArrayList<Vuelo> listaVuelos = new ArrayList<>();

    public OpcionesSeleccionarUno() {
        super("Maracaibo Viajes · Panel de viajero");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(680, 560));

        cargarUsuarioActualInfo();
        construirInterfaz();

        Dimension pantalla = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getSize();
        setSize(Math.max(680, Math.min(1240, pantalla.width - 24)),
                Math.max(560, Math.min(820, pantalla.height - 24)));
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                ajustarResponsive();
            }
        });
        ajustarResponsive();
        setLocationRelativeTo(null);
    }

    private void construirInterfaz() {
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(FONDO);
        shell.add(construirBarraLateral(), BorderLayout.WEST);
        shell.add(construirAreaPrincipal(), BorderLayout.CENTER);
        setContentPane(shell);

        URL icono = getClass().getResource("/Maracaibo.png");
        if (icono != null) {
            setIconImage(new ImageIcon(icono).getImage());
        }
        mostrarInicio();
    }

    private JPanel construirBarraLateral() {
        barraLateral.setLayout(new BorderLayout());
        barraLateral.setBackground(new Color(17, 37, 64));
        barraLateral.setBorder(BorderFactory.createEmptyBorder(22, 12, 16, 12));

        JPanel parteSuperior = new JPanel();
        parteSuperior.setOpaque(false);
        parteSuperior.setLayout(new javax.swing.BoxLayout(parteSuperior, javax.swing.BoxLayout.Y_AXIS));

        JLabel marca = new JLabel("MARACAIBO");
        marca.setFont(new Font("Segoe UI", Font.BOLD, 18));
        marca.setForeground(Color.WHITE);
        marca.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtituloMarca = new JLabel("VIAJES  ·  TU ESPACIO");
        subtituloMarca.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        subtituloMarca.setForeground(new Color(169, 190, 217));
        subtituloMarca.setAlignmentX(LEFT_ALIGNMENT);
        parteSuperior.add(marca);
        parteSuperior.add(javax.swing.Box.createVerticalStrut(4));
        parteSuperior.add(subtituloMarca);
        parteSuperior.add(javax.swing.Box.createVerticalStrut(30));

        JLabel seccion = new JLabel("MENÚ PRINCIPAL");
        seccion.setFont(new Font("Segoe UI", Font.BOLD, 10));
        seccion.setForeground(new Color(151, 171, 198));
        seccion.setAlignmentX(LEFT_ALIGNMENT);
        parteSuperior.add(seccion);
        parteSuperior.add(javax.swing.Box.createVerticalStrut(10));
        barraLateral.add(parteSuperior, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new javax.swing.BoxLayout(menu, javax.swing.BoxLayout.Y_AXIS));
        menu.add(crearBotonNavegacion("Inicio", "inicio", this::mostrarInicio));
        menu.add(javax.swing.Box.createVerticalStrut(7));
        menu.add(crearBotonNavegacion("Consultar vuelos", "buscar", this::consultarVuelos));
        menu.add(javax.swing.Box.createVerticalStrut(7));
        menu.add(crearBotonNavegacion("Reservar vuelo", "fecha", this::reservarVuelo));
        menu.add(javax.swing.Box.createVerticalStrut(7));
        menu.add(crearBotonNavegacion("Mis boletos", "boleto", this::pagarBoletos));
        menu.add(javax.swing.Box.createVerticalStrut(7));
        menu.add(crearBotonNavegacion("Tarjetas", "tarjeta", this::gestionarTarjetas));
        menu.add(javax.swing.Box.createVerticalStrut(7));
        menu.add(crearBotonNavegacion("Mi perfil", "perfil", this::editarPerfil));
        barraLateral.add(menu, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(10, 0));
        pie.setOpaque(false);
        avatarLateral.setOpaque(true);
        avatarLateral.setBackground(new Color(43, 81, 127));
        avatarLateral.setForeground(Color.WHITE);
        avatarLateral.setFont(new Font("Segoe UI", Font.BOLD, 14));
        avatarLateral.setPreferredSize(new Dimension(38, 38));
        avatarLateral.setBorder(BorderFactory.createLineBorder(new Color(90, 126, 169), 1, true));
        nombreLateral.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nombreLateral.setForeground(Color.WHITE);
        pie.add(avatarLateral, BorderLayout.WEST);
        pie.add(nombreLateral, BorderLayout.CENTER);

        JButton salir = new JButton("Cerrar sesión", new IconoViaje("salir",20,true));
        salir.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        salir.setForeground(new Color(205, 218, 235));
        salir.setHorizontalAlignment(SwingConstants.LEFT);
        salir.setBorder(BorderFactory.createEmptyBorder(12, 2, 2, 2));
        salir.getAccessibleContext().setAccessibleName("Cerrar sesión");
        salir.setIconTextGap(10);
        salir.setContentAreaFilled(false);
        salir.setFocusPainted(false);
        salir.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        salir.addActionListener(event -> dispose());

        JPanel pieCompleto = new JPanel(new BorderLayout(0, 8));
        pieCompleto.setOpaque(false);
        pieCompleto.add(pie, BorderLayout.CENTER);
        pieCompleto.add(salir, BorderLayout.SOUTH);
        salir.setToolTipText("Cerrar sesión");
        barraLateral.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                boolean estrecha = barraLateral.getWidth() < 150;
                marca.setText(estrecha ? "MV" : "MARACAIBO");
                subtituloMarca.setVisible(!estrecha);
                seccion.setVisible(!estrecha);
                pie.setVisible(!estrecha);
                salir.setText(estrecha ? "" : "Cerrar sesión");
                salir.setHorizontalAlignment(estrecha ? SwingConstants.CENTER : SwingConstants.LEFT);
            }
        });
        barraLateral.add(pieCompleto, BorderLayout.SOUTH);
        return barraLateral;
    }

    private BotonNavegacion crearBotonNavegacion(String texto, String recurso, Runnable accion) {
        BotonNavegacion boton = new BotonNavegacion(texto, new IconoViaje(recurso,22,true));
        boton.addActionListener(event -> accion.run());
        botonesNavegacion.add(boton);
        return boton;
    }

    private JPanel construirAreaPrincipal() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(FONDO);
        area.add(construirBarraSuperior(), BorderLayout.NORTH);
        area.add(areaTrabajo, BorderLayout.CENTER);
        return area;
    }

    private JPanel construirBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setBackground(Color.WHITE);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 235, 243)),
                BorderFactory.createEmptyBorder(14, 26, 14, 28)));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new javax.swing.BoxLayout(textos, javax.swing.BoxLayout.Y_AXIS));
        tituloBarra.setText("¡Hola, " + nombreCorto + "!");
        tituloBarra.setFont(new Font("Segoe UI", Font.BOLD, 19));
        tituloBarra.setForeground(TINTA);
        JLabel ayuda = new JLabel("¿Listo para planear tu próximo viaje?");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(TEXTO_SECUNDARIO);
        textos.add(tituloBarra);
        textos.add(javax.swing.Box.createVerticalStrut(2));
        textos.add(ayuda);
        barra.add(textos, BorderLayout.WEST);

        JPanel perfil = new JPanel(new BorderLayout(10, 0));
        perfil.setOpaque(false);
        JPanel nombreYCorreo = new JPanel();
        nombreYCorreo.setOpaque(false);
        nombreYCorreo.setLayout(new javax.swing.BoxLayout(nombreYCorreo, javax.swing.BoxLayout.Y_AXIS));
        nombreBarra.setText(nombreCompleto);
        nombreBarra.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nombreBarra.setForeground(TINTA);
        JLabel estado = new JLabel("Pasajero");
        estado.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        estado.setForeground(TEXTO_SECUNDARIO);
        nombreYCorreo.add(nombreBarra);
        nombreYCorreo.add(estado);
        avatarBarra.setText(iniciales);
        avatarBarra.setOpaque(true);
        avatarBarra.setBackground(new Color(225, 236, 252));
        avatarBarra.setForeground(AZUL);
        avatarBarra.setFont(new Font("Segoe UI", Font.BOLD, 13));
        avatarBarra.setPreferredSize(new Dimension(38, 38));
        perfil.add(nombreYCorreo, BorderLayout.CENTER);
        perfil.add(avatarBarra, BorderLayout.EAST);
        barra.add(perfil, BorderLayout.EAST);
        return barra;
    }

    private JPanel construirDashboard() {
        PanelDesplazable contenido = new PanelDesplazable();
        contenido.setBackground(FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(24, 28, 30, 28));
        java.awt.GridBagConstraints fila = new java.awt.GridBagConstraints();
        fila.gridx = 0;
        fila.weightx = 1;
        fila.fill = java.awt.GridBagConstraints.HORIZONTAL;
        fila.anchor = java.awt.GridBagConstraints.WEST;
        fila.insets = new java.awt.Insets(0, 0, 24, 0);

        fila.gridy = 0;
        contenido.add(construirHero(), fila);

        JLabel tituloAcciones = new JLabel("¿Qué quieres hacer hoy?");
        tituloAcciones.setFont(new Font("Segoe UI", Font.BOLD, 21));
        tituloAcciones.setForeground(TINTA);
        fila.gridy = 1;
        fila.insets = new java.awt.Insets(0, 0, 5, 0);
        contenido.add(tituloAcciones, fila);

        JLabel descripcionAcciones = new JLabel("Gestiona tu viaje desde un solo lugar.");
        descripcionAcciones.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descripcionAcciones.setForeground(TEXTO_SECUNDARIO);
        fila.gridy = 2;
        fila.insets = new java.awt.Insets(0, 0, 16, 0);
        contenido.add(descripcionAcciones, fila);

        panelAcciones.removeAll();
        panelAcciones.setOpaque(false);
        panelAcciones.setLayout(new GridLayout(0, getWidth() < 980 ? 1 : 2, 14, 14));
        panelAcciones.add(new TarjetaAccion("Buscar vuelos", "Compara horarios, destinos y tarifas.", "buscar", this::consultarVuelos));
        panelAcciones.add(new TarjetaAccion("Reservar un vuelo", "Elige tu itinerario y tus asientos.", "fecha", this::reservarVuelo));
        panelAcciones.add(new TarjetaAccion("Pagar boletos", "Continúa con el pago de tu reserva.", "boleto", this::pagarBoletos));
        panelAcciones.add(new TarjetaAccion("Mis tarjetas", "Administra tus métodos de pago.", "tarjeta", this::gestionarTarjetas));
        panelAcciones.add(new TarjetaAccion("Mi perfil", "Revisa o actualiza tus datos.", "perfil", this::editarPerfil));
        fila.gridy = 3;
        fila.insets = new java.awt.Insets(0, 0, 0, 0);
        contenido.add(panelAcciones, fila);

        JScrollPane desplazamiento = new JScrollPane(contenido);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.getViewport().setBackground(FONDO);
        areaTrabajo.removeAll();
        areaTrabajo.add(desplazamiento, BorderLayout.CENTER);
        areaTrabajo.revalidate();
        areaTrabajo.repaint();
        return areaTrabajo;
    }

    private JPanel construirHero() {
        JPanel hero = new JPanel(new BorderLayout(18, 0)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(20, 54, 92), getWidth(), getHeight(), new Color(0, 107, 119)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 24));
        hero.setPreferredSize(new Dimension(700, 210));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));

        JPanel texto = new JPanel();
        texto.setOpaque(false);
        texto.setLayout(new javax.swing.BoxLayout(texto, javax.swing.BoxLayout.Y_AXIS));
        JLabel sobrelinea = new JLabel("TU PRÓXIMO DESTINO EMPIEZA AQUÍ");
        sobrelinea.setFont(new Font("Segoe UI", Font.BOLD, 10));
        sobrelinea.setForeground(new Color(193, 220, 255));
        JLabel titulo = new JLabel("Viajar empieza con una idea.");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        titulo.setForeground(Color.WHITE);
        JLabel descripcion = new JLabel("Encuentra un vuelo y arma un itinerario a tu medida.");
        descripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descripcion.setForeground(new Color(226, 238, 255));
        JButton buscar = new JButton("Explorar vuelos  →");
        buscar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        buscar.setForeground(AZUL);
        buscar.setBackground(Color.WHITE);
        buscar.setFocusPainted(false);
        buscar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        buscar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        buscar.setAlignmentX(LEFT_ALIGNMENT);
        buscar.addActionListener(event -> consultarVuelos());

        sobrelinea.setAlignmentX(LEFT_ALIGNMENT);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        descripcion.setAlignmentX(LEFT_ALIGNMENT);
        texto.add(sobrelinea);
        texto.add(javax.swing.Box.createVerticalStrut(10));
        texto.add(titulo);
        texto.add(javax.swing.Box.createVerticalStrut(6));
        texto.add(descripcion);
        texto.add(javax.swing.Box.createVerticalStrut(18));
        texto.add(buscar);
        hero.add(texto, BorderLayout.CENTER);

        ImageIcon icono = cargarIcono("/Avion2.png", 132);
        if (icono != null) {
            JLabel ilustracion = new JLabel(icono);
            ilustracion.setHorizontalAlignment(SwingConstants.CENTER);
            hero.add(ilustracion, BorderLayout.EAST);
        }
        return hero;
    }

    private void ajustarResponsive() {
        boolean compacto = getWidth() < 980;
        barraLateral.setPreferredSize(new Dimension(compacto ? 72 : 232, 1));
        for (BotonNavegacion boton : botonesNavegacion) {
            boton.setCompacto(compacto);
        }
        if (panelAcciones.getComponentCount() > 0) {
            panelAcciones.setLayout(new GridLayout(0, compacto ? 1 : 2, 14, 14));
            panelAcciones.revalidate();
        }
        getContentPane().revalidate();
    }

    private void mostrarInicio() {
        construirDashboard();
    }

    private void consultarVuelos() {
        cargarPanel(new ConsultarVuelos(), "Explora vuelos", "Compara destinos, horarios y tarifas.");
    }

    private void reservarVuelo() {
        borrarDatosReservaIncompleta();
        try (FileWriter escritor = new FileWriter("vuelosagregados.ser")) {
            escritor.write("");
        } catch (IOException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "No se pudo preparar la reserva. Intenta de nuevo.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        cargarPanel(new ReservarVuelos(), "Reserva tu viaje", "Elige un itinerario y revisa tus asientos.");
    }

    private void pagarBoletos() {
        agencia.guardarTarjetaActual((TarjetaCredito) null);
        cargarPanel(new PagoDeBoletos(), "Tus boletos", "Revisa tus reservas y continúa con el pago.");
    }

    private void gestionarTarjetas() {
        cargarPanel(new TarjetasCredito(), "Métodos de pago", "Administra las tarjetas guardadas en tu cuenta.");
    }

    private void editarPerfil() {
        cargarPanel(new EditarInformacion(), "Tu perfil", "Actualiza los datos de tu cuenta.");
    }

    private void cargarPanel(JPanel panel, String seccion, String descripcion) {
        EstiloAplicacion.aplicarA(panel);
        panel.setBackground(Color.WHITE);

        JPanel modulo = new JPanel(new BorderLayout(0, 18));
        modulo.setBackground(FONDO);
        modulo.setBorder(BorderFactory.createEmptyBorder(18, 24, 24, 24));

        JPanel cabecera = new JPanel(new BorderLayout(16, 0));
        cabecera.setOpaque(false);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new javax.swing.BoxLayout(textos, javax.swing.BoxLayout.Y_AXIS));
        JLabel ruta = new JLabel(seccion);
        ruta.setFont(new Font("Segoe UI", Font.BOLD, 23));
        ruta.setForeground(AZUL);
        JLabel ayuda = new JLabel(descripcion);
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ayuda.setForeground(TEXTO_SECUNDARIO);
        textos.add(ruta);
        textos.add(javax.swing.Box.createVerticalStrut(4));
        textos.add(ayuda);
        cabecera.add(textos, BorderLayout.CENTER);

        JButton volver = new JButton("Regresar", new IconoViaje("regresar",18,false));
        volver.putClientProperty("secundario", true);
        volver.setFont(new Font("Segoe UI", Font.BOLD, 12));
        volver.setForeground(AZUL);
        volver.setBackground(Color.WHITE);
        volver.setIconTextGap(8);
        volver.setContentAreaFilled(false);
        volver.setToolTipText("Regresar al inicio");
        volver.setFocusPainted(false);
        volver.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        volver.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(219, 229, 242), 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        volver.addActionListener(event -> mostrarInicio());
        cabecera.add(volver, BorderLayout.EAST);
        modulo.add(cabecera, BorderLayout.NORTH);

        JPanel superficie = new JPanel(new BorderLayout());
        superficie.setBackground(Color.WHITE);
        superficie.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 232, 241), 1, true),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        JScrollPane desplazamiento = new JScrollPane(panel);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(24);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.setBackground(Color.WHITE);
        desplazamiento.getViewport().setBackground(Color.WHITE);
        desplazamiento.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        desplazamiento.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        superficie.add(desplazamiento, BorderLayout.CENTER);
        modulo.add(superficie, BorderLayout.CENTER);

        areaTrabajo.removeAll();
        areaTrabajo.add(modulo, BorderLayout.CENTER);
        areaTrabajo.revalidate();
        areaTrabajo.repaint();
    }

    private void cargarUsuarioActualInfo() {
        Usuario usuario = agencia.leerUsuarioActual();
        if (usuario == null) {
            return;
        }
        nombreCompleto = ((usuario.getNombre() == null ? "" : usuario.getNombre().trim()) + " "
                + (usuario.getApellido() == null ? "" : usuario.getApellido().trim())).trim();
        if (nombreCompleto.isBlank()) {
            nombreCompleto = "Viajero";
        }
        nombreCorto = nombreCompleto.split("\\s+")[0];
        String[] partes = nombreCompleto.split("\\s+");
        iniciales = partes.length > 1
                ? (partes[0].substring(0, 1) + partes[partes.length - 1].substring(0, 1)).toUpperCase()
                : partes[0].substring(0, 1).toUpperCase();

        tituloBarra.setText("¡Hola, " + nombreCorto + "!");
        nombreBarra.setText(nombreCompleto);
        avatarBarra.setText(iniciales);
        nombreLateral.setText(nombreCorto);
        avatarLateral.setText(iniciales);
    }

    private void borrarDatosReservaIncompleta() {
        boolean[][] confirmarAsiento;
        int[][] usuarioAsientos;
        listaVuelos = agencia.leerVuelosListaDeCompra();
        agencia.leerVuelos();
        if (agencia.getVuelos() == null || listaVuelos == null) {
            return;
        }

        for (Vuelo vuelo : agencia.getVuelos()) {
            for (Vuelo vueloSeleccionado : listaVuelos) {
                if (vuelo.getIdVuelo() != vueloSeleccionado.getIdVuelo()) {
                    continue;
                }
                confirmarAsiento = vuelo.getConfirmarAsientoReserva();
                usuarioAsientos = vuelo.getUsuariosAsientos();
                if (confirmarAsiento == null || usuarioAsientos == null || vuelo.getAsientos() == null) {
                    continue;
                }
                for (int fila = 0; fila < confirmarAsiento.length; fila++) {
                    for (int columna = 0; columna < confirmarAsiento[fila].length; columna++) {
                        if (confirmarAsiento[fila][columna]) {
                            confirmarAsiento[fila][columna] = false;
                            usuarioAsientos[fila][columna] = -1;
                            vuelo.getAsientos()[fila][columna].setEstado(0);
                        }
                    }
                }
                vuelo.setConfirmarAsientoReserva(confirmarAsiento);
                vuelo.setUsuariosAsientos(usuarioAsientos);
            }
        }
        agencia.añadirVuelos(agencia.getVuelos());
    }

    private static ImageIcon cargarIcono(String recurso, int tamaño) {
        URL url = OpcionesSeleccionarUno.class.getResource(recurso);
        if (url == null) {
            return null;
        }
        Image imagen = new ImageIcon(url).getImage().getScaledInstance(tamaño, tamaño, Image.SCALE_SMOOTH);
        return new ImageIcon(imagen);
    }

    private final class BotonNavegacion extends JButton {

        private final String textoCompleto;
        private boolean compacto;

        private BotonNavegacion(String texto, javax.swing.Icon icono) {
            super(texto, icono);
            textoCompleto = texto;
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setForeground(new Color(221, 231, 244));
            setBackground(new Color(17, 37, 64));
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(13);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 8));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setToolTipText(texto);
        }

        private void setCompacto(boolean valor) {
            compacto = valor;
            setText(compacto ? "" : textoCompleto);
            setHorizontalAlignment(compacto ? SwingConstants.CENTER : SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(10, compacto ? 6 : 12, 10, compacto ? 6 : 8));
            setPreferredSize(new Dimension(compacto ? 48 : 204, 46));
        }
    }

    private static final class TarjetaAccion extends JButton {

        private TarjetaAccion(String titulo, String descripcion, String recurso, Runnable accion) {
            super("<html><div style='width:230px'><b style='font-size:14px;color:#1d2840'>" + titulo
                    + "</b><br><span style='color:#67778d'>" + descripcion
                    + "</span><br><br><span style='color:#2563eb'><b>Abrir  →</b></span></div></html>",
                    new IconoViaje(recurso,30,false));
            setHorizontalAlignment(SwingConstants.LEFT);
            setVerticalAlignment(SwingConstants.CENTER);
            setIconTextGap(16);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setForeground(TINTA);
            setBackground(Color.WHITE);
            setOpaque(true);
            setFocusPainted(false);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(226, 232, 241), 1, true),
                    BorderFactory.createEmptyBorder(18, 18, 18, 18)));
            setPreferredSize(new Dimension(330, 126));
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setToolTipText(titulo + ": " + descripcion);
            addActionListener(event -> accion.run());
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent event) {
                    setBackground(new Color(249, 251, 255));
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent event) {
                    setBackground(Color.WHITE);
                    repaint();
                }
            });
        }
    }

    private static final class PanelDesplazable extends JPanel implements Scrollable {

        private PanelDesplazable() {
            super(new java.awt.GridBagLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(760, 640);
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(24, visibleRect.height - 24);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
