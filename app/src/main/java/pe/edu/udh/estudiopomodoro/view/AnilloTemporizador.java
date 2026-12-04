package pe.edu.udh.estudiopomodoro.view;
import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
public class AnilloTemporizador extends View {
    private final Paint pintura=new Paint(Paint.ANTI_ALIAS_FLAG);
    private float progreso=1;
    public AnilloTemporizador(Context c,AttributeSet a){super(c,a);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    public void mostrar(long restante,long total){progreso=total<=0?0:Math.max(0,Math.min(1,(float)restante/total));invalidate();}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);float lado=Math.min(getWidth(),getHeight()),m=12*getResources().getDisplayMetrics().density;RectF r=new RectF((getWidth()-lado)/2+m,(getHeight()-lado)/2+m,(getWidth()+lado)/2-m,(getHeight()+lado)/2-m);pintura.setStyle(Paint.Style.STROKE);pintura.setStrokeWidth(10*getResources().getDisplayMetrics().density);pintura.setStrokeCap(Paint.Cap.ROUND);pintura.setColor(Color.rgb(220,229,227));canvas.drawOval(r,pintura);pintura.setColor(Color.rgb(58,114,107));canvas.drawArc(r,-90,360*progreso,false,pintura);}
}