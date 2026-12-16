public enum TipoMejora {
    SALUD('+'), ATAQUE('T'), ESCUDO('O');

    private final char simbolo;

    TipoMejora(char simbolo) { this.simbolo = simbolo; }

    public char getSimbolo() { return simbolo; }
}
