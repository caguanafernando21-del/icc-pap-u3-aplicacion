public class VelocidadRapida implements Velocidad {

    private final Velocidad BASE;

    

    public VelocidadRapida(Velocidad bASE) {
        BASE = bASE;
    }

    @Override
    public long pausa() {
        return Math.max(1, BASE.pausa()/3);
    }
    
}
