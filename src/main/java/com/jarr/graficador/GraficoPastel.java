package com.jarr.graficador;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Base para un grafico de pastel.
 */
public class GraficoPastel extends Grafico {

    private boolean mostrarPorcentaje = false;

    public GraficoPastel() {
        super();
        setTitulo("Pastel");
    }

    /**
     * Indica si las etiquetas deben mostrar porcentaje.
     *
     * @return true si se muestran porcentajes
     */
    public boolean isMostrarPorcentaje() {
        return mostrarPorcentaje;
    }

    /**
     * Configura si las etiquetas deben mostrar porcentaje.
     *
     * @param mostrar true para mostrar porcentajes
     */
    public void setMostrarPorcentaje(boolean mostrar) {
        this.mostrarPorcentaje = mostrar;
        repaint();
    }

    @Override
    protected void dibujar(Graphics2D g2) {
        if (datos.isEmpty()) {
            return;
        }

        Map<Character, Integer> conteos = new HashMap<>();
        for (RegistroDato dato : datos) {
            char categoria = dato.getCategoria();
            conteos.put(categoria, conteos.getOrDefault(categoria, 0) + 1);
        }

        List<Character> categorias = new ArrayList<>(conteos.keySet());
        Collections.sort(categorias);

        int margenSuperior = 50;
        int margenLateral = 40;
        int margenInferior = 40;
        int anchoDisponible = getWidth() - (margenLateral * 2);
        int altoDisponible = getHeight() - margenSuperior - margenInferior;

        if (anchoDisponible <= 0 || altoDisponible <= 0) {
            return;
        }

        int diametro = Math.min(anchoDisponible, altoDisponible);
        int areaX = margenLateral;
        int areaY = margenSuperior;
        int x = areaX + (anchoDisponible - diametro) / 2;
        int y = areaY + (altoDisponible - diametro) / 2;
        int radio = diametro / 2;
        int centroX = x + radio;
        int centroY = y + radio;
        int total = datos.size();
        int anguloInicio = 0;
        int angulosUsados = 0;

        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics metricas = g2.getFontMetrics();

        for (int indice = 0; indice < categorias.size(); indice++) {
            char categoria = categorias.get(indice);
            int conteo = conteos.get(categoria);
            int anguloExtension;

            if (indice == categorias.size() - 1) {
                anguloExtension = 360 - angulosUsados;
            } else {
                anguloExtension = (int) Math.round((conteo * 360.0) / total);
                angulosUsados += anguloExtension;
            }

            g2.setColor(colorParaCategoria(indice));
            g2.fillArc(x, y, diametro, diametro, anguloInicio, anguloExtension);
            g2.setColor(Color.BLACK);
            g2.drawArc(x, y, diametro, diametro, anguloInicio, anguloExtension);

            double anguloMedio = Math.toRadians(anguloInicio + (anguloExtension / 2.0));
            double distanciaEtiqueta = radio * 0.7;
            int textoX = (int) Math.round(centroX + (distanciaEtiqueta * Math.cos(anguloMedio)));
            int textoY = (int) Math.round(centroY - (distanciaEtiqueta * Math.sin(anguloMedio)));

            String texto = construirEtiqueta(categoria, conteo, total);
            int anchoTexto = metricas.stringWidth(texto);
            int altoTexto = metricas.getAscent() - metricas.getDescent();
            g2.drawString(texto, textoX - (anchoTexto / 2), textoY + (altoTexto / 2));

            anguloInicio += anguloExtension;
        }
    }

    private Color colorParaCategoria(int indice) {
        if (indice == 0) {
            return new Color(230, 120, 180);
        }
        if (indice == 1) {
            return new Color(140, 90, 190);
        }
        return Color.LIGHT_GRAY;
    }

    private String construirEtiqueta(char categoria, int conteo, int total) {
        if (!mostrarPorcentaje) {
            return categoria + " " + conteo;
        }

        int porcentaje = (int) Math.round((conteo * 100.0) / total);
        return categoria + " " + porcentaje + "%";
    }
}
