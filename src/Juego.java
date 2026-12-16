import java.util.*;

public class Juego {
    private static final int TAMANO = 10;
    private static final int LIMITE_JUGADOR = TAMANO - 3; // zona del jugador
    private static final int OLEADA_FINAL = 5;
    private static final int TURNOS_PARA_DESCENDER = 8;

    private final Scanner scanner = new Scanner(System.in);
    private final Random random = new Random();
    private final Tablero tablero = new Tablero(TAMANO);
    private final List<Enemigo> enemigos = new ArrayList<>();
    private final List<Proyectil> proyectiles = new ArrayList<>();
    private final List<Mejora> mejoras = new ArrayList<>();
    private Jugador jugador;
    private int oleada = 0;
    private int turno = 0;

    public void iniciar() {
        System.out.print("Ingresa tu nombre: ");
        String nombre = leerLinea();
        if (nombre == null) return;
        jugador = new Jugador(nombre.isEmpty() ? "Jugador" : nombre, TAMANO - 1, TAMANO / 2);
        mostrarAyuda();
        nuevaOleada();

        while (jugador.estaVivo()) {
            mostrarPantalla();
            System.out.print("Accion (w/a/s/d, f, x): ");
            String entrada = leerLinea();
            if (entrada == null || entrada.equals("x")) break;
            if (entrada.length() != 1 || !"wasdf".contains(entrada)) {
                mostrarAyuda(); // una tecla equivocada no gasta turno
                continue;
            }

            jugarTurno(entrada.charAt(0));

            if (jugador.estaVivo() && enemigos.isEmpty()) {
                if (oleada == OLEADA_FINAL) {
                    System.out.println("VICTORIA! Derrotaste al jefe, " + jugador.getNombre() + ".");
                    break;
                }
                System.out.println("Oleada " + oleada + " superada!");
                nuevaOleada();
            }
        }
        System.out.println("Juego terminado. Puntaje final: " + jugador.getPuntaje());
    }

    /** Devuelve null si se cierra la entrada. */
    private String leerLinea() {
        return scanner.hasNextLine() ? scanner.nextLine().trim().toLowerCase() : null;
    }

    private void nuevaOleada() {
        oleada++;
        turno = 0;
        proyectiles.clear();
        boolean hayJefe = oleada == OLEADA_FINAL;
        if (hayJefe) enemigos.add(new Jefe(TAMANO / 2));

        int cantidad = hayJefe ? 2 : oleada + 2;
        while (cantidad > 0) {
            int salud = oleada >= 3 && random.nextInt(100) < 35 ? 2 : 1;
            Enemigo nuevo = new Enemigo(random.nextInt(3), random.nextInt(TAMANO), salud);
            if (enemigos.stream().noneMatch(nuevo::chocaCon)) {
                enemigos.add(nuevo);
                cantidad--;
            }
        }
    }

    private void jugarTurno(char accion) {
        turno++;
        if (accion == 'f') disparar();
        else jugador.mover(accion, LIMITE_JUGADOR, TAMANO);
        verificarColisiones();

        proyectiles.forEach(Proyectil::avanzar);
        proyectiles.removeIf(p -> p.getFila() < 0 || p.getFila() >= TAMANO);
        verificarColisiones();

        mejoras.forEach(Mejora::caer);
        mejoras.removeIf(m -> m.getFila() >= TAMANO);
        verificarColisiones();

        moverEnemigos();
        verificarColisiones();
        jugador.pasarTurno();
    }

    private void disparar() {
        int alcance = jugador.tieneAtaqueTriple() ? 1 : 0;
        for (int dc = -alcance; dc <= alcance; dc++) {
            int col = jugador.getColumna() + dc;
            if (col >= 0 && col < TAMANO)
                proyectiles.add(new Proyectil(jugador.getFila() - 1, col, -1));
        }
    }

    private void moverEnemigos() {
        boolean bajan = turno % TURNOS_PARA_DESCENDER == 0;
        for (Enemigo e : enemigos) {
            e.mover(TAMANO, random);
            if (bajan) e.descender();
            if (random.nextInt(100) < e.getProbabilidadDisparo())
                proyectiles.add(new Proyectil(e.getFila() + 1, e.getColumna(), 1));
        }
        // Un enemigo que llega a tu zona te quita salud y desaparece
        enemigos.removeIf(e -> {
            if (e.getFila() < LIMITE_JUGADOR) return false;
            jugador.recibirDanio(1);
            System.out.println("Un enemigo invadio tu zona!");
            return true;
        });
    }

    private void verificarColisiones() {
        Iterator<Proyectil> it = proyectiles.iterator();
        while (it.hasNext()) {
            Proyectil p = it.next();
            if (p.esDelJugador()) {
                for (Enemigo e : enemigos) {
                    if (e.estaVivo() && p.chocaCon(e)) {
                        impactar(e);
                        it.remove();
                        break;
                    }
                }
            } else if (p.chocaCon(jugador)) {
                jugador.recibirDanio(1);
                it.remove();
            }
        }
        enemigos.removeIf(e -> !e.estaVivo());

        mejoras.removeIf(m -> {
            if (!m.chocaCon(jugador)) return false;
            jugador.aplicar(m.getTipo());
            return true;
        });
    }

    private void impactar(Enemigo e) {
        e.recibirDanio(1);
        if (e.estaVivo()) return;
        jugador.aumentarPuntaje(e.getPuntos());
        if (random.nextInt(100) < 40) {
            TipoMejora[] tipos = TipoMejora.values();
            mejoras.add(new Mejora(e.getFila(), e.getColumna(), tipos[random.nextInt(tipos.length)]));
        }
    }

    private void mostrarPantalla() {
        tablero.limpiar();
        tablero.colocarTodos(proyectiles);
        tablero.colocarTodos(mejoras);
        tablero.colocarTodos(enemigos);
        tablero.colocar(jugador); // al final para que nunca quede oculto

        System.out.println("\n--- Oleada " + oleada + "/" + OLEADA_FINAL + " ---");
        tablero.mostrar();
        System.out.println(jugador.getEstado());
        for (Enemigo e : enemigos)
            if (e instanceof Jefe) System.out.println("Vida del jefe: " + e.getSalud());
    }

    private void mostrarAyuda() {
        System.out.println("""

                OBJETIVO: supera 5 oleadas y derrota al jefe.
                Controles (luego Enter): w/a/s/d mover, f disparar, x salir
                J tu | E enemigo | B blindado (2 golpes) | X jefe
                | tu disparo | * disparo enemigo
                Mejoras: + salud | T disparo triple | O escudo
                Los enemigos bajan cada 8 turnos. No dejes que lleguen a tu zona!""");
    }

    public static void main(String[] args) {
        new Juego().iniciar();
    }
}
