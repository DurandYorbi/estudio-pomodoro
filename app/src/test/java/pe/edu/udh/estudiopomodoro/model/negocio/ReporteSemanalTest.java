package pe.edu.udh.estudiopomodoro.model.negocio;
import org.junit.*;
import static org.junit.Assert.*;
import java.util.*;
import pe.edu.udh.estudiopomodoro.model.*;

public class ReporteSemanalTest {
    private final String semana="2026-11-30";
    private TimeZone anterior;
    @Before public void zona(){anterior=TimeZone.getDefault();TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"));}
    @After public void restaurar(){TimeZone.setDefault(anterior);}
    private Ambito a(long id){Ambito a=new Ambito();a.id=id;a.nombre="Redes "+id;return a;}
    private Sesion s(long minutos,String estado){Sesion s=new Sesion();s.ambitoId=1;s.tareaId=1;s.inicioReal=Fechas.inicioSemana(semana)+3600000;s.efectivoMs=minutos*60000;s.estado=estado;return s;}
    private ReporteSemanal reporte(List<Sesion> sesiones,List<MetaSemanal> metas,long filtro){TareaDetalle t=new TareaDetalle();t.tarea=new Tarea();t.tarea.id=1;t.tarea.ambitoId=1;t.tarea.titulo="Subredes";t.nombreAmbito="Redes";return new ReporteSemanal(semana,Arrays.asList(a(1),a(2)),Arrays.asList(t),sesiones,metas,filtro);}
    @Test public void sumaSesionesCompletasYCanceladas(){ReporteSemanal r=reporte(Arrays.asList(s(25,"Completada"),s(10,"Cancelada")),Collections.emptyList(),0);assertEquals(35*60000,r.efectivoMs);assertEquals(1,r.completadas);assertEquals(1,r.canceladas);assertEquals(35*60000,r.tareas.get(0).efectivoMs);}
    @Test public void noIncluyeSesionesAbiertas(){assertEquals(0,reporte(Arrays.asList(s(10,"Pausada"),s(20,"En curso")),Collections.emptyList(),0).efectivoMs);}
    @Test public void porcentajePuedeSuperarCien(){MetaSemanal m=new MetaSemanal();m.ambitoId=1;m.minutos=120;ReporteSemanal r=reporte(Arrays.asList(s(160,"Completada")),Arrays.asList(m),0);assertEquals(133.333333,r.ambitos.get(0).porcentaje(),.0001);}
    @Test public void sinMetaNoDivideEntreCero(){ReporteSemanal r=reporte(Arrays.asList(s(25,"Completada")),Collections.emptyList(),0);assertEquals(0,r.ambitos.get(0).metaMin);assertEquals(0,r.ambitos.get(0).porcentaje(),0);}
    @Test public void filtroSoloSumaElAmbitoElegido(){Sesion otra=s(50,"Completada");otra.ambitoId=2;ReporteSemanal r=reporte(Arrays.asList(s(25,"Completada"),otra),Collections.emptyList(),1);assertEquals(25*60000,r.efectivoMs);assertEquals(1,r.ambitos.size());}
    @Test public void unaSesionQueCruzaSemanaPerteneceASuInicio(){Sesion s=s(25,"Completada");s.inicioReal=Fechas.finSemana(semana)-60000;s.cierreReal=Fechas.finSemana(semana)+24*60000;assertEquals(25*60000,reporte(Arrays.asList(s),Collections.emptyList(),0).efectivoMs);}
    @Test public void excluyeSesionesQueEmpiezanLaSemanaSiguiente(){Sesion s=s(25,"Completada");s.inicioReal=Fechas.finSemana(semana);assertEquals(0,reporte(Arrays.asList(s),Collections.emptyList(),0).efectivoMs);}
    @Test public void reparteEnDiasSegunInicioLocal(){Sesion s=s(25,"Completada");s.inicioReal=Fechas.inicioSemana(semana)+2*86400000;ReporteSemanal r=reporte(Arrays.asList(s),Collections.emptyList(),0);assertEquals(25*60000,r.diarioMs[2]);assertEquals(0,r.diarioMs[1]);}
    @Test public void mantieneMilisegundosHastaMostrarReporte(){Sesion s=s(0,"Cancelada");s.efectivoMs=12345;assertEquals(12345,reporte(Arrays.asList(s),Collections.emptyList(),0).efectivoMs);}
    @Test public void csvEscapaComillasYFormulas(){
        Ambito a=a(1);a.nombre="=SUM(A1) \"prueba\"";
        ReporteSemanal r=new ReporteSemanal(semana,Arrays.asList(a),Collections.emptyList(),Collections.emptyList(),Collections.emptyList(),0);
        String csv=ExportadorCsv.crear(r);assertEquals(0xfeff,csv.charAt(0));assertTrue(csv.contains("'=SUM(A1)"));assertTrue(csv.contains("\"\"prueba\"\""));
    }
}
