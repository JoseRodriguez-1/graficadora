package com.jarr.graficador;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Base para un grafico de secuencia.
 */
public class GraficoSecuencia extends Grafico {

    private Set<Character> categoriasVisibles;

    public GraficoSecuencia() {
        super();
        this.categoriasVisibles = new HashSet<>();
        setTitulo("Secuencia");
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

        g2.setColor(Color.BLACK);
        g2.drawLine(plotX, plotY + plotAlto, plotX + plotAncho, plotY + plotAlto);
        g2.drawLine(plotX, plotY, plotX, plotY + plotAlto);

        Font fuenteEjes = new Font("SansSerif", Font.PLAIN, 10);
        g2.setFont(fuenteEjes);
        FontMetrics metricas = g2.getFontMetrics();

        for (int valor = 0; valor <= 60; valor += 5) {
            int y = mapearY(valor, plotY, plotAlto);
            g2.drawLine(plotX - 5, y, plotX, y);

            String texto = String.valueOf(valor);
            int anchoTexto = metricas.stringWidth(texto);
            g2.drawString(texto, plotX - 10 - anchoTexto, y + (metricas.getAscent() / 2) - 2);
        }

        List<Character> categoriasOrdenadas = new ArrayList<>(categoriasVisibles);
        Collections.sort(categoriasOrdenadas);

        int maximoPuntos = 0;
        for (int indiceCategoria = 0; indiceCategoria < categoriasOrdenadas.size(); indiceCategoria++) {
            char categoria = categoriasOrdenadas.get(indiceCategoria);
            List<Integer> valores = filtrarValores(categoria);
            if (valores.isEmpty()) {
                continue;
            }

            maximoPuntos = Math.max(maximoPuntos, valores.size());

            Color color = colorParaCategoria(indiceCategoria);
            double media = Estadistica.media(valores);
            double desviacion = Estadistica.desviacionEstandar(valores);

            dibujarLineaHorizontal(g2, plotX, plotY, plotAncho, plotAlto, media, color);
            Color colorClaro = color.brighter();
            dibujarLineaHorizontal(g2, plotX, plotY, plotAncho, plotAlto, media + desviacion, colorClaro);
            dibujarLineaHorizontal(g2, plotX, plotY, plotAncho, plotAlto, media - desviacion, colorClaro);

            g2.setColor(color);
            int puntoAnteriorX = -1;
            int puntoAnteriorY = -1;

            for (int i = 0; i < valores.size(); i++) {
                int indice = i + 1;
                int puntoX = mapearX(indice, valores.size(), plotX, plotAncho);
                int puntoY = mapearY(valores.get(i), plotY, plotAlto);

                if (i > 0) {
                    g2.drawLine(puntoAnteriorX, puntoAnteriorY, puntoX, puntoY);
                }

                g2.fillOval(puntoX - 2, puntoY - 2, 4, 4);
                puntoAnteriorX = puntoX;
                puntoAnteriorY = puntoY;
            }
        }

        if (maximoPuntos > 0) {
            int pasoEtiquetas = maximoPuntos <= 15 ? 1 : (maximoPuntos <= 30 ? 2 : 5);
            for (int indice = 1; indice <= maximoPuntos; indice++) {
                int x = mapearX(indice, maximoPuntos, plotX, plotAncho);
                int baseY = plotY + plotAlto;
                g2.setColor(Color.BLACK);
                g2.drawLine(x, baseY, x, baseY + 5);

                if ((indice - 1) % pasoEtiquetas == 0) {
                    String texto = String.valueOf(indice);
                    int anchoTexto = metricas.stringWidth(texto);
                    g2.drawString(texto, x - (anchoTexto / 2), baseY + metricas.getAscent() + 8);
                }
            }
        }

        dibujarEtiquetaValor(g2, plotX, plotY, plotAlto);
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
            return new Color(70, 100, 200);
        }
        if (indice == 1) {
            return new Color(200, 70, 70);
        }
        return Color.GRAY;
    }

    private int mapearX(int indice, int totalPuntos, int plotX, int plotAncho) {
        return (int) Math.round(plotX + (indice / (double) (totalPuntos + 1)) * plotAncho);
    }

    private int mapearY(double valor, int plotY, int plotAlto) {
        return (int) Math.round(plotY + plotAlto - (valor / 60.0) * plotAlto);
    }

    private void dibujarLineaHorizontal(
            Graphics2D g2, int plotX, int plotY, int plotAncho, int plotAlto, double valor, Color color) {
        double valorAcotado = Math.max(0.0, Math.min(60.0, valor));
        int y = mapearY(valorAcotado, plotY, plotAlto);
        g2.setColor(color);
        g2.drawLine(plotX, y, plotX + plotAncho, y);
    }

    private void dibujarEtiquetaValor(Graphics2D g2, int plotX, int plotY, int plotAlto) {
        FontMetrics metricas = g2.getFontMetrics();
        String texto = "Valor";
        int centroY = plotY + (plotAlto / 2);
        int x = plotX - 45;

        AffineTransform transformacionOriginal = g2.getTransform();
        g2.rotate(-Math.PI / 2, x, centroY);
        g2.setColor(Color.BLACK);
        g2.drawString(texto, x - (metricas.stringWidth(texto) / 2), centroY + (metricas.getAscent() / 2));
        g2.setTransform(transformacionOriginal);
    }
}
