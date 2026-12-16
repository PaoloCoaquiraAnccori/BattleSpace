import java.util.Random;

public class Enemigo extends Entidad {
    protected int salud;

    public Enemigo(int fila, int columna, int salud) {
        super(fila, columna);
        this.salud = salud;
    }

    public void mover(int tamano, Random rand) {
        int movimiento = rand.nextInt(3) - 1;
        columna = Math.max(0, Math.min(tamano - 1, columna + movimiento));
    }

    public void descender() { fila++; }
    public void recibirDanio(int d) { salud -= d; }
    public boolean estaVivo() { return salud > 0; }
    public int getSalud() { return salud; }
    public int getProbabilidadDisparo() { return 12; }
    public int getPuntos() { return 10; }

    @Override
    public char getSimbolo() { return salud > 1 ? 'B' : 'E'; }
}
