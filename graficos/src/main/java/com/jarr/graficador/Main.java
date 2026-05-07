package com.jarr.graficador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) throws Exception {
        List<RegistroDato> datos = LectorDatos.leer(new File("datos_prueba.csv"));

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Prueba Segmento 4 - Pastel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(600, 600);
            frame.setLayout(new BorderLayout());

            GraficoPastel pastel = new GraficoPastel();
            pastel.setDatos(datos);

            JPanel controles = new JPanel(new FlowLayout());
            JRadioButton porConteo = new JRadioButton("Conteo", true);
            JRadioButton porPorcentaje = new JRadioButton("Porcentaje");
            ButtonGroup grupo = new ButtonGroup();
            grupo.add(porConteo);
            grupo.add(porPorcentaje);

            porConteo.addActionListener(e -> pastel.setMostrarPorcentaje(false));
            porPorcentaje.addActionListener(e -> pastel.setMostrarPorcentaje(true));

            controles.add(porConteo);
            controles.add(porPorcentaje);

            frame.add(pastel, BorderLayout.CENTER);
            frame.add(controles, BorderLayout.SOUTH);

            frame.setVisible(true);
        });
    }
}