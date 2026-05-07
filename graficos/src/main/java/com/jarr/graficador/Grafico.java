package com.jarr.graficador;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * Base comun para los distintos tipos de graficos.
 */
public abstract class Grafico extends JPanel {

    protected String titulo;
    protected String nombreEjeX;
    protected String nombreEjeY;
    protected String leyenda;
    protected List<RegistroDato> datos;

    public Grafico() {
        this.datos = new ArrayList<>();
        setBackground(Color.WHITE);
    }

    /**
     * Establece el titulo del grafico.
     *
     * @param titulo titulo a mostrar
     */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
        repaint();
    }

    /**
     * Establece el nombre del eje X.
     *
     * @param nombreEjeX nombre del eje X
     */
    public void setNombreEjeX(String nombreEjeX) {
        this.nombreEjeX = nombreEjeX;
        repaint();
    }

    /**
     * Establece el nombre del eje Y.
     *
     * @param nombreEjeY nombre del eje Y
     */
    public void setNombreEjeY(String nombreEjeY) {
        this.nombreEjeY = nombreEjeY;
        repaint();
    }

    /**
     * Establece la leyenda del grafico.
     *
     * @param leyenda leyenda a mostrar
     */
    public void setLeyenda(String leyenda) {
        this.leyenda = leyenda;
        repaint();
    }

    /**
     * Establece los datos del grafico.
     *
     * @param datos lista de registros a representar
     */
    public void setDatos(List<RegistroDato> datos) {
        if (datos == null) {
            this.datos = new ArrayList<>();
        } else {
            this.datos = new ArrayList<>(datos);
        }
        repaint();
    }

    /**
     * Dibuja el contenido especifico del grafico.
     *
     * @param g2 contexto grafico
     */
    protected abstract void dibujar(Graphics2D g2);

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (titulo != null && !titulo.isEmpty()) {
            FontMetrics metricas = g2.getFontMetrics();
            int x = (getWidth() - metricas.stringWidth(titulo)) / 2;
            int y = metricas.getAscent() + 10;
            g2.drawString(titulo, x, y);
        }

        dibujar(g2);
    }
}
