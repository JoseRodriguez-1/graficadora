package com.jarr.graficador;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Base para un grafico tipo boxplot.
 */
public class GraficoCaja extends Grafico {

    private Set<Character> categoriasVisibles;
    private int plotYActual;
    private int plotAltoActual;

    public GraficoCaja() {
        super();
        this.categoriasVisibles = new HashSet<>();
        setTitulo("Boxplot");
    }

    /**
     * Actualiza la visibilidad de una categoria.
     *
     * @param categoria categoria a actualizar
     * @param visible true si debe mostrarse
     */
    public void setCategoriaVisible(char categoria, boolean visible) {
        if (visible) {
            categoriasVisibles.add(categoria);
        } else {
            categoriasVisibles.remove(categoria);
        }
        repaint();
    }

    /**
     * Devuelve una copia inmutable de las categorias visibles.
     *
     * @return categorias visibles
     */
    public Set<Character> getCategoriasVisibles() {
        return Collections.unmodifiableSet(new HashSet<>(categoriasVisibles));
    }

    @Override
    public void setDatos(List<RegistroDato> datos) {
        categoriasVisibles.clear();
        if (datos != null) {
            for (RegistroDato dato : datos) {
                categoriasVisibles.add(dato.getCategoria());
            }
        }
        super.setDatos(datos);
    }

    @Override
    protected void dibujar(Graphics2D g2) {
        if (datos.isEmpty() || categoriasVisibles.isEmpty()) {
            return;
        }

        int margenSuperior = 50;
        int margenInferior = 50;
        int margenIzquierdo = 60;
        int margenDerecho = 30;

        int plotX = margenIzquierdo;
        int plotY = margenSuperior;
        int plotAncho = getWidth() - margenIzquierdo - margenDerecho;
        int plotAlto = getHeight() - margenSuperior - margenInferior;

        if (plotAncho <= 0 || plotAlto <= 0) {
            return;
        }

        this.plotYActual = plotY;
        this.plotAltoActual = plotAlto;

        g2.setColor(Color.BLACK);
        g2.drawLine(plotX, plotY + plotAlto, plotX + plotAncho, plotY + plotAlto);
        dibujarEjeY(g2, plotX, plotY, plotAlto);
        dibujarEtiquetaValor(g2, plotX, plotY, plotAlto);

        List<Character> categoriasOrdenadas = new ArrayList<>(categoriasVisibles);
        Collections.sort(categoriasOrdenadas);

        List<Character> categoriasConDatos = new ArrayList<>();
        for (char categoria : categoriasOrdenadas) {
            if (!filtrarValores(categoria).isEmpty()) {
                categoriasConDatos.add(categoria);
            }
        }

        if (categoriasConDatos.isEmpty()) {
            return;
        }

        int totalCategorias = categoriasConDatos.size();
        double seccion = plotAncho / (double) totalCategorias;
        int anchoCaja = (int) Math.round(Math.min(60.0, seccion * 0.5));

        for (int i = 0; i < totalCategorias; i++) {
            char categoria = categoriasConDatos.get(i);
            List<Integer> valores = filtrarValores(categoria);

            int minimo = Estadistica.minimo(valores);
            int maximo = Estadistica.maximo(valores);
            double q1 = Estadistica.q1(valores);
            double q2 = Estadistica.q2(valores);
            double q3 = Estadistica.q3(valores);
            double media = Estadistica.media(valores);

            int centroX = (int) Math.round(plotX + ((i + 0.5) * seccion));
            int cajaX = centroX - (anchoCaja / 2);
            int cajaY = valorAY(q3);
            int cajaAlto = valorAY(q1) - cajaY;

            int yMin = valorAY(minimo);
            int yMax = valorAY(maximo);
            int yQ1 = valorAY(q1);
            int yQ2 = valorAY(q2);
            int yQ3 = valorAY(q3);
            int yMedia = valorAY(media);

            g2.setColor(colorParaCategoria(i));
            g2.fillRect(cajaX, cajaY, anchoCaja, cajaAlto);
            g2.setColor(Color.BLACK);
            g2.drawRect(cajaX, cajaY, anchoCaja, cajaAlto);

            Stroke trazoOriginal = g2.getStroke();
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(cajaX, yQ2, cajaX + anchoCaja, yQ2);
            g2.setStroke(trazoOriginal);

            int mediaTapa = anchoCaja / 4;
            g2.drawLine(centroX, yQ1, centroX, yMin);
            g2.drawLine(centroX, yQ3, centroX, yMax);
            g2.drawLine(centroX - mediaTapa, yMin, centroX + mediaTapa, yMin);
            g2.drawLine(centroX - mediaTapa, yMax, centroX + mediaTapa, yMax);

            g2.setColor(new Color(240, 220, 30));
            g2.fillOval(centroX - 6, yMedia - 6, 12, 12);
            g2.setColor(Color.BLACK);
            g2.drawOval(centroX - 6, yMedia - 6, 12, 12);

            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            FontMetrics metricas = g2.getFontMetrics();
            String texto = String.valueOf(categoria);
            g2.drawString(
                    texto,
                    centroX - (metricas.stringWidth(texto) / 2),
                    plotY + plotAlto + metricas.getAscent() + 10);
        }
    }

    private void dibujarEjeY(Graphics2D g2, int plotX, int plotY, int plotAlto) {
        g2.setColor(Color.BLACK);
        g2.drawLine(plotX, plotY, plotX, plotY + plotAlto);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        FontMetrics metricas = g2.getFontMetrics();

        for (int valor = 0; valor <= 60; valor += 5) {
            int y = valorAY(valor);
            g2.drawLine(plotX - 5, y, plotX, y);

            String texto = String.valueOf(valor);
            int anchoTexto = metricas.stringWidth(texto);
            g2.drawString(texto, plotX - 10 - anchoTexto, y + (metricas.getAscent() / 2) - 2);
        }
    }

    private void dibujarEtiquetaValor(Graphics2D g2, int plotX, int plotY, int plotAlto) {
        String texto = "Valor";
        FontMetrics metricas = g2.getFontMetrics();
        int centroY = plotY + (plotAlto / 2);
        int x = plotX - 45;

        AffineTransform transformacionOriginal = g2.getTransform();
        g2.rotate(-Math.PI / 2, x, centroY);
        g2.setColor(Color.BLACK);
        g2.drawString(texto, x - (metricas.stringWidth(texto) / 2), centroY + (metricas.getAscent() / 2));
        g2.setTransform(transformacionOriginal);
    }

    private List<Integer> filtrarValores(char categoria) {
        List<Integer> valores = new ArrayList<>();
        for (RegistroDato dato : datos) {
            if (dato.getCategoria() == categoria) {
                valores.add(dato.getValor());
            }
        }
        return valores;
    }

    private Color colorParaCategoria(int indice) {
        if (indice == 0) {
            return new Color(220, 50, 50);
        }
        if (indice == 1) {
            return new Color(255, 140, 0);
        }
        return Color.LIGHT_GRAY;
    }

    private int valorAY(double valor) {
        return (int) Math.round(plotYActual + plotAltoActual - (valor / 60.0) * plotAltoActual);
    }
}
