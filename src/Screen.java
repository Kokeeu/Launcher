package cr.brisa.tv;

import android.graphics.*;
import android.view.KeyEvent;
import android.view.View;

final class Screen extends View implements Design.Ink {
    private final Home home;
    private final Model m;
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Typeface[] fonts = { Typeface.create("sans-serif-light", 0), Typeface.SANS_SERIF,
        Typeface.create("sans-serif-medium", 0) };
    private final Path path = new Path();
    private final Rect rect = new Rect();
    private final java.util.HashMap<Long, Shader> gradients = new java.util.HashMap<>();
    private Canvas canvas;
    private boolean pressed;
    private final Runnable hold = () -> {
        if (pressed) { pressed = false; edit(); }
    };

    Screen(Home activity) {
        super(activity);
        home = activity;
        m = home.model;
        setFocusable(true);
        setClickable(true);
        setDefaultFocusHighlightEnabled(false);
    }

    void redraw() {
        String label;
        if (m.drawer) label = m.apps.isEmpty() ? "Sin aplicaciones" : m.apps.get(m.index).name;
        else if (m.focus < 4) label = m.favorites[m.focus] == null ? Model.LABELS[m.focus] : m.favorites[m.focus].name;
        else label = m.focus == 4 ? "Todas las apps" : "Ajustes";
        setContentDescription(label);
        invalidate();
    }

    private void edit() { if (!m.drawer && m.focus < 4) home.choose(m.focus); }
    void cancelPress() { removeCallbacks(hold); pressed = false; }
    private static boolean accept(int code) {
        return code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
            || code == KeyEvent.KEYCODE_NUMPAD_ENTER || code == KeyEvent.KEYCODE_BUTTON_A;
    }
    @Override public boolean onKeyDown(int code, KeyEvent event) {
        if (accept(code)) {
            if (event.getRepeatCount() == 0) {
                pressed = true;
                if (!m.drawer && m.focus < 4) postDelayed(hold, 650);
            }
            return true;
        }
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_LEFT: m.move(-1,0); break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: m.move(1,0); break;
            case KeyEvent.KEYCODE_DPAD_UP: m.move(0,-1); break;
            case KeyEvent.KEYCODE_DPAD_DOWN: m.move(0,1); break;
            case KeyEvent.KEYCODE_MENU: edit(); return true;
            default: return super.onKeyDown(code, event);
        }
        cancelPress();
        home.openWhenReady = -1;
        redraw();
        return true;
    }
    @Override public boolean onKeyUp(int code, KeyEvent event) {
        if (!accept(code)) return super.onKeyUp(code, event);
        boolean activate = pressed && !event.isCanceled();
        cancelPress();
        if (activate) performClick();
        return true;
    }
    @Override public boolean performClick() { super.performClick(); home.select(); return true; }
    @Override protected void onDraw(Canvas c) {
        canvas = c;
        int token = c.save();
        c.scale(getWidth()/1920f, getHeight()/1080f);
        if (home.landscape != null && !m.drawer) {
            rect.set(0,0,1920,1080);
            ink.setColor(Color.WHITE);
            c.drawBitmap(home.landscape,null,rect,ink);
        } else c.drawColor(0xff071522);
        Design.draw(this, m, home.time, home.date, home.ready);
        c.restoreToCount(token);
        canvas = null;
    }
    @Override public void box(int x,int y,int w,int h,int r,int a,int b) {
        ink.setColor(a);
        if (a != b) {
            long key = ((long)y << 48) ^ ((long)h << 32) ^ (a & 0xffffffffL);
            Shader shader = gradients.get(key);
            if (shader == null) {
                shader = new LinearGradient(0,y,0,y+h,a,b,Shader.TileMode.CLAMP);
                gradients.put(key,shader);
            }
            ink.setColor(Color.WHITE);
            ink.setShader(shader);
        }
        canvas.drawRoundRect(x,y,x+w,y+h,r,r,ink);
        ink.setShader(null);
    }
    @Override public void text(String v,int x,int base,int size,int color,int weight,int width,boolean center) {
        ink.setColor(color);
        ink.setTypeface(fonts[weight+1]);
        ink.setTextSize(size);
        ink.setTextAlign(center ? Paint.Align.CENTER : Paint.Align.LEFT);
        if (ink.measureText(v)>width) {
            ink.setTextSize(Math.max(size*.77f,size*width/ink.measureText(v)));
            if (ink.measureText(v)>width) v = v.substring(0,ink.breakText(v,true,width-ink.measureText("…"),null))+"…";
        }
        canvas.drawText(v,x,base,ink);
    }
    @Override public void picture(Model.App app,int x,int y,int size,String fallback) {
        Bitmap image = app == null ? null : home.icon(app);
        if (image == null) {
            text(fallback,x,y+size/4,(int)(size*.78f),Design.WHITE,1,size,true);
        } else {
            rect.set(x-size/2,y-size/2,x+size/2,y+size/2);
            ink.setColor(Color.WHITE);
            canvas.drawBitmap(image,null,rect,ink);
        }
    }
    @Override public void symbol(int type,int x,int y,int color) {
        ink.setColor(color);
        if (type==1) {
            for(int i=0;i<4;i++) {
                int l=x-15+(i%2)*17, t=y-15+(i/2)*17;
                canvas.drawRoundRect(l,t,l+13,t+13,3,3,ink);
            }
            return;
        }
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeWidth(type==0 ? 6 : 4);
        ink.setStrokeCap(Paint.Cap.ROUND);
        if (type==0) {
            for (int i=-1;i<=1;i++) {
                int top=y+i*14;
                path.reset();
                path.moveTo(x-28+Math.abs(i)*6, top+4);
                path.cubicTo(x-6,top-17,x+7,top+16,x+28-Math.abs(i)*6,top-5);
                canvas.drawPath(path,ink);
            }
        } else {
            canvas.drawCircle(x,y,12,ink);
            canvas.drawCircle(x,y,3,ink);
            int token=canvas.save();
            for(int i=0;i<8;i++){canvas.drawLine(x,y-13,x,y-16,ink);canvas.rotate(45,x,y);}
            canvas.restoreToCount(token);
        }
        ink.setStyle(Paint.Style.FILL);
    }
}
