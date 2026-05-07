package com.jarr.graficador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Ventana principal de la aplicacion.
 */
public class VentanaPrincipal extends JFrame {

    private final GraficoPastel graficoPastel;
    private final GraficoSecuencia graficoSecuencia;
    private final GraficoCaja graficoCaja;

    private final JCheckBox secuenciaCategoriaA;
    private final JCheckBox secuenciaCategoriaG;
    private final JCheckBox cajaCategoriaA;
    private final JCheckBox cajaCategoriaG;

    public VentanaPrincipal() {
        super("Visualizador de Datos - Trabajo Final");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        this.graficoPastel = new GraficoPastel();
        this.graficoSecuencia = new GraficoSecuencia();
        this.graficoCaja = new GraficoCaja();

        this.secuenciaCategoriaA = new JCheckBox("Categoria A", true);
        this.secuenciaCategoriaG = new JCheckBox("Categoria G", true);
        this.cajaCategoriaA = new JCheckBox("Categoria A", true);
        this.cajaCategoriaG = new JCheckBox("Categoria G", true);

        setJMenuBar(crearBarraMenu());
        add(crearContenidoPrincipal(), BorderLayout.CENTER);
    }

    private JMenuBar crearBarraMenu() {
        JMenuBar barraMenu = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");

        JMenuItem itemAbrir = new JMenuItem("Abrir CSV...");
        itemAbrir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        itemAbrir.addActionListener(this::abrirArchivoCsv);

        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> System.exit(0));

        menuArchivo.add(itemAbrir);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);

        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem itemAcercaDe = new JMenuItem("Acerca de...");
        itemAcercaDe.addActionListener(e -> mostrarAcercaDe());
        menuAyuda.add(itemAcercaDe);

        barraMenu.add(menuArchivo);
        barraMenu.add(menuAyuda);

        return barraMenu;
    }

    private JTabbedPane crearContenidoPrincipal() {
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Pastel", crearPestanaPastel());
        pestanas.addTab("Secuencia", crearPestanaSecuencia());
        pestanas.addTab("Boxplot", crearPestanaBoxplot());
        return pestanas;
    }

    private JPanel crearPestanaPastel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(graficoPastel, BorderLayout.CENTER);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JRadioButton radioConteo = new JRadioButton("Conteo", true);
        JRadioButton radioPorcentaje = new JRadioButton("Porcentaje");
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(radioConteo);
        grupo.add(radioPorcentaje);

        radioConteo.addActionListener(e -> graficoPastel.setMostrarPorcentaje(false));
        radioPorcentaje.addActionListener(e -> graficoPastel.setMostrarPorcentaje(true));

        controles.add(radioConteo);
        controles.add(radioPorcentaje);
        panel.add(controles, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPestanaSecuencia() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(graficoSecuencia, BorderLayout.CENTER);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER));
        // TODO: hacer dinamico segun las categorias del archivo cargado.
        secuenciaCategoriaA.addActionListener(
                e -> graficoSecuencia.setCategoriaVisible('A', secuenciaCategoriaA.isSelected()));
        secuenciaCategoriaG.addActionListener(
                e -> graficoSecuencia.setCategoriaVisible('G', secuenciaCategoriaG.isSelected()));

        controles.add(secuenciaCategoriaA);
        controles.add(secuenciaCategoriaG);
        panel.add(controles, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPestanaBoxplot() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(graficoCaja, BorderLayout.CENTER);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER));
        // TODO: hacer dinamico segun las categorias del archivo cargado.
        cajaCategoriaA.addActionListener(e -> graficoCaja.setCategoriaVisible('A', cajaCategoriaA.isSelected()));
        cajaCategoriaG.addActionListener(e -> graficoCaja.setCategoriaVisible('G', cajaCategoriaG.isSelected()));

        controles.add(cajaCategoriaA);
        controles.add(cajaCategoriaG);
        panel.add(controles, BorderLayout.SOUTH);

        return panel;
    }

    private void abrirArchivoCsv(ActionEvent event) {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));

        int resultado = selector.showOpenDialog(this);
        if (resultado != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        try {
            cargarDatos(LectorDatos.leer(archivo));
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al cargar archivo", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            String mensaje = e.getMessage() == null ? "Ocurrio un error inesperado al cargar el archivo." : e.getMessage();
            JOptionPane.showMessageDialog(this, mensaje, "Error al cargar archivo", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarAcercaDe() {
        String mensaje = "Visualizador de Datos\n"
                + "Trabajo Final - Lenguajes Orientados a Objetos\n"
                + "Universidad An\u00e1huac M\u00e9xico\n\n"
                // TODO: reemplazar con el nombre completo del autor.
                + "Autor: TODO\n\n"
                + "Dra. Mar\u00eda del Carmen Villar Pati\u00f1o";
        JOptionPane.showMessageDialog(this, mensaje, "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cargarDatos(List<RegistroDato> datos) {
        graficoPastel.setDatos(datos);
        graficoSecuencia.setDatos(datos);
        graficoCaja.setDatos(datos);

        graficoSecuencia.setCategoriaVisible('A', secuenciaCategoriaA.isSelected());
        graficoSecuencia.setCategoriaVisible('G', secuenciaCategoriaG.isSelected());
        graficoCaja.setCategoriaVisible('A', cajaCategoriaA.isSelected());
        graficoCaja.setCategoriaVisible('G', cajaCategoriaG.isSelected());
    }
}
