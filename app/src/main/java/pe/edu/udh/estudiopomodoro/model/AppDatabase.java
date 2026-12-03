package pe.edu.udh.estudiopomodoro.model;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Ambito.class,Tarea.class,MetaSemanal.class,Configuracion.class,Sesion.class}, version=2, exportSchema=true)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instancia;
    public abstract AmbitoDao ambitoDao();
    public abstract TareaDao tareaDao();
    public abstract MetaDao metaDao();
    public abstract ConfiguracionDao configuracionDao();
    public abstract SesionDao sesionDao();
    public static AppDatabase getInstance(Context contexto) {
        if (instancia == null) synchronized(AppDatabase.class) {
            if (instancia == null) instancia = Room.databaseBuilder(contexto.getApplicationContext(),
                    AppDatabase.class,"estudio_pomodoro.db").addMigrations(Migraciones.DE_1_A_2).build();
        }
        return instancia;
    }
}
