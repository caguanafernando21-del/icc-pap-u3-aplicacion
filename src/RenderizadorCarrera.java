import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.ImageObserver;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ImageIcon;

public class RenderizadorCarrera {
    public static final int IZQ = 65;
    public static final int ALTO = 55;
    public static final int ANCHO_BUS = Pista.LADO + 14;

    private final Map<Color, Image> spritesPorColor = new HashMap<>();
    private final Image iconoTrofeo;
    private final Image iconoTurbo;

    public RenderizadorCarrera() {
        spritesPorColor.put(Color.BLUE, cargarImagen("azul.png"));
        spritesPorColor.put(Color.YELLOW, cargarImagen("amarillo.png"));
        spritesPorColor.put(Color.RED, cargarImagen("rojo.png"));
        spritesPorColor.put(Color.GREEN, cargarImagen("verde.png"));
        iconoTrofeo = cargarImagen("trofeo.png");
        iconoTurbo = cargarImagen("turbo.png");
    }

    private Image cargarImagen(String nombreArchivo) {
        String rutaRelativa = "imagenes/" + nombreArchivo;
        URL recurso = getClass().getClassLoader().getResource(rutaRelativa);
        if (recurso != null) {
            return new ImageIcon(recurso).getImage();
        }

        File archivoSrc = new File("src/imagenes/" + nombreArchivo);
        if (archivoSrc.exists()) {
            return new ImageIcon(archivoSrc.getAbsolutePath()).getImage();
        }

        File archivoRaiz = new File(rutaRelativa);
        if (archivoRaiz.exists()) {
            return new ImageIcon(archivoRaiz.getAbsolutePath()).getImage();
        }
        return null;
    }

    public void dibujar(Graphics g, Pista pista, Pista.Vista vista, int altoLienzo,
                        String corredorMouse, boolean turboGlobal, ImageObserver obs) {
        int metaX = IZQ + pista.meta();

        g.setColor(Color.black);
        g.drawString("META", metaX - 15, 18);
        g.setColor(Color.lightGray);
        g.drawLine(metaX, 25, metaX, altoLienzo);

        int y = 35;
        for (Pista.Estado c : vista.corredores()) {
            boolean acelerando = vista.ganador() == null
                && (turboGlobal || c.nombre().equals(corredorMouse));

            g.setColor(Color.DARK_GRAY);
            g.drawString(c.nombre(), 8, y + 19);

            g.setColor(Color.blue);
            g.drawLine(IZQ, y + 35, metaX, y + 35);

            int cx = IZQ + c.x();
            dibujarCorredorManejando(g, cx, y, ANCHO_BUS, Pista.LADO, c.color(), obs);

            if (acelerando) {
                if (iconoTurbo != null && iconoTurbo.getWidth(obs) > 0) {
                    g.drawImage(iconoTurbo, cx - 22, y + 4, 18, 18, obs);
                } else {
                    g.setColor(new Color(220, 110, 0));
                    g.drawRect(cx - 2, y - 2, ANCHO_BUS + 4, Pista.LADO + 4);
                }
            }

            if (c.nombre().equals(vista.ganador())) {
                if (iconoTrofeo != null && iconoTrofeo.getWidth(obs) > 0) {
                    g.drawImage(iconoTrofeo, metaX + 10, y + 2, 24, 24, obs);
                } else {
                    g.setColor(new Color(180, 130, 0));
                    g.drawString("★", metaX + 10, y + 18);
                }
            }

            y += ALTO;
        }
    }

    private void dibujarCorredorManejando(Graphics g, int x, int y, int ancho, int alto,
                                          Color colorBus, ImageObserver obs) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int radioRueda = 7;
        int cuerpoAlto = alto - radioRueda / 2;

        g2.setColor(colorBus);
        g2.fillRoundRect(x, y, ancho, cuerpoAlto, 8, 8);
        g2.setColor(Color.DARK_GRAY);
        g2.drawRoundRect(x, y, ancho, cuerpoAlto, 8, 8);

        int margenX = 5;
        int margenY = 3;
        int ventW = ancho - margenX * 2;
        int ventH = Math.max(12, cuerpoAlto - margenY * 2 - 4);

        g2.setColor(new Color(235, 245, 255));
        g2.fillRoundRect(x + margenX, y + margenY, ventW, ventH, 5, 5);

        Image sprite = spritesPorColor.get(colorBus);
        if (sprite != null && sprite.getWidth(obs) > 0) {
            g2.drawImage(sprite, x + margenX + 1, y + margenY + 1, ventW - 2, ventH - 2, obs);
        }

        g2.setColor(Color.DARK_GRAY);
        g2.drawRoundRect(x + margenX, y + margenY, ventW, ventH, 5, 5);

        g2.setColor(Color.BLACK);
        g2.drawLine(x + ancho - 8, y + cuerpoAlto - 6, x + ancho - 5, y + cuerpoAlto - 2);

        int ruedaY = y + cuerpoAlto - radioRueda / 2;
        g2.setColor(new Color(30, 30, 30));
        g2.fillOval(x + 6, ruedaY, radioRueda, radioRueda);
        g2.fillOval(x + ancho - radioRueda - 6, ruedaY, radioRueda, radioRueda);
    }
}