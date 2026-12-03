package pe.edu.udh.estudiopomodoro.model;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import java.util.HashMap;
import java.util.Map;
import pe.edu.udh.estudiopomodoro.model.negocio.Fechas;
import pe.edu.udh.estudiopomodoro.model.negocio.ReglasEstudio;

public class Migraciones {
    public static final Migration DE_1_A_2 = new Migration(1, 2) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE ambitos RENAME TO ambitos_anteriores");
            db.execSQL("ALTER TABLE sesiones RENAME TO sesiones_anteriores");
            for (String sql : EsquemaSql.TABLAS) db.execSQL(sql);
            db.execSQL("INSERT INTO ambitos(id,nombre,claveNombre,tipo,descripcion,activo) SELECT id,nombre,claveNombre,tipo,descripcion,activo FROM ambitos_anteriores");
            db.execSQL("INSERT INTO configuracion VALUES(1,25,5,15,4,0,1,1)");
            try (Cursor c = db.query("SELECT id,metaSemanal FROM ambitos_anteriores WHERE metaSemanal>0")) {
                while(c.moveToNext()) db.execSQL("INSERT INTO metas(ambitoId,semana,minutos) VALUES(?,?,?)",
                        new Object[]{c.getLong(0),Fechas.semanaActual(),c.getInt(1)});
            }
            Map<String,Long> tareas = new HashMap<>();
            int completas = 0;
            try (Cursor c = db.query("SELECT * FROM sesiones_anteriores ORDER BY id")) {
                while(c.moveToNext()) {
                    long ambito = numero(c,"ambitoId");
                    String titulo = ReglasEstudio.limpiar(texto(c,"tarea"));
                    if (titulo.isEmpty()) titulo = "Tarea importada";
                    String clave = ReglasEstudio.clave(titulo), llave = ambito + ":" + clave;
                    if (!tareas.containsKey(llave)) {
                        ContentValues t = new ContentValues(); t.put("ambitoId",ambito);t.put("titulo",titulo);
                        t.put("claveTitulo",clave);t.put("descripcion","");t.put("completada",0);
                        tareas.put(llave,db.insert("tareas",SQLiteDatabase.CONFLICT_ABORT,t));
                    }
                    int minutos = (int)numero(c,"duracion");
                    long objetivo = minutos*60000L, restante = numero(c,"restanteMs");
                    boolean completa = numero(c,"minutosRealizados")>0 || texto(c,"estado").equals("Completada");
                    String estado = completa ? "Completada" : texto(c,"estado");
                    if (estado.equals("En curso")) estado = "Pausada";
                    long efectivo = completa ? numero(c,"minutosRealizados")*60000L :
                            estado.equals("Pausada") ? Math.max(0,objetivo-restante) : 0;
                    long cierre = numero(c,"completadaEn"), plan = numero(c,"inicioProgramado");
                    long inicio = estado.equals("Planificada") ? 0 : cierre>0 ? Math.max(0,cierre-objetivo) : plan;
                    boolean enDescanso = completa && texto(c,"fase").equals("Descanso");
                    ContentValues s = new ContentValues();
                    s.put("id",numero(c,"id"));s.put("ambitoId",ambito);s.put("tareaId",tareas.get(llave));
                    s.put("inicioProgramado",plan);s.put("inicioReal",inicio);s.put("cierreReal",cierre);
                    s.put("trabajoMin",minutos);s.put("cortoMin",5);s.put("largoMin",15);s.put("cadaLargo",4);
                    s.put("usarDescanso",numero(c,"descanso"));s.put("estado",estado);
                    s.put("fase",enDescanso ? "Descanso corto" : "Estudio");
                    s.put("estadoDescanso",enDescanso ? restante>0 ? "Pausado" : "Finalizado" : "No aplica");
                    s.put("restanteMs",restante);s.put("efectivoMs",efectivo);s.put("segundosEfectivos",efectivo/1000);s.put("ultimoTickElapsed",0);
                    db.insert("sesiones",SQLiteDatabase.CONFLICT_ABORT,s);
                    if (completa) completas++;
                }
            }
            db.execSQL("UPDATE configuracion SET ciclosCompletados=? WHERE id=1",new Object[]{completas});
            db.execSQL("DROP TABLE sesiones_anteriores");db.execSQL("DROP TABLE ambitos_anteriores");
            for (String sql : EsquemaSql.INDICES) db.execSQL(sql);
        }
    };
    private static long numero(Cursor c,String nombre) { return c.getLong(c.getColumnIndexOrThrow(nombre)); }
    private static String texto(Cursor c,String nombre) { return c.getString(c.getColumnIndexOrThrow(nombre)); }
}
