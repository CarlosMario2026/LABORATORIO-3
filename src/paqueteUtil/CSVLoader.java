package paqueteUtil;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import modelo.ControlTemperatura;

public class CSVLoader {

    public static List<ControlTemperatura> cargar(String ruta) throws IOException {

        BufferedReader br = new BufferedReader(new FileReader(ruta));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return br.lines()
                .skip(1) // saltar encabezado
                .map(linea -> linea.split(","))
                .map(datos -> new ControlTemperatura(
                        datos[0],
                        LocalDate.parse(datos[1], formatter),
                        Double.parseDouble(datos[2])))
                .collect(Collectors.toList());
    }
}
