import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Pista
 */
public class Pista {
    // configurar el proceso
    public static final int LADO = 28;

    private final int meta;
    private final List<Corredor> corredores;

    private String ganador;
    private boolean iniciada;

    private int secuencia;
    private boolean alternarColores;

    private final HashSet<HiloCorredor> procesos;

    public Pista(int meta) {
        this.meta = meta;
        corredores = new ArrayList<>();
        procesos = new HashSet<>();
    }

    public int meta() {
        return meta;
    }

    public synchronized void agregar(Corredor c) {
        if (iniciada) {
            throw new IllegalStateException("Carrera iniciada");
        }
        corredores.add(c);
    }

    public synchronized void iniciar() {
        if (iniciada) {
            return;
        }
        iniciada = true;
        for (Corredor corredor : corredores) {
            HiloCorredor hilo = new HiloCorredor(this, corredor);
            hilo.start();
            procesos.add(hilo);
        }
    }

    public synchronized boolean avanzar(Corredor c) {
        if (ganador != null) {
            return false;
        }
        c.x = Math.min(meta - LADO, c.x + c.paso());

        if (c.x + LADO >= meta) {
            ganador = c.nombre;
        }
        return ganador == null;
    }

    public synchronized long pausa(Corredor c) {
        return c.pausa();
    }

    public record Estado(String nombre, int x, Color color) {
    }

    public record Vista(List<Estado> corredores, String ganador) {
    }

    public synchronized Vista vista() {
        return new Vista(
            corredores.stream().map(c -> new Estado(c.nombre, c.x, c.color)).toList(),
            ganador
        );
    }

    public synchronized void clonar(String nombre) {
        if (!iniciada || ganador != null) {
            return;
        }
        for (Corredor corredor : corredores) {
            if (corredor.nombre.equals(nombre)) {
                Corredor clone = corredor.copiar(nombre + " - " + (++secuencia));
                corredores.add(clone);

                HiloCorredor hilo = new HiloCorredor(this, clone);
                hilo.start();
                procesos.add(hilo);
                return;
            }
        }
    }

    public synchronized void reiniciar() {
        ganador = null;
        iniciada = false;
        secuencia = 0;

        for (HiloCorredor proceso : procesos) {
            proceso.interrupt();
        }
        procesos.clear();
        corredores.clear();

        alternarColores = !alternarColores;

        if (alternarColores) {
            corredores.add(new Corredor("A", 0, Color.BLUE));
            corredores.add(new Corredor("B", 0, Color.YELLOW));
        } else {
            corredores.add(new Corredor("A", 0, Color.RED));
            corredores.add(new Corredor("B", 0, Color.GREEN));
        }

        iniciar();
    }

    public synchronized void acelerar(String nombre) {
        for (Corredor corredor : corredores) {
            corredor.acelear(ganador == null && corredor.nombre.equals(nombre));
        }
    }
    public synchronized void acelerarTodos(boolean activar) {
        for (Corredor corredor : corredores) {
            corredor.acelear(ganador == null && activar);
        }
    }
}