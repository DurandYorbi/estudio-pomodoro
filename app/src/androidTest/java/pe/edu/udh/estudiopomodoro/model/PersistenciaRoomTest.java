package pe.edu.udh.estudiopomodoro.model;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteConstraintException;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.Assert.*;
import pe.edu.udh.estudiopomodoro.model.negocio.*;

@RunWith(AndroidJUnit4.class)
public class PersistenciaRoomTest {
    private Context context;
    private AppDatabase db;
    private String nombre;
    @Before public void abrir(){
        context=ApplicationProvider.getApplicationContext();nombre="prueba_"+UUID.randomUUID()+".db";
        db=Room.databaseBuilder(context,AppDatabase.class,nombre).addMigrations(Migraciones.DE_1_A_2).build();
    }
    @After public void cerrar(){if(db!=null)db.close();context.deleteDatabase(nombre);}
    private Ambito ambito(){Ambito a=new Ambito();a.nombre="Redes";a.claveNombre="redes";a.id=db.ambitoDao().insertar(a);return a;}
    private Tarea tarea(Ambito a){Tarea t=new Tarea();t.ambitoId=a.id;t.titulo="Subredes";t.claveTitulo="subredes";t.id=db.tareaDao().insertar(t);return t;}
    private Sesion sesion(Tarea t){Sesion s=new Sesion();s.ambitoId=t.ambitoId;s.tareaId=t.id;s.inicioProgramado=System.currentTimeMillis()+600000;s.id=db.sesionDao().insertar(s);return s;}
    @Test public void crudCompletoConRelaciones(){
        Ambito a=ambito();Tarea t=tarea(a);Sesion s=sesion(t);
        assertEquals("Subredes",db.sesionDao().detalle(s.id).tituloTarea);
        t.titulo="IPv4";db.tareaDao().actualizar(t);assertEquals("IPv4",db.sesionDao().detalle(s.id).tituloTarea);
        s.estado="Cancelada";s.efectivoMs=600000;s.segundosEfectivos=600;db.sesionDao().actualizar(s);
        assertEquals(600,db.sesionDao().buscar(s.id).segundosEfectivos);
        db.sesionDao().eliminar(s);db.tareaDao().eliminar(t);db.ambitoDao().eliminar(a);
        assertTrue(db.ambitoDao().listar().isEmpty());assertEquals(0,db.sesionDao().contar());
    }
    @Test public void datosSeConservanAlCerrarYReabrirLaBase(){
        Ambito a=ambito();Tarea t=tarea(a);Sesion s=sesion(t);s.estado="Pausada";s.efectivoMs=123456;s.segundosEfectivos=123;db.sesionDao().actualizar(s);
        db.close();db=Room.databaseBuilder(context,AppDatabase.class,nombre).build();
        assertEquals("Redes",db.ambitoDao().buscar(a.id).nombre);assertEquals(123456,db.sesionDao().buscar(s.id).efectivoMs);
    }
    @Test public void claveUnicaProtegeAmbitosDuplicados(){ambito();Ambito otro=new Ambito();otro.nombre="REDES";otro.claveNombre="redes";assertThrows(SQLiteConstraintException.class,()->db.ambitoDao().insertar(otro));}
    @Test public void metaEsUnicaPorAmbitoYSemana(){
        Ambito a=ambito();MetaSemanal m=new MetaSemanal();m.ambitoId=a.id;m.semana=Fechas.semanaActual();m.minutos=120;db.metaDao().insertar(m);
        assertThrows(SQLiteConstraintException.class,()->db.metaDao().insertar(m));
    }
    @Test public void relacionImpideEliminarAmbitoConTareas(){Ambito a=ambito();tarea(a);assertThrows(SQLiteConstraintException.class,()->db.ambitoDao().eliminar(a));assertNotNull(db.ambitoDao().buscar(a.id));}
    @Test public void sesionNoPuedeReferirUnaTareaInexistente(){Ambito a=ambito();Sesion s=new Sesion();s.ambitoId=a.id;s.tareaId=999;assertThrows(SQLiteConstraintException.class,()->db.sesionDao().insertar(s));}
    @Test public void consultaReporteUsaInicioRealYNoFechaDeCierre(){
        Ambito a=ambito();Tarea t=tarea(a);Sesion s=sesion(t);String semana="2026-11-30";
        s.inicioReal=Fechas.finSemana(semana)-60000;s.cierreReal=Fechas.finSemana(semana)+60000;s.estado="Cancelada";s.efectivoMs=120000;db.sesionDao().actualizar(s);
        assertEquals(1,db.sesionDao().paraReporte(Fechas.inicioSemana(semana),Fechas.finSemana(semana)).size());
    }
    @Test public void configuracionYMetasSeActualizanSinDuplicar(){
        Configuracion c=new Configuracion();db.configuracionDao().guardar(c);c.trabajoMin=40;db.configuracionDao().guardar(c);assertEquals(40,db.configuracionDao().obtener().trabajoMin);
        Ambito a=ambito();MetaSemanal m=new MetaSemanal();m.ambitoId=a.id;m.semana=Fechas.semanaActual();m.minutos=120;m.id=db.metaDao().insertar(m);m.minutos=150;db.metaDao().actualizar(m);
        assertEquals(1,db.metaDao().listar(m.semana).size());assertEquals(150,db.metaDao().buscar(m.id).minutos);
    }
    @Test public void migracionDesdeHito3ConservaRegistrosYTiempoPausado()throws Exception{
        db.close();context.deleteDatabase(nombre);
        SQLiteDatabase anterior=SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(nombre),null);
        String json;
        try(InputStream i=InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("esquema_v1.json")){java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=i.read(buf))!=-1)out.write(buf,0,n);json=new String(out.toByteArray(),StandardCharsets.UTF_8);}
        JSONArray entidades=new JSONObject(json).getJSONObject("database").getJSONArray("entities");
        for(int n=0;n<entidades.length();n++){
            JSONObject e=entidades.getJSONObject(n);String tabla=e.getString("tableName");anterior.execSQL(e.getString("createSql").replace("${TABLE_NAME}",tabla));
            JSONArray indices=e.getJSONArray("indices");for(int k=0;k<indices.length();k++)anterior.execSQL(indices.getJSONObject(k).getString("createSql").replace("${TABLE_NAME}",tabla));
        }
        anterior.execSQL("INSERT INTO ambitos VALUES(7,'Redes','redes','Asignatura','Subredes',120,1)");
        anterior.execSQL("INSERT INTO sesiones VALUES(10,7,'Practicar IP','18/11/2026','16:00',1795035600000,25,1,'Pausada','Estudio',600000,0,0,0)");
        anterior.execSQL("INSERT INTO sesiones VALUES(11,7,'Practicar IP','19/11/2026','16:00',1795122000000,25,1,'Completada','Descanso',0,0,25,1795123500000)");
        anterior.setVersion(1);anterior.close();
        db=Room.databaseBuilder(context,AppDatabase.class,nombre).addMigrations(Migraciones.DE_1_A_2).build();
        assertEquals("Redes",db.ambitoDao().buscar(7).nombre);assertEquals(2,db.sesionDao().contar());
        assertEquals(1,db.tareaDao().listar(7).size());assertEquals(900,db.sesionDao().buscar(10).segundosEfectivos);
        assertEquals("Pausada",db.sesionDao().buscar(10).estado);assertEquals("Completada",db.sesionDao().buscar(11).estado);
        assertEquals(120,db.metaDao().buscarDeSemana(7,Fechas.semanaActual()).minutos);
    }
}
