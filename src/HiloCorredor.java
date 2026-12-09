/*
HiloCorredor clase hilo */

public class HiloCorredor extends Thread{
    private final Pista pista;
    private final Corredor corredor;

    //Inyectar dependencias
    public HiloCorredor(Pista pista ,Corredor correrdor){
        super(correrdor.nombre);
        this.corredor = correrdor;
        this.pista = pista;
    }
    
    //al ser un hilo
    //sobrecrbir el metodo run
    @Override
    public void run() {
        try {
            while(pista.avanzar(corredor)){
                sleep(pista.pausa(corredor));
            }
        } catch (Exception e) {
            // TODO: handle exception
        }
    }
}
