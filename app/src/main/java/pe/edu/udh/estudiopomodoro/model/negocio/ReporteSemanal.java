package pe.edu.udh.estudiopomodoro.model.negocio;

import java.time.*;
import java.util.*;
import pe.edu.udh.estudiopomodoro.model.*;

public class ReporteSemanal {
    public static class FilaAmbito {
        public long id, efectivoMs;
        public String nombre;
        public int metaMin;
        public double porcentaje() { return metaMin == 0 ? 0 : efectivoMs * 100.0 / (metaMin * 60000.0); }
    }
    public static class FilaTarea {
        public long id, efectivoMs;
        public String nombre, ambito;
    }
    public final String semana;
    public long efectivoMs;
    public int completadas, canceladas;
    public final long[] diarioMs = new long[7];
    public final List<FilaAmbito> ambitos = new ArrayList<>();
    public final List<FilaTarea> tareas = new ArrayList<>();
    public ReporteSemanal(String semana, List<Ambito> listaAmbitos, List<TareaDetalle> listaTareas,
                           List<Sesion> sesiones, List<MetaSemanal> metas, long filtro) {
        this.semana = semana;
        Map<Long,FilaAmbito> porAmbito = new LinkedHashMap<>();
        Map<Long,FilaTarea> porTarea = new LinkedHashMap<>();
        for (Ambito a : listaAmbitos) if (filtro == 0 || filtro == a.id) {
            FilaAmbito f = new FilaAmbito(); f.id = a.id; f.nombre = a.nombre;
            porAmbito.put(a.id, f); ambitos.add(f);
        }
        for (MetaSemanal m : metas) if (porAmbito.containsKey(m.ambitoId)) porAmbito.get(m.ambitoId).metaMin = m.minutos;
        for (TareaDetalle t : listaTareas) if (porAmbito.containsKey(t.tarea.ambitoId)) {
            FilaTarea f = new FilaTarea(); f.id = t.tarea.id; f.nombre = t.tarea.titulo; f.ambito = t.nombreAmbito;
            porTarea.put(f.id,f); tareas.add(f);
        }
        long desde = Fechas.inicioSemana(semana), hasta = Fechas.finSemana(semana);
        for (Sesion s : sesiones) {
            if (s.inicioReal < desde || s.inicioReal >= hasta || !porAmbito.containsKey(s.ambitoId)) continue;
            if (!ReglasEstudio.COMPLETADA.equals(s.estado) && !ReglasEstudio.CANCELADA.equals(s.estado)) continue;
            efectivoMs += s.efectivoMs;
            porAmbito.get(s.ambitoId).efectivoMs += s.efectivoMs;
            if (porTarea.containsKey(s.tareaId)) porTarea.get(s.tareaId).efectivoMs += s.efectivoMs;
            if (ReglasEstudio.COMPLETADA.equals(s.estado)) completadas++; else canceladas++;
            int dia = Instant.ofEpochMilli(s.inicioReal).atZone(ZoneId.systemDefault()).getDayOfWeek().getValue()-1;
            diarioMs[dia] += s.efectivoMs;
        }
    }
}
