package com.jarr.graficador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.util.List;

import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) throws Exception {
        List<RegistroDato> datos = LectorDatos.leer(new File("datos_prueba.csv"));

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Prueba Segmento 6 - Boxplot");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLayout(new BorderLayout());

            GraficoCaja caja = new GraficoCaja();
            caja.setDatos(datos);

            JPanel controles = new JPanel(new FlowLayout());
            JCheckBox mostrarA = new JCheckBox("Categoría A", true);
            JCheckBox mostrarG = new JCheckBox("Categoría G", true);

            mostrarA.addActionListener(e -> caja.setCategoriaVisible('A', mostrarA.isSelected()));
            mostrarG.addActionListener(e -> caja.setCategoriaVisible('G', mostrarG.isSelected()));

            controles.add(mostrarA);
            controles.add(mostrarG);

            frame.add(caja, BorderLayout.CENTER);
            frame.add(controles, BorderLayout.SOUTH);

            frame.setVisible(true);
        });
    }
}