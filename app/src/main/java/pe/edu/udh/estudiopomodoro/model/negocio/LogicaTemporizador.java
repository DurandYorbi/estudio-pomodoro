package pe.edu.udh.estudiopomodoro.model.negocio;

import pe.edu.udh.estudiopomodoro.model.Sesion;

public class LogicaTemporizador {
    public static boolean corriendo(Sesion s) { return ReglasEstudio.EN_CURSO.equals(s.estado) || "En curso".equals(s.estadoDescanso); }
    public static void iniciar(Sesion s, long elapsed, long fecha) {
        if (!ReglasEstudio.PLANIFICADA.equals(s.estado) && !ReglasEstudio.PAUSADA.equals(s.estado)) throw new ReglaException("estado");
        if (ReglasEstudio.PLANIFICADA.equals(s.estado)) {
            s.inicioReal = fecha; s.restanteMs = s.trabajoMin * 60000L; s.efectivoMs = 0; s.fase = "Estudio";
        }
        s.estado = ReglasEstudio.EN_CURSO; s.ultimoTickElapsed = elapsed;
    }
    public static boolean tick(Sesion s, long elapsed, long fecha, int ciclosCompletados) {
        if (!corriendo(s)) return false;
        if (elapsed < s.ultimoTickElapsed) { recuperar(s); return false; }
        long delta = elapsed - s.ultimoTickElapsed;
        long consumido = Math.min(delta, s.restanteMs);
        s.restanteMs -= consumido; s.ultimoTickElapsed = elapsed;
        if (ReglasEstudio.EN_CURSO.equals(s.estado)) {
            s.efectivoMs += consumido; s.segundosEfectivos = s.efectivoMs / 1000;
            if (s.restanteMs == 0) {
                s.estado = ReglasEstudio.COMPLETADA; s.cierreReal = fecha - (delta - consumido);
                if (s.usarDescanso) {
                    boolean largo = (ciclosCompletados + 1) % s.cadaLargo == 0;
                    s.fase = largo ? "Descanso largo" : "Descanso corto";
                    s.restanteMs = (largo ? s.largoMin : s.cortoMin) * 60000L;
                    s.estadoDescanso = "Pendiente";
                } else { s.estadoDescanso = "No aplica"; }
                return true;
            }
        } else if (s.restanteMs == 0) { s.estadoDescanso = "Finalizado"; }
        return false;
    }
    public static void pausar(Sesion s) {
        if (ReglasEstudio.EN_CURSO.equals(s.estado)) s.estado = ReglasEstudio.PAUSADA;
        else if ("En curso".equals(s.estadoDescanso)) s.estadoDescanso = "Pausado";
        else throw new ReglaException("estado");
        s.ultimoTickElapsed = 0;
    }
    public static void descansar(Sesion s, long elapsed) {
        if (!ReglasEstudio.COMPLETADA.equals(s.estado) || (!"Pendiente".equals(s.estadoDescanso) && !"Pausado".equals(s.estadoDescanso))) throw new ReglaException("estado");
        s.estadoDescanso = "En curso"; s.ultimoTickElapsed = elapsed;
    }
    public static void cancelar(Sesion s, long fecha) {
        if (ReglasEstudio.COMPLETADA.equals(s.estado)) {
            if ("En curso".equals(s.estadoDescanso) || "Pausado".equals(s.estadoDescanso) || "Pendiente".equals(s.estadoDescanso)) {
                s.estadoDescanso = "Omitido"; s.restanteMs = 0; s.ultimoTickElapsed = 0; return;
            }
            throw new ReglaException("estado");
        }
        if (ReglasEstudio.CANCELADA.equals(s.estado)) throw new ReglaException("estado");
        s.estado = ReglasEstudio.CANCELADA; s.cierreReal = fecha; s.restanteMs = 0;
        s.ultimoTickElapsed = 0; s.segundosEfectivos = s.efectivoMs / 1000;
    }
    public static void recuperar(Sesion s) {
        if (ReglasEstudio.EN_CURSO.equals(s.estado)) s.estado = ReglasEstudio.PAUSADA;
        if ("En curso".equals(s.estadoDescanso)) s.estadoDescanso = "Pausado";
        s.ultimoTickElapsed = 0;
    }
    public static long restanteVisible(Sesion s, long elapsed) {
        return Math.max(0, s.restanteMs - (corriendo(s) ? Math.max(0, elapsed - s.ultimoTickElapsed) : 0));
    }
}
