package UI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.JViewport;

/** Ventana de entrada con diseño adaptable y formularios integrados. */
public class VistaPrincipal extends JFrame {

    private final JPanel contenido = new JPanel(new BorderLayout(22, 0));
    private final JPanel areaPrincipal = new JPanel(new BorderLayout(0, 12));
    private final PanelMarca panelMarca = new PanelMarca();
    private final JPanel areaFormulario = new AreaFormulario();
    private final JScrollPane desplazamiento = new JScrollPane(areaFormulario);
    private final JLabel marcaCompacta = new JLabel("✈   MARACAIBO VIAJES");

    public VistaPrincipal() {
        super("Maracaibo Viajes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Dimension pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getSize();
        int anchoInicial = Math.max(560, Math.min(1040, pantalla.width - 24));
        int altoInicial = Math.max(500, Math.min(710, pantalla.height - 24));
        setMinimumSize(new Dimension(Math.min(600, anchoInicial), Math.min(520, altoInicial)));
        setResizable(true);

        contenido.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contenido.setBackground(EstiloAplicacion.FONDO);
        contenido.add(panelMarca, BorderLayout.WEST);

        areaFormulario.setBackground(EstiloAplicacion.FONDO);
        areaPrincipal.setOpaque(false);
        marcaCompacta.setFont(new Font("Segoe UI", Font.BOLD, 14));
        marcaCompacta.setForeground(EstiloAplicacion.TINTA);
        marcaCompacta.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
        areaPrincipal.add(marcaCompacta, BorderLayout.NORTH);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.getViewport().setBackground(EstiloAplicacion.FONDO);
        desplazamiento.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        areaPrincipal.add(desplazamiento, BorderLayout.CENTER);
        contenido.add(areaPrincipal, BorderLayout.CENTER);
        setContentPane(contenido);

        ImageIcon icono = new ImageIcon(getClass().getResource("/Maracaibo.png"));
        setIconImage(icono.getImage());
        mostrarLogin();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                ajustarComposicion();
            }
        });
        setSize(anchoInicial, altoInicial);
        ajustarComposicion();
        setLocationRelativeTo(null);
    }

    private void mostrarLogin() {
        mostrarFormulario(new Login(this::mostrarRegistro));
    }

    private void mostrarRegistro() {
        mostrarFormulario(new Signin(this::mostrarLogin));
    }

    private void mostrarFormulario(JPanel formulario) {
        JPanel tarjeta = new TarjetaFormulario();
        tarjeta.setBorder(BorderFactory.createEmptyBorder(30, 36, 30, 36));
        tarjeta.setMaximumSize(new Dimension(560, Integer.MAX_VALUE));
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridx = 0;
        restricciones.gridy = 0;
        restricciones.weightx = 1;
        restricciones.weighty = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        tarjeta.add(formulario, restricciones);

        areaFormulario.removeAll();
        areaFormulario.add(tarjeta);
        areaFormulario.revalidate();
        areaFormulario.repaint();
    }

    private void ajustarComposicion() {
        boolean dosColumnas = getWidth() >= 860;
        panelMarca.setVisible(dosColumnas);
        marcaCompacta.setVisible(!dosColumnas);
        ((BorderLayout) contenido.getLayout()).setHgap(dosColumnas ? 22 : 0);
        contenido.setBorder(BorderFactory.createEmptyBorder(
                dosColumnas ? 20 : 12,
                dosColumnas ? 20 : 12,
                dosColumnas ? 20 : 12,
                dosColumnas ? 20 : 12));
        contenido.revalidate();
    }

    private static final class AreaFormulario extends JPanel implements Scrollable {

        private AreaFormulario() {
            super(new GridBagLayout());
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(520, 600);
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

    private static final class TarjetaFormulario extends JPanel {

        private TarjetaFormulario() {
            super(new GridBagLayout());
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(20, 37, 63, 16));
            g.fillRoundRect(4, 7, getWidth() - 8, getHeight() - 10, 24, 24);
            g.setColor(Color.WHITE);
            g.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 7, 24, 24);
            g.dispose();
        }
    }

    private static final class PanelMarca extends JPanel {

        private PanelMarca() {
            setOpaque(false);
            setPreferredSize(new Dimension(350, 620));
            setMinimumSize(new Dimension(300, 500));
            setLayout(new GridBagLayout());
            setBorder(BorderFactory.createEmptyBorder(26, 24, 24, 24));

            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.anchor = GridBagConstraints.CENTER;

            JLabel marca = etiqueta("MARACAIBO  /  VIAJES", 12, Font.BOLD, new Color(207, 229, 255));
            marca.setHorizontalAlignment(SwingConstants.CENTER);
            c.gridy = 0;
            c.insets = new java.awt.Insets(8, 0, 34, 0);
            add(marca, c);

            JLabel titulo = etiqueta("Tu próximo viaje<br>empieza aquí", 29, Font.BOLD, Color.WHITE);
            titulo.setHorizontalAlignment(SwingConstants.CENTER);
            c.gridy = 1;
            c.insets = new java.awt.Insets(0, 0, 12, 0);
            add(titulo, c);

            JLabel bajada = etiqueta("Descubre nuevos destinos<br>y encuentra un vuelo<br>a tu medida.", 15, Font.PLAIN, new Color(226, 238, 255));
            bajada.setHorizontalAlignment(SwingConstants.CENTER);
            c.gridy = 2;
            c.insets = new java.awt.Insets(0, 0, 12, 0);
            add(bajada, c);

            java.net.URL recurso = getClass().getResource("/Avion2.png");
            if (recurso != null) {
                Image imagen = new ImageIcon(recurso).getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                JLabel ilustracion = new JLabel(new ImageIcon(imagen));
                ilustracion.setHorizontalAlignment(SwingConstants.CENTER);
                c.gridy = 3;
                c.weighty = 1;
                c.fill = GridBagConstraints.NONE;
                c.insets = new java.awt.Insets(6, 0, 12, 0);
                add(ilustracion, c);
            }

            JLabel promesa = etiqueta("Vuelos · reservas · nuevos destinos", 13, Font.BOLD, Color.WHITE);
            promesa.setHorizontalAlignment(SwingConstants.CENTER);
            c.gridy = 4;
            c.weighty = 0;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new java.awt.Insets(10, 0, 8, 0);
            add(promesa, c);
        }

        private static JLabel etiqueta(String texto, int tamano, int estilo, Color color) {
            JLabel label = new JLabel("<html>" + texto.replace("\n", "<br>") + "</html>");
            label.setFont(new Font("Segoe UI", estilo, tamano));
            label.setForeground(color);
            return label;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(18, 49, 87), getWidth(), getHeight(), new Color(0, 107, 119)));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            g.dispose();
        }
    }
}
