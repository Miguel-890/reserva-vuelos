package modelo;

public enum TamanoAvion {
    PEQUENO(10, 4),
    MEDIANO(15, 6),
    GRANDE(20, 6);

    private final int filas;
    private final int columnas;

    TamanoAvion(int filas, int columnas) {
        this.filas = filas;
        this.columnas = columnas;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getCapacidad() {
        return this.filas * this.columnas;
    }

}
