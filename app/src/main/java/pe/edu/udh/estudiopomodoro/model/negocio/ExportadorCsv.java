package pe.edu.udh.estudiopomodoro.model.negocio;

import java.util.Locale;

public class ExportadorCsv {
    private static String celda(String texto) {
        if (texto.matches("^[=+@-].*")) texto = "'" + texto;
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }
    public static String crear(ReporteSemanal r) {
        StringBuilder s = new StringBuilder("\ufeffSemana;Ámbito;Minutos efectivos;Meta semanal;Cumplimiento (%)\n");
        for (ReporteSemanal.FilaAmbito f : r.ambitos) {
            s.append(celda(r.semana)).append(';').append(celda(f.nombre)).append(';')
                    .append(String.format(Locale.ROOT,"%.2f",f.efectivoMs/60000.0)).append(';')
                    .append(f.metaMin == 0 ? "" : f.metaMin).append(';')
                    .append(f.metaMin == 0 ? "" : String.format(Locale.ROOT,"%.2f",f.porcentaje())).append('\n');
        }
        s.append("\nTarea;Ámbito;Minutos efectivos\n");
        for (ReporteSemanal.FilaTarea f : r.tareas) s.append(celda(f.nombre)).append(';').append(celda(f.ambito)).append(';')
                .append(String.format(Locale.ROOT,"%.2f",f.efectivoMs/60000.0)).append('\n');
        return s.toString();
    }
}
