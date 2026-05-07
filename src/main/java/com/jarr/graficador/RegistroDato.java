package com.jarr.graficador;

/**
 * Representa una fila de datos del archivo de entrada.
 */
public final class RegistroDato {

    private final char categoria;
    private final int valor;

    /**
     * Crea un registro con la categoria y el valor indicados.
     *
     * @param categoria categoria asociada
     * @param valor valor numerico asociado
     */
    public RegistroDato(char categoria, int valor) {
        this.categoria = categoria;
        this.valor = valor;
    }

    /**
     * Devuelve la categoria del registro.
     *
     * @return categoria
     */
    public char getCategoria() {
        return categoria;
    }

    /**
     * Devuelve el valor del registro.
     *
     * @return valor
     */
    public int getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return "RegistroDato{categoria=" + categoria + ", valor=" + valor + "}";
    }
}
