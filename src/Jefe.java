/** Enemigo final: resiste mucho, dispara mas y no baja. */
public class Jefe extends Enemigo {
    public Jefe(int columna) {
        super(0, columna, 10);
    }

    @Override
    public void descender() { }

    @Override
    public int getProbabilidadDisparo() { return 40; }

    @Override
    public int getPuntos() { return 100; }

    @Override
    public char getSimbolo() { return 'X'; }
}
