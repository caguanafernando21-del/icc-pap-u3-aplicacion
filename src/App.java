import java.awt.Color;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeLater(() ->{
            Pista pista = new Pista(1000);
            pista.agregar(new Corredor("A", 0, Color.red));
            pista.agregar(new Corredor("B", 0, Color.green));
            new Ventana(pista).setVisible(true);
            pista.iniciar();
        
        });

    }
}
