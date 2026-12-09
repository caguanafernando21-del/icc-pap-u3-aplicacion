import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Pista
 */
public class Pista {
    //configurar el proceso
    public  static final int LADO =28;
    
    private final int meta;    
    private final List<Corredor> corredores;

    private String ganador;
    private boolean iniciada;

    private int secuencia;



    
    public Pista(int meta) {
        this.meta = meta;
        corredores = new ArrayList<>();
    }
    public int meta(){
        return meta;
    }

    public synchronized void agregar(Corredor c){
        
        //Evitar que agregen mas corredores )?
        if(iniciada){
            throw new IllegalStateException("Carrera iniciada");
        }
        corredores.add(c);
    }
    
    public synchronized void iniciar(){
        if(iniciada){
            return;
        }
        iniciada = true;
        for (Corredor corredor : corredores) {
            new HiloCorredor(this, corredor).start();;
        }


    }
    public synchronized boolean avanzar(Corredor c){
        if(ganador != null){
            return false;
        }
        //lado = ancho del cuadrado
                                    //x    y(numero aletaorio mandado de paso)
            //(min) Agarrar el mas pequeño, de esta forma se asegura que caida en ell punto 72 (ejm)
        c.x = Math.min(meta - LADO, c.x +c.paso());

        if(c.x + LADO >= meta){
            ganador = c.nombre;
        }
        return ganador == null;
    }

    public synchronized long pausa(Corredor c){
        return c.pausa();
    }
    

    public record Estado(String nombre, int x, Color color) {
        
    }
    public record Vista(List<Estado> corredores, String ganador) {
        
    }
    public synchronized Vista vista(){
        
        //transformar una lista de corredores a una lista de estados
        //map coge cada elemento y le hace algo
        //stream = for
        
        return new Vista(corredores.stream().map(c -> new Estado(c.nombre, c.x, c.color)).toList(), ganador);
    }
    public synchronized void clonar(String nombre){
        
        if(!iniciada || ganador !=null){
            return;
        }
        for (Corredor corredor : corredores) {
            if(corredor.nombre.equals(nombre)){
                // Se clona la instancia de un corredor (informacion que esta dentro de un hilo)
                Corredor clone = corredor.copiar(nombre + " - " + (++secuencia));
                corredores.add(clone);

                //Nuevo hilo con la info del corredor de corredor clonado
                new HiloCorredor(this, clone).start();

                // si no retornamos saldra error en la linea 94 ya que modificamos el tamaño de la lista
                return;

            
            }
        }
    }
    
}

