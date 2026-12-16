public class Mejora extends Entidad {
    private final TipoMejora tipo;

    public Mejora(int fila, int columna, TipoMejora tipo) {
        super(fila, columna);
        this.tipo = tipo;
    }

    public void caer() { fila++; }
    public TipoMejora getTipo() { return tipo; }

    @Override
    public char getSimbolo() { return tipo.getSimbolo(); }
}
