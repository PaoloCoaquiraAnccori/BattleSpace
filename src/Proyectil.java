public class Proyectil extends Entidad {
    private final int direccion; // -1 sube (jugador), +1 baja (enemigo)

    public Proyectil(int fila, int columna, int direccion) {
        super(fila, columna);
        this.direccion = direccion;
    }

    public void avanzar() { fila += direccion; }
    public boolean esDelJugador() { return direccion < 0; }

    @Override
    public char getSimbolo() { return esDelJugador() ? '|' : '*'; }
}
