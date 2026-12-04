package pe.edu.udh.estudiopomodoro.view;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.content.ContextCompat;
import java.util.Locale;
import pe.edu.udh.estudiopomodoro.R;

public class GraficoSemanalView extends View {
    private long[] datos=new long[7];
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    public GraficoSemanalView(Context c,AttributeSet a){super(c,a);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
    public void setDatos(long[] lista){datos=lista.clone();String[] dias=getResources().getStringArray(R.array.dias_semana);StringBuilder texto=new StringBuilder();
        for(int i=0;i<7;i++)texto.append(dias[i]).append(": ").append(String.format(Locale.getDefault(),"%.2f",datos[i]/60000.0)).append(" min. ");setContentDescription(texto);invalidate();}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float d=getResources().getDisplayMetrics().density;float ancho=getWidth()/7f,base=getHeight()-30*d,alto=base-30*d;
        long max=60000;for(long n:datos)max=Math.max(max,n);String[] dias=getResources().getStringArray(R.array.dias_cortos);
        p.setTextAlign(Paint.Align.CENTER);p.setTextSize(12*getResources().getDisplayMetrics().scaledDensity);
        for(int i=0;i<7;i++){float centro=ancho*(i+.5f),barra=(float)(datos[i]*1.0/max*alto);p.setColor(ContextCompat.getColor(getContext(),R.color.colorPrimary));
            c.drawRoundRect(centro-ancho*.24f,base-barra,centro+ancho*.24f,base,6*d,6*d,p);p.setColor(ContextCompat.getColor(getContext(),R.color.texto));
            c.drawText(dias[i],centro,base+20*d,p);c.drawText(String.format(Locale.getDefault(),"%.1f",datos[i]/60000.0),centro,base-barra-7*d,p);}
    }
}
