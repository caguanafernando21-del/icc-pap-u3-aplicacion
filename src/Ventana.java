import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;

public class Ventana extends JFrame {
    private final Pista pista;
    private final JPanel lienzo;

    private Point mouse;
    private String corredorAcelerado;
    private final JLabel estado;
    private static final int IZQ = 65;
    private static final int ALTO = 55;
    private static final int ANCHO_BUS = Pista.LADO + 14;

    private final Map<Color, Image> spritesPorColor = new HashMap<>();
    private Image iconoTrofeo;
    private Image iconoTurbo;

    public Ventana(Pista pista) {
        super("Carrera de Hilos");

        this.pista = pista;
        estado = new JLabel();
        cargarSprites();

        lienzo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujar(g, pista.vista());
            }
        };

        lienzo.setBackground(Color.white);
        lienzo.setPreferredSize(
            new Dimension(IZQ + pista.meta() + 75, 300));

        lienzo.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouse = e.getPoint();
            }
        });
        lienzo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                mouse = null;
                corredorAcelerado = null;
                pista.acelerar(null);
            }
        });

        add(new JScrollPane(lienzo), BorderLayout.CENTER);
        JPanel controles = new JPanel();

        for (String name : new String[]{"A", "B"}) {
            JButton btnClonar = new JButton("Clonar " + name);
            btnClonar.addActionListener(e -> pista.clonar(name));
            controles.add(btnClonar);
        }

        controles.add(estado);
        add(controles, BorderLayout.SOUTH);

        Timer refresco = new Timer(30, null);

        refresco.addActionListener(e -> {
            Pista.Vista vista = pista.vista();
            int altura = Math.max(300, 35 + vista.corredores().size() * ALTO);
            actualizarMouse(vista);

            if (lienzo.getPreferredSize().height != altura) {
                lienzo.setPreferredSize(
                    new Dimension(IZQ + pista.meta() + 75, altura));
                lienzo.revalidate();
            }

            lienzo.repaint();
            if (vista.ganador() != null) {
                corredorAcelerado = null;
                estado.setText("Ganador " + vista.ganador());
                refresco.stop();
            }
        });
        refresco.start();

        JButton btnReiniciar = new JButton("Reiniciar");
        btnReiniciar.addActionListener(e -> {
            pista.reiniciar();
            corredorAcelerado = null;
            estado.setText("En carrera..");
            refresco.restart();
            lienzo.repaint();
        });
        controles.add(btnReiniciar);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void cargarSprites() {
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

    private void dibujarCorredorManejando(Graphics g, int x, int y, int ancho, int alto, Color colorBus) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int radioRueda = 7;
        int cuerpoAlto = alto - radioRueda / 2;

        // Carrocería del bus/vehículo
        g2.setColor(colorBus);
        g2.fillRoundRect(x, y, ancho, cuerpoAlto, 8, 8);
        g2.setColor(Color.DARK_GRAY);
        g2.drawRoundRect(x, y, ancho, cuerpoAlto, 8, 8);

        // Ventana donde va la imagen como si estuviera manejando
        int margenX = 5;
        int margenY = 3;
        int ventW = ancho - margenX * 2;
        int ventH = Math.max(12, cuerpoAlto - margenY * 2 - 4);

        g2.setColor(new Color(235, 245, 255));
        g2.fillRoundRect(x + margenX, y + margenY, ventW, ventH, 5, 5);

        Image sprite = spritesPorColor.get(colorBus);
        if (sprite != null && sprite.getWidth(null) > 0) {
            g2.drawImage(sprite, x + margenX + 1, y + margenY + 1, ventW - 2, ventH - 2, this);
        }

        g2.setColor(Color.DARK_GRAY);
        g2.drawRoundRect(x + margenX, y + margenY, ventW, ventH, 5, 5);

        // Pequeño volante frontal a la derecha
        g2.setColor(Color.BLACK);
        g2.drawLine(x + ancho - 8, y + cuerpoAlto - 6, x + ancho - 5, y + cuerpoAlto - 2);

        // Ruedas en la parte inferior
        int ruedaY = y + cuerpoAlto - radioRueda / 2;
        g2.setColor(new Color(30, 30, 30));
        g2.fillOval(x + 6, ruedaY, radioRueda, radioRueda);
        g2.fillOval(x + ancho - radioRueda - 6, ruedaY, radioRueda, radioRueda);
    }

    protected void dibujar(Graphics g, Pista.Vista vista) {
        int metaX = IZQ + pista.meta();

        g.setColor(Color.black);
        g.drawString("META", metaX - 15, 18);
        g.setColor(Color.lightGray);
        g.drawLine(metaX, 25, metaX, lienzo.getHeight());

        int y = 35;
        for (Pista.Estado c : vista.corredores()) {
            boolean acelerando = c.nombre().equals(corredorAcelerado) && vista.ganador() == null;

            g.setColor(Color.DARK_GRAY);
            g.drawString(c.nombre(), 8, y + 19);

            g.setColor(Color.blue);
            g.drawLine(IZQ, y + 35, metaX, y + 35);

            int cx = IZQ + c.x();
            dibujarCorredorManejando(g, cx, y, ANCHO_BUS, Pista.LADO, c.color());

            if (acelerando) {
                if (iconoTurbo != null && iconoTurbo.getWidth(null) > 0) {
                    g.drawImage(iconoTurbo, cx - 22, y + 4, 18, 18, this);
                } else {
                    g.setColor(new Color(220, 110, 0));
                    g.drawRect(cx - 2, y - 2, ANCHO_BUS + 4, Pista.LADO + 4);
                }
            }

            if (c.nombre().equals(vista.ganador())) {
                if (iconoTrofeo != null && iconoTrofeo.getWidth(null) > 0) {
                    g.drawImage(iconoTrofeo, metaX + 10, y + 2, 24, 24, this);
                } else {
                    g.setColor(new Color(180, 130, 0));
                    g.drawString("★", metaX + 10, y + 18);
                }
            }

            y += ALTO;
        }
    }

    private void actualizarMouse(Pista.Vista vista) {
        String seleccionado = null;
        int y = 35;
        for (Pista.Estado c : vista.corredores()) {
            Rectangle cuadrado = new Rectangle(
                IZQ + c.x(),
                y,
                ANCHO_BUS,
                Pista.LADO
            );
            if (mouse != null && cuadrado.contains(mouse)) {
                seleccionado = c.nombre();
            }
            y += ALTO;
        }
        corredorAcelerado = seleccionado;
        pista.acelerar(seleccionado);
    }
}