import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;

public class Corredor   {
    final String nombre;
    final Color color;
    int x;

    private final Velocidad normal = new VelocidadNormal();

    private Velocidad velocidad = normal;
    public Corredor(String nombre, int x, Color color) {
        this.nombre = nombre;
        this.color = color;
        this.x = x;
    }

    public int paso(){
        //da un calculo hecho en cada hilo (current)
        return ThreadLocalRandom.current().nextInt(3,12); //numero aleatorio entre 3 y 12
        //return velocidad.paso();
    
    }
    public long pausa(){
        //return ThreadLocalRandom.current().nextInt(60,160);
        return velocidad.pausa();
    
    }

    /*
    En lugar de implementar la interfaz Clonable
    
    Patron protoytpe para clonar */


    public Corredor copiar(String name){
        return new Corredor(name, this.x, this.color);
    }
    
    public void acelear(boolean activo){
        velocidad = activo ? new VelocidadRapida(normal) : normal;
    }
}
