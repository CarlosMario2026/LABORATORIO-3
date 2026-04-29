package servicios;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import modelo.ControlTemperatura;

public class TemperaturaServicios {

        // 🔹 Promedio por ciudad en rango de fechas
    public static Map<String, Double> promedioPorCiudad(List<ControlTemperatura> datos,
                                                         LocalDate inicio,
                                                         LocalDate fin) {

        return datos.stream()
                .filter(d -> !d.getFecha().isBefore(inicio) && !d.getFecha().isAfter(fin))
                .collect(Collectors.groupingBy(
                        ControlTemperatura::getCiudad,
                        Collectors.averagingDouble(ControlTemperatura::getTemperatura)
                ));
    }

    // 🔹 Ciudad más caliente en una fecha
    public static ControlTemperatura ciudadMasCaliente(List<ControlTemperatura> datos,
                                                        LocalDate fecha) {

        return datos.stream()
                .filter(d -> d.getFecha().equals(fecha))
                .max((a, b) -> Double.compare(a.getTemperatura(), b.getTemperatura()))
                .orElse(null);
    }

    // 🔹 Ciudad más fría en una fecha
    public static ControlTemperatura ciudadMasFria(List<ControlTemperatura> datos,
                                                   LocalDate fecha) {

        return datos.stream()
                .filter(d -> d.getFecha().equals(fecha))
                .min((a, b) -> Double.compare(a.getTemperatura(), b.getTemperatura()))
                .orElse(null);
    }
}
