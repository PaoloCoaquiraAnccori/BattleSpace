import java.util.Arrays;
import java.util.List;

public class Tablero {
    private final char[][] celdas;

    public Tablero(int tamano) {
        celdas = new char[tamano][tamano];
        limpiar();
    }

    public void limpiar() {
        for (char[] fila : celdas) Arrays.fill(fila, '.');
    }

    public void colocar(Entidad e) {
        if (e.getFila() >= 0 && e.getFila() < celdas.length
                && e.getColumna() >= 0 && e.getColumna() < celdas.length)
            celdas[e.getFila()][e.getColumna()] = e.getSimbolo();
    }

    public void colocarTodos(List<? extends Entidad> lista) {
        lista.forEach(this::colocar);
    }

    public void mostrar() {
        for (char[] fila : celdas) {
            for (char c : fila) System.out.print(c + " ");
            System.out.println();
        }
    }
}
