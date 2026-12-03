package pe.edu.udh.estudiopomodoro.model.negocio;

import java.time.*;
import java.time.format.*;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;

public class Fechas {
    public static LocalDate lunes(LocalDate dia) { return dia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)); }
    public static String semanaActual() { return lunes(LocalDate.now()).toString(); }
    public static long inicioSemana(String semana) { return LocalDate.parse(semana).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(); }
    public static long finSemana(String semana) { return LocalDate.parse(semana).plusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(); }
    public static String semanaDe(long fecha) { return lunes(Instant.ofEpochMilli(fecha).atZone(ZoneId.systemDefault()).toLocalDate()).toString(); }
    public static String fecha(long valor) { return Instant.ofEpochMilli(valor).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ROOT)); }
    public static String hora(long valor) { return Instant.ofEpochMilli(valor).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)); }
    public static String rango(String semana) {
        LocalDate inicio = LocalDate.parse(semana);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ROOT);
        return inicio.format(f) + " - " + inicio.plusDays(6).format(f);
    }
    public static long combinar(String fecha, String hora) {
        try {
            LocalDate dia = LocalDate.parse(fecha, DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT));
            LocalTime tiempo = LocalTime.parse(hora, DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT));
            return dia.atTime(tiempo).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        } catch (DateTimeException e) { throw new ReglaException("fecha_hora"); }
    }
}
