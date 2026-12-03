package pe.edu.udh.estudiopomodoro.model.negocio;

import java.time.LocalDate;
import java.util.Locale;
import pe.edu.udh.estudiopomodoro.model.*;

public class ReglasEstudio {
    public static final String PLANIFICADA = "Planificada", EN_CURSO = "En curso", PAUSADA = "Pausada";
    public static final String COMPLETADA = "Completada", CANCELADA = "Cancelada", ESTUDIO = "Estudio";
    public static String limpiar(String valor) { return valor == null ? "" : valor.trim().replaceAll("\\s+", " "); }
    public static String clave(String valor) { return limpiar(valor).toLowerCase(Locale.ROOT); }
    public static void validarAmbito(Ambito a) {
        if (limpiar(a.nombre).isEmpty() || a.nombre.length() > 60 || a.descripcion.length() > 500) throw new ReglaException("campos");
        if (!a.tipo.equals("Asignatura") && !a.tipo.equals("Proyecto")) throw new ReglaException("tipo");
    }
    public static void validarTarea(Tarea t, Ambito a) {
        if (limpiar(t.titulo).isEmpty() || t.titulo.length() > 100 || t.descripcion.length() > 1000) throw new ReglaException("campos");
        if (a == null) throw new ReglaException("ambito");
        if (!a.activo) throw new ReglaException("inactivo");
    }
    public static void validarConfiguracion(Configuracion c) {
        if (c.trabajoMin < 1 || c.trabajoMin > 180 || c.cortoMin < 1 || c.cortoMin > 60 ||
                c.largoMin < c.cortoMin || c.largoMin > 120 || c.cadaLargo < 1 || c.cadaLargo > 12) throw new ReglaException("configuracion");
    }
    public static void validarMeta(MetaSemanal m, LocalDate hoy) {
        try {
            LocalDate semana = LocalDate.parse(m.semana);
            if (!Fechas.lunes(semana).equals(semana)) throw new ReglaException("semana");
            if (semana.isBefore(Fechas.lunes(hoy))) throw new ReglaException("semana_pasada");
        } catch (java.time.format.DateTimeParseException e) { throw new ReglaException("semana"); }
        if (m.minutos < 1 || m.minutos > 10080) throw new ReglaException("meta");
    }
    public static void validarSesion(Sesion s, Tarea t, Ambito a, long ahora) {
        if (t == null || s.tareaId != t.id || t.ambitoId != s.ambitoId) throw new ReglaException("tarea");
        if (t.completada) throw new ReglaException("tarea_completada");
        if (a == null || !a.activo) throw new ReglaException("inactivo");
        if (s.inicioProgramado < ahora) throw new ReglaException("fecha_pasada");
        if (s.trabajoMin < 1 || s.trabajoMin > 180) throw new ReglaException("configuracion");
    }
    public static boolean seCruzan(Sesion a, Sesion b) {
        long finA = a.inicioProgramado + (a.trabajoMin + (a.usarDescanso ? a.largoMin : 0)) * 60000L;
        long finB = b.inicioProgramado + (b.trabajoMin + (b.usarDescanso ? b.largoMin : 0)) * 60000L;
        return a.inicioProgramado < finB && b.inicioProgramado < finA;
    }
    public static boolean ocupada(Sesion s) { return EN_CURSO.equals(s.estado) || PAUSADA.equals(s.estado) || "En curso".equals(s.estadoDescanso) || "Pausado".equals(s.estadoDescanso); }
}
