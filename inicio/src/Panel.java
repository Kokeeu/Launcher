package cr.brisa.inicio;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Panel controlable con el mando. La activación se realiza en Ajustes de Android. */
public final class Panel extends Activity {
    private static final int WHITE = 0xfff7fafc, MINT = 0xff9af7dc, MUTED = 0xffc1d4e5;
    private TextView status, toggle;
    private float scale;

    private int px(int size) { return Math.round(size * scale); }
    private TextView line(LinearLayout parent, String content, int size, int color, int margin) {
        TextView t = new TextView(this);
        t.setText(content);
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, px(size));
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2,-2);
        lp.topMargin = px(margin);
        parent.addView(t,lp);
        return t;
    }

    private void paintButton(TextView t, boolean focused) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(px(27));
        bg.setColor(focused ? MINT : 0xff233e54);
        t.setBackground(bg);
        t.setTextColor(focused ? 0xff05242b : WHITE);
    }

    private TextView button(LinearLayout row,String name,View.OnClickListener action) {
        TextView t=line(row,name,17,WHITE,0);
        t.setTypeface(Typeface.create("sans-serif-medium",0));
        t.setFocusable(true);
        t.setClickable(true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(px(22),px(14),px(22),px(14));
        ((LinearLayout.LayoutParams)t.getLayoutParams()).rightMargin=px(14);
        t.setOnClickListener(action);
        t.setOnFocusChangeListener((view,active)->paintButton(t,active));
        paintButton(t,t.isFocused());
        return t;
    }

    private void show(Intent action) {
        try { startActivity(action); }
        catch (android.content.ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this,"No se pudo abrir. Revisá los ajustes de la TV.",Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        android.util.DisplayMetrics dm=getResources().getDisplayMetrics();
        scale=Math.min(dm.widthPixels/960f,dm.heightPixels/540f);
        LinearLayout page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_VERTICAL);
        page.setPadding(px(66),px(20),px(66),px(20));
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TR_BL,
            new int[]{0xff154454,0xff0b1f33,0xff071522}));
        setContentView(page);
        line(page,"BRISA    /    CONTROL REMOTO",15,MINT,0).setLetterSpacing(.12f);
        line(page,"Inicio Brisa",46,WHITE,16).setTypeface(Typeface.create("sans-serif-medium",0));
        status=line(page,"",21,MINT,12);
        line(page,"Cuando aparece el menú de Google TV, este servicio abre Brisa. El inicio original sigue instalado y puede verse un instante.",21,WHITE,21);
        line(page,"En Accesibilidad, elegí Inicio Brisa y activalo. Solo se comprueba el nombre de la ventana de inicio. No se leen textos ni teclas. Para quitar el acceso, desactivalo en ese mismo menú.",18,MUTED,15);
        LinearLayout row=new LinearLayout(this);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=px(28);
        page.addView(row,lp);
        TextView settings=button(row,"Abrir Accesibilidad",v->show(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        button(row,"Abrir Brisa",v->show(Inicio.openBrisa()));
        toggle=button(row,"Pausar",v->{
            boolean paused=Inicio.prefs(this).getBoolean("paused",false);
            Inicio.prefs(this).edit().putBoolean("paused",!paused).apply();
            refresh();
        });
        settings.requestFocus();
    }

    private void refresh() {
        boolean paused=Inicio.prefs(this).getBoolean("paused",false);
        toggle.setText(paused?"Reanudar":"Pausar");
        toggle.setVisibility(Inicio.connected || paused ? View.VISIBLE : View.GONE);
        if (!Inicio.hasBrisa(this)) status.setText("Falta instalar el menú Brisa.");
        else if (!Inicio.connected) status.setText("Falta activar Inicio Brisa en Accesibilidad.");
        else if (paused) status.setText("En pausa. Podés volver a usar Google TV.");
        else if (!Inicio.supported) status.setText("Android no identificó la pantalla de inicio de Google TV.");
        else if (Inicio.launchError) status.setText("Android no permitió abrir Brisa.");
        else status.setText("Servicio activo. Probá el botón Inicio desde otra app.");
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
        status.postDelayed(this::refresh, 800);
    }
}
