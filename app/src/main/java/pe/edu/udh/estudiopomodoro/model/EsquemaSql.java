package pe.edu.udh.estudiopomodoro.model;

public class EsquemaSql {
    public static final String[] TABLAS = {"CREATE TABLE IF NOT EXISTS ambitos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, claveNombre TEXT NOT NULL, tipo TEXT NOT NULL, descripcion TEXT NOT NULL, activo INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS tareas (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, ambitoId INTEGER NOT NULL, titulo TEXT NOT NULL, claveTitulo TEXT NOT NULL, descripcion TEXT NOT NULL, completada INTEGER NOT NULL, FOREIGN KEY(ambitoId) REFERENCES ambitos(id) ON UPDATE NO ACTION ON DELETE RESTRICT)",
        "CREATE TABLE IF NOT EXISTS metas (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, ambitoId INTEGER NOT NULL, semana TEXT NOT NULL, minutos INTEGER NOT NULL, FOREIGN KEY(ambitoId) REFERENCES ambitos(id) ON UPDATE NO ACTION ON DELETE RESTRICT)",
        "CREATE TABLE IF NOT EXISTS configuracion (id INTEGER NOT NULL PRIMARY KEY, trabajoMin INTEGER NOT NULL, cortoMin INTEGER NOT NULL, largoMin INTEGER NOT NULL, cadaLargo INTEGER NOT NULL, ciclosCompletados INTEGER NOT NULL, sonido INTEGER NOT NULL, vibracion INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS sesiones (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, ambitoId INTEGER NOT NULL, tareaId INTEGER NOT NULL, inicioProgramado INTEGER NOT NULL, inicioReal INTEGER NOT NULL, cierreReal INTEGER NOT NULL, trabajoMin INTEGER NOT NULL, cortoMin INTEGER NOT NULL, largoMin INTEGER NOT NULL, cadaLargo INTEGER NOT NULL, usarDescanso INTEGER NOT NULL, estado TEXT NOT NULL, fase TEXT NOT NULL, estadoDescanso TEXT NOT NULL, restanteMs INTEGER NOT NULL, efectivoMs INTEGER NOT NULL, segundosEfectivos INTEGER NOT NULL, ultimoTickElapsed INTEGER NOT NULL, FOREIGN KEY(ambitoId) REFERENCES ambitos(id) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(tareaId) REFERENCES tareas(id) ON UPDATE NO ACTION ON DELETE RESTRICT)"};
    public static final String[] INDICES = {"CREATE UNIQUE INDEX IF NOT EXISTS index_ambitos_claveNombre ON ambitos (claveNombre)",
        "CREATE INDEX IF NOT EXISTS index_tareas_ambitoId ON tareas (ambitoId)",
        "CREATE UNIQUE INDEX IF NOT EXISTS index_tareas_ambitoId_claveTitulo ON tareas (ambitoId, claveTitulo)",
        "CREATE INDEX IF NOT EXISTS index_metas_ambitoId ON metas (ambitoId)",
        "CREATE UNIQUE INDEX IF NOT EXISTS index_metas_ambitoId_semana ON metas (ambitoId, semana)",
        "CREATE INDEX IF NOT EXISTS index_sesiones_ambitoId ON sesiones (ambitoId)",
        "CREATE INDEX IF NOT EXISTS index_sesiones_tareaId ON sesiones (tareaId)",
        "CREATE INDEX IF NOT EXISTS index_sesiones_inicioProgramado ON sesiones (inicioProgramado)",
        "CREATE INDEX IF NOT EXISTS index_sesiones_inicioReal ON sesiones (inicioReal)"};
}
