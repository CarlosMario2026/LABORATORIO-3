import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JTextField;

import datechooser.beans.DateChooserCombo;

import java.util.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import modelo.ControlTemperatura;
import paqueteUtil.CSVLoader;
import servicios.TemperaturaServicios;

import javax.swing.JTextArea;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class FrmControlTemperatura extends JFrame {

    private LocalDate convertirFecha(DateChooserCombo chooser) {
        Date fechaUI = chooser.getSelectedDate().getTime();

        return fechaUI.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private DateChooserCombo fechaInicio;
    private DateChooserCombo fechaFin;
    private DateChooserCombo fechaConsulta;

    private List<ControlTemperatura> datosTemperatura;

    private JTextArea txtResultados;

    public FrmControlTemperatura() {
        setTitle("SISTEMA CONTROL DE TEMPERATURA");
        setSize(650, 330);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // Panel superior (cargar datos)
        JPanel panelTop = new JPanel(new BorderLayout());
        JButton btnCargarDatos = new JButton("Cargar Datos");
        panelTop.add(btnCargarDatos, BorderLayout.CENTER);

        btnCargarDatos.addActionListener(e -> {
            System.out.println("CLICK OK");

            try {
                datosTemperatura = CSVLoader.cargar("src/datos/Temperaturas.csv");
                txtResultados.setText("Datos cargados: " + datosTemperatura.size());
            } catch (Exception ex) {
                ex.printStackTrace();
                txtResultados.setText("Error: " + ex.getMessage());
            }
        });

        // Panel central (mostrar datos)
        JPanel panelCenter = new JPanel(new GridLayout(3, 3, 10, 10));

        panelCenter.add(new JLabel("Fecha Inicio (dd/MM/yyyy)"));
        fechaInicio = new DateChooserCombo();
        panelCenter.add(fechaInicio);
        JButton btnPromedios = new JButton("Calcular Promedios");
        panelCenter.add(btnPromedios);

        panelCenter.add(new JLabel("Fecha Fin (dd/MM/yyyy)"));
        fechaFin = new DateChooserCombo();
        panelCenter.add(fechaFin);
        panelCenter.add(new JLabel("")); // Espacio vacío

        panelCenter.add(new JLabel("Fecha Consulta (dd/MM/yyyy)"));
        fechaConsulta = new DateChooserCombo();
        panelCenter.add(fechaConsulta);
        JButton btnExtremos = new JButton("Consultar Extremos");
        panelCenter.add(btnExtremos);

        // Panel inferior (resultados)
     
        add(panelTop, BorderLayout.NORTH);
        add(panelCenter, BorderLayout.WEST);

        txtResultados = new JTextArea(8, 50);
        JScrollPane scroll = new JScrollPane(txtResultados);    
        add(scroll, BorderLayout.CENTER);

        JPanel panelGrafica = new JPanel();
        add(panelGrafica, BorderLayout.EAST);
    }

}
