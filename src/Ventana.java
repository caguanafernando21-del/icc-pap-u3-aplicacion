import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;

public class Ventana extends JFrame {
    private final Pista pista;
    private final JPanel lienzo;
    private final RenderizadorCarrera renderizador;

    private Point mouse;
    private String corredorMouse;
    private boolean turboGlobal;
    private final JLabel estado;

    public Ventana(Pista pista) {
        super("Carrera de Hilos");

        this.pista = pista;
        this.renderizador = new RenderizadorCarrera();
        estado = new JLabel();

        lienzo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                renderizador.dibujar(
                    g, pista, pista.vista(), getHeight(),
                    corredorMouse, turboGlobal, this
                );
            }
        };

        lienzo.setBackground(Color.white);
        lienzo.setPreferredSize(
            new Dimension(RenderizadorCarrera.IZQ + pista.meta() + 75, 300));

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
                corredorMouse = null;
                if (!turboGlobal) {
                    pista.acelerar(null);
                }
            }
        });

        add(new JScrollPane(lienzo), BorderLayout.CENTER);
        JPanel controles = new JPanel();

        for (String name : new String[]{"A", "B"}) {
            JButton btnClonar = new JButton("Clonar " + name);
            btnClonar.addActionListener(e -> pista.clonar(name));
            controles.add(btnClonar);
        }

        JButton btnMasRapido = new JButton("Más rápido");
        btnMasRapido.addActionListener(e -> {
            turboGlobal = !turboGlobal;
            btnMasRapido.setText(turboGlobal ? "Velocidad normal" : "Más rápido");
            aplicarVelocidad();
        });
        controles.add(btnMasRapido);

        controles.add(estado);
        add(controles, BorderLayout.SOUTH);

        Timer refresco = new Timer(30, null);

        refresco.addActionListener(e -> {
            Pista.Vista vista = pista.vista();
            int altura = Math.max(300, 35 + vista.corredores().size() * RenderizadorCarrera.ALTO);
            actualizarMouse(vista);

            if (lienzo.getPreferredSize().height != altura) {
                lienzo.setPreferredSize(
                    new Dimension(RenderizadorCarrera.IZQ + pista.meta() + 75, altura));
                lienzo.revalidate();
            }

            lienzo.repaint();
            if (vista.ganador() != null) {
                turboGlobal = false;
                corredorMouse = null;
                btnMasRapido.setText("Más rápido");
                estado.setText("Ganador " + vista.ganador());
                refresco.stop();
            }
        });
        refresco.start();

        JButton btnReiniciar = new JButton("Reiniciar");
        btnReiniciar.addActionListener(e -> {
            pista.reiniciar();
            turboGlobal = false;
            corredorMouse = null;
            btnMasRapido.setText("Más rápido");
            estado.setText("En carrera..");
            refresco.restart();
            lienzo.repaint();
        });
        controles.add(btnReiniciar);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void actualizarMouse(Pista.Vista vista) {
        String seleccionado = null;
        int y = 35;
        for (Pista.Estado c : vista.corredores()) {
            Rectangle cuadrado = new Rectangle(
                RenderizadorCarrera.IZQ + c.x(),
                y,
                RenderizadorCarrera.ANCHO_BUS,
                Pista.LADO
            );
            if (mouse != null && cuadrado.contains(mouse)) {
                seleccionado = c.nombre();
            }
            y += RenderizadorCarrera.ALTO;
        }
        corredorMouse = seleccionado;
        aplicarVelocidad();
    }

    private void aplicarVelocidad() {
        if (turboGlobal) {
            pista.acelerarTodos(true);
        } else {
            pista.acelerar(corredorMouse);
        }
    }
}