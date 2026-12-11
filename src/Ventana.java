import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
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
    private final JLabel estado;
    private static final int IZQ = 65;
    private static final int ALTO = 55;

    private final Map<Color, Image> spritesPorColor = new HashMap<>();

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
            new Dimension(IZQ + pista.meta() + 65, 300));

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
                    new Dimension(IZQ + pista.meta() + 65, altura));
                lienzo.revalidate();
            }

            lienzo.repaint();
            if (vista.ganador() != null) {
                estado.setText("Ganador " + vista.ganador());
                refresco.stop();
            }
        });
        refresco.start();

        JButton btnReiniciar = new JButton("Reiniciar");
        btnReiniciar.addActionListener(e -> {
            pista.reiniciar();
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

    protected void dibujar(Graphics g, Pista.Vista vista) {
        int metaX = IZQ + pista.meta();

        g.setColor(Color.black);
        g.drawString("META", metaX - 15, 18);
        g.setColor(Color.lightGray);
        g.drawLine(metaX, 25, metaX, lienzo.getHeight());

        int y = 35;
        for (Pista.Estado c : vista.corredores()) {
            g.setColor(Color.DARK_GRAY);
            g.drawString(c.nombre(), 8, y + 19);

            g.setColor(Color.blue);
            g.drawLine(IZQ, y + 35, metaX, y + 35);

            Image sprite = spritesPorColor.get(c.color());
            if (sprite != null && sprite.getWidth(null) > 0) {
                g.drawImage(sprite, IZQ + c.x(), y, Pista.LADO, Pista.LADO, this);
            } else {
                g.setColor(c.color());
                g.fillRect(IZQ + c.x(), y, Pista.LADO, Pista.LADO);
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
                Pista.LADO,
                Pista.LADO
            );
            if (mouse != null && cuadrado.contains(mouse)) {
                seleccionado = c.nombre();
            }
            y += ALTO;
        }
        pista.acelerar(seleccionado);
    }
}