package UI;

import java.awt.*;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/** Pictogramas de 24 unidades, escalados al dibujar para conservar la nitidez. */
record IconoViaje(String nombre, int lado, boolean oscuro) implements Icon {
    public int getIconWidth() { return lado; }
    public int getIconHeight() { return lado; }

    public void paintIcon(Component c, Graphics original, int x, int y) {
        Graphics2D g = (Graphics2D)original.create();
        try {
            g.translate(x,y);
            g.scale(lado/24.0,lado/24.0);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(oscuro ? new Color(206,244,240) : new Color(0,103,113));
            g.setStroke(new BasicStroke(1.8f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            switch (nombre) {
                case "regresar" -> { linea(g,10,5,3,12,10,19); linea(g,4,12,21,12); }
                case "salir" -> {
                    linea(g,11,3,4,3,4,21,11,21);
                    linea(g,10,12,22,12); linea(g,17,7,22,12,17,17);
                }
                case "inicio" -> {
                    linea(g,2,11,12,3,22,11);
                    linea(g,5,10,5,21,10,21,10,15,14,15,14,21,19,21,19,10);
                }
                case "buscar" -> { g.drawOval(3,3,13,13); linea(g,15,15,21,21); }
                case "fecha" -> {
                    g.drawRoundRect(3,5,18,16,4,4); linea(g,4,10,20,10);
                    linea(g,8,3,8,7); linea(g,16,3,16,7); linea(g,8,15,11,18,16,13);
                }
                case "boleto" -> {
                    linea(g,3,6,21,6,21,9,18,12,21,15,21,18,3,18,3,15,6,12,3,9,3,6);
                    linea(g,15,9,15,10); linea(g,15,14,15,15);
                }
                case "tarjeta" -> { g.drawRoundRect(2,5,20,14,4,4); linea(g,3,10,21,10); linea(g,6,15,10,15); }
                case "perfil" -> { g.drawOval(8,3,8,8); g.drawArc(4,13,16,15,0,180); }
                case "libre","ocupado" -> {
                    boolean ocupado = nombre.equals("ocupado");
                    g.setColor(ocupado ? new Color(151,56,48) : new Color(0,108,100));
                    g.drawRoundRect(4,2,16,17,6,6); linea(g,4,16,4,21,20,21,20,16);
                    if (ocupado) { linea(g,9,7,15,13); linea(g,15,7,9,13); }
                    else linea(g,8,10,11,13,16,7);
                }
                default -> throw new IllegalArgumentException(nombre);
            }
        } finally { g.dispose(); }
    }

    private static void linea(Graphics2D g,int... puntos) {
        Path2D p = new Path2D.Double();
        p.moveTo(puntos[0],puntos[1]);
        for(int i=2;i<puntos.length;i+=2) p.lineTo(puntos[i],puntos[i+1]);
        g.draw(p);
    }
}
