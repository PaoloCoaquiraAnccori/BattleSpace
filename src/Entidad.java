/** Todo lo que ocupa una casilla del tablero. */
public abstract class Entidad {
    protected int fila, columna;

    protected Entidad(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public abstract char getSimbolo();

    public boolean chocaCon(Entidad otra) {
        return fila == otra.fila && columna == otra.columna;
    }

    public int getFila() { return fila; }
    public int getColumna() { return columna; }
}
