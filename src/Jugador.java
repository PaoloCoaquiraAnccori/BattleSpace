public class Jugador extends Entidad {
    private static final int SALUD_MAXIMA = 5;

    private final String nombre;
    private int salud = SALUD_MAXIMA;
    private int puntaje = 0;
    private int turnosAtaqueTriple = 0;
    private boolean escudo = false;

    public Jugador(String nombre, int fila, int columna) {
        super(fila, columna);
        this.nombre = nombre;
    }

    public void mover(char direccion, int filaMinima, int tamano) {
        switch (direccion) {
            case 'w' -> fila = Math.max(filaMinima, fila - 1);
            case 's' -> fila = Math.min(tamano - 1, fila + 1);
            case 'a' -> columna = Math.max(0, columna - 1);
            case 'd' -> columna = Math.min(tamano - 1, columna + 1);
        }
    }

    /** El escudo absorbe un golpe completo. */
    public void recibirDanio(int d) {
        if (escudo) escudo = false;
        else salud = Math.max(0, salud - d);
    }

    public void aplicar(TipoMejora tipo) {
        switch (tipo) {
            case SALUD -> salud = Math.min(SALUD_MAXIMA, salud + 1);
            case ATAQUE -> turnosAtaqueTriple = 6;
            case ESCUDO -> escudo = true;
        }
    }

    public void pasarTurno() {
        if (turnosAtaqueTriple > 0) turnosAtaqueTriple--;
    }

    public void aumentarPuntaje(int p) { puntaje += p; }
    public boolean tieneAtaqueTriple() { return turnosAtaqueTriple > 0; }
    public boolean estaVivo() { return salud > 0; }
    public int getPuntaje() { return puntaje; }
    public String getNombre() { return nombre; }

    public String getEstado() {
        return "Salud: " + salud + "/" + SALUD_MAXIMA + " | Puntaje: " + puntaje
                + (escudo ? " | Escudo" : "")
                + (tieneAtaqueTriple() ? " | Triple: " + turnosAtaqueTriple : "");
    }

    @Override
    public char getSimbolo() { return 'J'; }
}
