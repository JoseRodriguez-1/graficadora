package com.jarr.graficador;

import java.awt.GridLayout;
import java.io.File;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) throws Exception {
        List<RegistroDato> datos = LectorDatos.leer(new File("datos_prueba.csv"));

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Prueba Segmento 3");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 400);
            frame.setLayout(new GridLayout(1, 3));

            GraficoPastel pastel = new GraficoPastel();
            GraficoSecuencia secuencia = new GraficoSecuencia();
            GraficoCaja caja = new GraficoCaja();

            pastel.setDatos(datos);
            secuencia.setDatos(datos);
            caja.setDatos(datos);

            frame.add(pastel);
            frame.add(secuencia);
            frame.add(caja);

            frame.setVisible(true);
        });
    }
}