package pe.edu.udh.estudiopomodoro.controller;

import android.app.Activity;
import android.content.*;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;
import androidx.test.core.app.*;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.*;
import org.junit.*;
import org.junit.runner.RunWith;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.*;
import pe.edu.udh.estudiopomodoro.model.negocio.*;

@RunWith(AndroidJUnit4.class)
public class FlujoCompletoTest {
    private Repositorio repo;
    private Context contexto;
    private <T>T dato(Callable<T> accion)throws Exception{return repo.io.submit(accion).get(30,TimeUnit.SECONDS);}
    private Activity actual(){AtomicReference<Activity> a=new AtomicReference<>();InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{for(Activity v:ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED))a.set(v);});return a.get();}
    private void esperarPantalla(Class<?> clase)throws Exception{long fin=System.currentTimeMillis()+30000;while(System.currentTimeMillis()<fin){Activity a=actual();if(a!=null&&clase.isInstance(a))return;Thread.sleep(200);}fail("No abrió "+clase.getSimpleName());}
    private void click(int id)throws Exception{long fin=System.currentTimeMillis()+30000;while(System.currentTimeMillis()<fin){Activity a=actual();if(a!=null){AtomicReference<Boolean> ok=new AtomicReference<>(false);InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{View v=a.findViewById(id);if(v!=null&&v.isEnabled()){v.requestRectangleOnScreen(new android.graphics.Rect(0,0,v.getWidth(),v.getHeight()),true);android.graphics.Rect area=new android.graphics.Rect();if(v.isShown()&&v.getGlobalVisibleRect(area)){v.performClick();ok.set(true);}}});if(ok.get()){Thread.sleep(250);return;}}Thread.sleep(200);}fail("No se pudo pulsar "+id);}
    private void comprobarTeclado(int id)throws Exception{
        esperarLibre();Activity a=actual();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{EditText e=a.findViewById(id);e.requestFocus();e.requestRectangleOnScreen(new android.graphics.Rect(0,0,e.getWidth(),e.getHeight()),true);((android.view.inputmethod.InputMethodManager)a.getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(e,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);});
        Thread.sleep(800);InstrumentationRegistry.getInstrumentation().sendStringSync("Texto");
        InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{EditText e=a.findViewById(id);assertEquals("Texto",e.getText().toString());e.setText("");((android.view.inputmethod.InputMethodManager)a.getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(e.getWindowToken(),0);});
    }
    private void assertVacio(int id)throws Exception{esperarLibre();Activity a=actual();InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{EditText e=a.findViewById(id);assertEquals("",e.getText().toString());assertTrue(e.getHint()==null||e.getHint().length()==0);});}
    private void escribir(int id,String texto)throws Exception{esperarLibre();Activity a=actual();assertNotNull(a);InstrumentationRegistry.getInstrumentation().runOnMainSync(()->((EditText)a.findViewById(id)).setText(texto));}
    private void esperarLibre()throws Exception{long fin=System.currentTimeMillis()+30000;while(System.currentTimeMillis()<fin){Activity a=actual();AtomicReference<Boolean> libre=new AtomicReference<>(false);if(a!=null)InstrumentationRegistry.getInstrumentation().runOnMainSync(()->libre.set(!(a instanceof BaseActivity)||!((BaseActivity)a).trabajando));if(libre.get())return;Thread.sleep(100);}fail("La pantalla no terminó de cargar");}
    private void seleccionar(int id,String texto)throws Exception{long fin=System.currentTimeMillis()+30000;while(System.currentTimeMillis()<fin){Activity a=actual();AtomicReference<Boolean> ok=new AtomicReference<>(false);if(a!=null)InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{Spinner s=a.findViewById(id);if(s!=null&&s.getAdapter()!=null)for(int i=0;i<s.getAdapter().getCount();i++)if(s.getAdapter().getItem(i).toString().contains(texto)){s.setSelection(i);ok.set(true);break;}});if(ok.get())return;Thread.sleep(200);}fail("Opción no encontrada: "+texto);}
    private void inicio()throws Exception{Activity a=actual();InstrumentationRegistry.getInstrumentation().runOnMainSync(()->a.startActivity(new Intent(a,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)));esperarPantalla(MainActivity.class);}
    private void abrirTimer(long id)throws Exception{Activity a=actual();InstrumentationRegistry.getInstrumentation().runOnMainSync(()->a.startActivity(new Intent(a,TemporizadorActivity.class).putExtra("id",id)));esperarPantalla(TemporizadorActivity.class);}
    private void capturar(String nombre)throws Exception{esperarLibre();Thread.sleep(300);File dir=new File(contexto.getFilesDir(),"pruebas");assertTrue(dir.exists()||dir.mkdirs());Bitmap b=InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();assertNotNull(b);try(OutputStream o=new FileOutputStream(new File(dir,nombre+".png"))){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,o));}b.recycle();}
    private boolean pulsarTexto(AccessibilityNodeInfo n,String texto){if(n==null)return false;CharSequence t=n.getText();if(t!=null&&t.toString().equalsIgnoreCase(texto)&&n.isClickable())return n.performAction(AccessibilityNodeInfo.ACTION_CLICK);for(int i=0;i<n.getChildCount();i++)if(pulsarTexto(n.getChild(i),texto))return true;return false;}
    private void confirmar()throws Exception{long fin=System.currentTimeMillis()+10000;while(System.currentTimeMillis()<fin){if(pulsarTexto(InstrumentationRegistry.getInstrumentation().getUiAutomation().getRootInActiveWindow(),"Sí"))return;Thread.sleep(200);}fail("No se encontró la confirmación");}
    private long planificar(long momento)throws Exception{inicio();click(R.id.btnPlanificarSesion);esperarPantalla(PlanificarSesionActivity.class);seleccionar(R.id.spTarea,"Prueba UI tarea");escribir(R.id.etFecha,Fechas.fecha(momento));escribir(R.id.etHora,Fechas.hora(momento));click(R.id.btnGuardarSesion);esperarPantalla(MainActivity.class);return dato(()->repo.sesiones(0,0,0).stream().mapToLong(d->d.sesion.id).max().orElseThrow(IllegalStateException::new));}
    private void estado(long id,String esperado)throws Exception{long fin=System.currentTimeMillis()+30000;while(System.currentTimeMillis()<fin){if(dato(()->repo.detalle(id).sesion.estado).equals(esperado))return;Thread.sleep(200);}fail("Estado no alcanzado: "+esperado);}
    @Test public void recorrerModulosGuardarTiempoYCompletarPomodoroEnSegundoPlano()throws Exception{
        contexto=ApplicationProvider.getApplicationContext();repo=Repositorio.getInstance(contexto);
        Assume.assumeTrue("Ejecutar esta prueba en una instalación de pruebas vacía",dato(()->repo.ambitos().isEmpty()));
        Configuracion original=dato(()->repo.configuracion());
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            esperarPantalla(MainActivity.class);capturar("01_inicio");
            click(R.id.nav_tareas);esperarPantalla(TareasActivity.class);click(R.id.btnAmbitos);esperarPantalla(AmbitosActivity.class);click(R.id.btnNuevoAmbito);esperarPantalla(RegistroAmbitoActivity.class);
            assertVacio(R.id.etNombre);assertVacio(R.id.etDescripcion);comprobarTeclado(R.id.etNombre);escribir(R.id.etNombre,"Prueba UI ámbito");seleccionar(R.id.spTipo,"Asignatura");escribir(R.id.etDescripcion,"Registro de prueba instrumentada");click(R.id.btnGuardarAmbito);esperarPantalla(AmbitosActivity.class);
            long ambito=dato(()->repo.ambitos().get(0).id);capturar("02_ambitos");
            inicio();click(R.id.nav_tareas);esperarPantalla(TareasActivity.class);click(R.id.btnNuevaTarea);esperarPantalla(FormularioTareaActivity.class);
            seleccionar(R.id.spAmbito,"Prueba UI ámbito");assertVacio(R.id.etTituloTarea);assertVacio(R.id.etDescripcionTarea);escribir(R.id.etTituloTarea,"Prueba UI tarea");escribir(R.id.etDescripcionTarea,"Tiempo real de prueba");click(R.id.btnGuardarTarea);esperarPantalla(TareasActivity.class);capturar("03_tareas");
            long tarea=dato(()->repo.tareas(ambito).get(0).tarea.id);
            inicio();click(R.id.nav_ajustes);esperarPantalla(ConfiguracionActivity.class);escribir(R.id.etTrabajo,"1");escribir(R.id.etCorto,"1");escribir(R.id.etLargo,"2");escribir(R.id.etCiclos,"1");click(R.id.btnGuardarConfiguracion);assertEquals(1,dato(()->repo.configuracion()).trabajoMin);capturar("04_configuracion");
            MetaSemanal m=new MetaSemanal();m.ambitoId=ambito;m.semana=Fechas.semanaActual();m.minutos=120;m.id=dato(()->repo.guardarMeta(m));m.minutos=150;dato(()->repo.guardarMeta(m));
            inicio();click(R.id.btnMetas);esperarPantalla(MetasActivity.class);capturar("05_metas");
            long primera=planificar(System.currentTimeMillis()+600000);long segunda=planificar(System.currentTimeMillis()+1200000);
            inicio();click(R.id.nav_reporte);esperarPantalla(ResumenActivity.class);click(R.id.btnHistorial);esperarPantalla(SesionesActivity.class);capturar("06_sesiones");
            abrirTimer(primera);click(R.id.btnAccionTimer);estado(primera,"En curso");Thread.sleep(3000);click(R.id.btnAccionTimer);estado(primera,"Pausada");
            long guardado=dato(()->repo.detalle(primera).sesion.efectivoMs);assertTrue(guardado>0);Thread.sleep(2000);assertEquals(guardado,(long)dato(()->repo.detalle(primera).sesion.efectivoMs));capturar("07_pausa");
            click(R.id.btnAccionTimer);estado(primera,"En curso");click(R.id.nav_tareas);esperarPantalla(TareasActivity.class);click(R.id.nav_reporte);esperarPantalla(ResumenActivity.class);click(R.id.nav_ajustes);esperarPantalla(ConfiguracionActivity.class);Activity ajustes=actual();InstrumentationRegistry.getInstrumentation().runOnMainSync(ajustes::onBackPressed);esperarPantalla(MainActivity.class);
            long limite=System.currentTimeMillis()+120000;while(System.currentTimeMillis()<limite&&!dato(()->repo.detalle(primera).sesion.estado).equals("Completada"))Thread.sleep(1000);
            Sesion completa=dato(()->repo.detalle(primera).sesion);assertEquals("Completada",completa.estado);assertEquals(60000,completa.efectivoMs);assertEquals("Descanso largo",completa.fase);assertEquals(120000,completa.restanteMs);
            abrirTimer(primera);capturar("08_trabajo_completo");click(R.id.btnAccionTimer);Thread.sleep(2000);click(R.id.btnAccionTimer);click(R.id.btnCancelarTimer);confirmar();Thread.sleep(500);
            assertEquals("Omitido",dato(()->repo.detalle(primera).sesion.estadoDescanso));assertEquals(60000,(long)dato(()->repo.detalle(primera).sesion.efectivoMs));
            abrirTimer(segunda);click(R.id.btnAccionTimer);estado(segunda,"En curso");Thread.sleep(3000);click(R.id.btnCancelarTimer);confirmar();estado(segunda,"Cancelada");assertTrue(dato(()->repo.detalle(segunda).sesion.efectivoMs)>0);
            inicio();click(R.id.nav_reporte);esperarPantalla(ResumenActivity.class);capturar("09_reporte");ReporteSemanal r=dato(()->repo.reporte(Fechas.semanaActual(),0));assertEquals(1,r.completadas);assertEquals(1,r.canceladas);assertTrue(r.efectivoMs>60000);assertTrue(ExportadorCsv.crear(r).contains("Prueba UI ámbito"));
            dato(()->{repo.cambiarTarea(tarea);return true;});assertTrue(dato(()->repo.tarea(tarea).completada));
            Ambito a=dato(()->repo.ambito(ambito));a.activo=false;dato(()->repo.guardarAmbito(a));assertEquals(r.efectivoMs,dato(()->repo.reporte(Fechas.semanaActual(),0)).efectivoMs);
            dato(()->{repo.eliminarSesion(primera);repo.eliminarSesion(segunda);repo.eliminarMeta(m.id);repo.eliminarTarea(tarea);repo.eliminarAmbito(ambito);return true;});assertTrue(dato(()->repo.ambitos().isEmpty()));
        }finally{dato(()->{repo.guardarConfiguracion(original);return true;});}
    }
}
