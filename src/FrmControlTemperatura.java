import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;

import datechooser.beans.DateChooserCombo;

import java.util.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import modelo.ControlTemperatura;
import paqueteUtil.CSVLoader;
import servicios.TemperaturaServicios;

import javax.swing.JLabel;
import javax.swing.JTabbedPane;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Image;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import org.jfree.chart.renderer.category.BarRenderer;
import java.awt.Color;
import java.awt.Paint;

import java.awt.Point;
import java.awt.event.MouseEvent;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class FrmControlTemperatura extends JFrame {

    private LocalDate convertirFecha(DateChooserCombo chooser) {
        Date fechaUI = chooser.getSelectedDate().getTime();

        return fechaUI.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private DateChooserCombo fechaInicio;
    private DateChooserCombo fechaFin;
    private List<ControlTemperatura> datosTemperatura;
    private JLabel lblResultados;
    private JComboBox<String> comboCiudades;
    private JTabbedPane tabs;
    private JPanel panelGrafica;

    public FrmControlTemperatura() {

        ToolTipManager.sharedInstance().setInitialDelay(200);
        ToolTipManager.sharedInstance().setDismissDelay(4000);
        ToolTipManager.sharedInstance().setReshowDelay(100);

        UIManager.put("ToolTip.background", Color.WHITE);
        UIManager.put("ToolTip.foreground", Color.BLACK);
        UIManager.put("ToolTip.font", new Font("Segoe UI", Font.PLAIN, 12));

        setTitle("SISTEMA CONTROL DE TEMPERATURA");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // Panel superior (con botones)
        JPanel panelTop = new JPanel();
        panelTop.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.WHITE),
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY)));

        JButton btnGraficas = new JButton() {
            @Override
            public Point getToolTipLocation(MouseEvent event) {
                return new Point(getWidth() / 60, getHeight() - 15);
            }
        };

        JButton btnEstadisticas = new JButton() {
            @Override
            public Point getToolTipLocation(MouseEvent event) {
                return new Point(getWidth() / 10, getHeight() - 15);
            }
        };

        btnGraficas.setText("");
        btnEstadisticas.setText("");

        btnGraficas.setToolTipText("<html><b>Gráficas</b><br>Ver gráficos de temperatura</html>");
        btnEstadisticas.setToolTipText("<html><b>Estadísticas</b><br>Ver resumen numérico</html>");

        btnGraficas.setFocusPainted(false);
        btnEstadisticas.setFocusPainted(true);

        btnGraficas.setBackground(Color.WHITE);
        btnGraficas.setOpaque(true);
        btnGraficas.setContentAreaFilled(false);
        btnGraficas.setFocusPainted(false);
        btnGraficas.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        btnEstadisticas.setBackground(Color.WHITE);
        btnEstadisticas.setOpaque(true);
        btnEstadisticas.setContentAreaFilled(false);
        btnEstadisticas.setFocusPainted(false);
        btnEstadisticas.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        btnGraficas.addActionListener(e -> {
            btnGraficas.setText("Gráficas");
            btnEstadisticas.setText("");

            btnGraficas.setEnabled(false);
            btnEstadisticas.setEnabled(true);

            tabs.setSelectedIndex(0);

            try {

                LocalDate inicio = convertirFecha(fechaInicio);
                LocalDate fin = convertirFecha(fechaFin);

                if (inicio.isAfter(fin)) {
                    lblResultados.setText("Error: La fecha inicio no puede ser mayor que la fecha fin");
                    return;
                }

                var promedios = TemperaturaServicios.promedioPorCiudad(
                        datosTemperatura, inicio, fin);

                if (promedios.isEmpty()) {
                    lblResultados.setText("No hay datos en ese rango de fechas");
                    return;
                }

                DefaultCategoryDataset dataset = new DefaultCategoryDataset();

                promedios.entrySet().stream()
                        .sorted(Map.Entry.comparingByValue())
                        .forEach(entry -> {
                            dataset.addValue(entry.getValue(), "Temperatura", entry.getKey());
                        });

                JFreeChart chart = ChartFactory.createBarChart(
                 "Promedio de Temperaturas",
     "Ciudad",
        "Temperatura (°C)",
                        dataset);

                BarRenderer renderer = new BarRenderer() {
                    @Override
                    public Paint getItemPaint(int row, int column) {

                        double valor = dataset.getValue(row, column).doubleValue();

                        if (valor < 20)
                            return Color.BLUE;
                        else if (valor < 25)
                            return Color.YELLOW;
                        else if (valor < 30)
                            return Color.ORANGE;
                        else
                            return Color.RED;
                    }
                };

                chart.getCategoryPlot().setRenderer(renderer);

                chart.setBackgroundPaint(Color.WHITE);

                ChartPanel chartPanel = new ChartPanel(chart);

                panelGrafica.removeAll();
                panelGrafica.add(chartPanel, BorderLayout.CENTER);
                panelGrafica.revalidate();
                panelGrafica.repaint();

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnEstadisticas.addActionListener(e -> {
            btnEstadisticas.setText("Estadísticas");
            btnGraficas.setText("");

            btnEstadisticas.setEnabled(false);
            btnGraficas.setEnabled(true);
            tabs.setSelectedIndex(1);

            try {
                String ciudad = (String) comboCiudades.getSelectedItem();

                LocalDate inicio = convertirFecha(fechaInicio);
                LocalDate fin = convertirFecha(fechaFin);

                var promedios = TemperaturaServicios.promedioPorCiudad(
                        datosTemperatura, inicio, fin);

                Double promedioCiudad = promedios.get(ciudad);

                ControlTemperatura max = TemperaturaServicios.ciudadMasCaliente(datosTemperatura, inicio);
                ControlTemperatura min = TemperaturaServicios.ciudadMasFria(datosTemperatura, inicio);

                lblResultados.setText(
                        "<html><div style='text-align:center;'>"
                                + "<table style='margin:auto; font-size:14px;'>"

                                + "<tr>"
                                + "<td align='right'><b>CIUDAD:</b></td>"
                                + "<td align='left'><span style='font-weight:normal;'>" + ciudad + "</span></td>"
                                + "</tr>"

                                + "<tr>"
                                + "<td align='right'><b>PROMEDIO:</b></td>"
                                + "<td align='left'><span style='font-weight:normal;'>"
                                + (promedioCiudad != null ? String.format("%.2f", promedioCiudad) : "Sin datos")
                                + "</span></td>"
                                + "</tr>"

                                + "<tr><td colspan='2'>&nbsp;</td></tr>"

                                + "<tr>"
                                + "<td align='right'><b>MÁS CALUROSA:</b></td>"
                                + "<td align='left'><span style='font-weight:normal;'>"
                                + (max != null ? max.getCiudad() : "-")
                                + "</span></td>"
                                + "</tr>"

                                + "<tr>"
                                + "<td align='right'><b>MÁS FRÍA:</b></td>"
                                + "<td align='left'><span style='font-weight:normal;'>"
                                + (min != null ? min.getCiudad() : "-")
                                + "</span></td>"
                                + "</tr>"

                                + "</table></div></html>");

            } catch (Exception ex) {
                ex.printStackTrace();
                lblResultados.setText("Error en cálculo");
            }
        });

        ImageIcon iconGrafica = new ImageIcon(getClass().getResource("/iconos/grafica 1.png"));
        Image imgGrafica = iconGrafica.getImage().getScaledInstance(155, 70, Image.SCALE_SMOOTH);
        btnGraficas.setIcon(new ImageIcon(imgGrafica));

        ImageIcon iconEstad = new ImageIcon(getClass().getResource("/iconos/estadistica 2.png"));
        Image imgEstad = iconEstad.getImage().getScaledInstance(155, 70, Image.SCALE_SMOOTH);
        btnEstadisticas.setIcon(new ImageIcon(imgEstad));

        btnGraficas.setHorizontalTextPosition(JButton.CENTER);
        btnGraficas.setVerticalTextPosition(JButton.BOTTOM);

        btnEstadisticas.setHorizontalTextPosition(JButton.CENTER);
        btnEstadisticas.setVerticalTextPosition(JButton.BOTTOM);

        panelTop.add(btnGraficas);
        panelTop.add(btnEstadisticas);

        // Panel central (con filtros)
        JPanel panelCenter = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 25));

        panelCenter.add(new JLabel("Ciudad"));
        comboCiudades = new JComboBox<>();
        comboCiudades.setPreferredSize(new java.awt.Dimension(140, 30));
        panelCenter.add(comboCiudades);
        panelCenter.add(new JLabel(""));

        panelCenter.add(new JLabel("Desde"));
        fechaInicio = new DateChooserCombo();
        fechaInicio.setPreferredSize(new java.awt.Dimension(140, 30));
        panelCenter.add(fechaInicio);

        panelCenter.add(new JLabel("Hasta"));
        fechaFin = new DateChooserCombo();
        fechaFin.setPreferredSize(new java.awt.Dimension(140, 30));
        panelCenter.add(fechaFin);
        panelCenter.add(new JLabel(""));

        // Panel inferior (resultados)

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(panelTop, BorderLayout.NORTH);
        panelSuperior.add(panelCenter, BorderLayout.CENTER);

        tabs = new JTabbedPane();

        JPanel panelEstadisticas = new JPanel(new BorderLayout());
        lblResultados = new JLabel("", JLabel.CENTER);
        lblResultados.setVerticalAlignment(JLabel.CENTER);
        panelEstadisticas.add(lblResultados, BorderLayout.CENTER);

        panelGrafica = new JPanel(new BorderLayout());

        tabs.addTab("GRÁFICAS", panelGrafica);
        tabs.addTab("ESTADÍSTICAS", panelEstadisticas);

        add(panelSuperior, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        // Cargar datos desde CSV
        try {
            datosTemperatura = CSVLoader.cargar("src/datos/temperaturas.csv");

            comboCiudades.removeAllItems();

            datosTemperatura.stream()
                    .map(d -> d.getCiudad())
                    .distinct()
                    .forEach(ciudad -> comboCiudades.addItem(ciudad));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
