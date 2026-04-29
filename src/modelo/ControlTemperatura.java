package modelo;

import java.time.LocalDate;

public class ControlTemperatura {
    private String ciudad;
    private LocalDate fecha;
    private double temperatura;
    
    public ControlTemperatura(String ciudad, LocalDate fecha, double temperatura) {
        this.ciudad = ciudad;
        this.fecha = fecha;
        this.temperatura = temperatura;
    }

    public String getCiudad() {
        return ciudad;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public double getTemperatura() {
        return temperatura;
    }

}
