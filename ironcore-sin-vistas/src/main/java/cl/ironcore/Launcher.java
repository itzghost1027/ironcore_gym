package cl.ironcore;

/**
 * Punto de entrada. Existe porque una clase que hereda de Application no se puede ejecutar
 * directamente desde el IDE cuando JavaFX viene como dependencia de Maven (error
 * "JavaFX runtime components are missing"). Esta clase solo delega en App.
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
