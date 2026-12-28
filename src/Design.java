package cr.brisa.tv;

/** Todas las medidas están en coordenadas de referencia de 1920 x 1080. */
final class Design {
    interface Ink {
        void box(int x, int y, int w, int h, int radius, int top, int bottom);
        void text(String value, int x, int baseline, int size, int color, int weight, int width, boolean center);
        void picture(Model.App app, int cx, int cy, int size, String fallback);
        void symbol(int type, int cx, int cy, int color);
    }
    static final int WHITE = 0xfff5f9ff, SOFT = 0xffb7cbdc, MINT = 0xff9af7dc, INK = 0xff062529;
    static final int[] TOP = {0xffdb2438, 0xff674ec7, 0xfffe761e, 0xff203457};
    static final int[] BOTTOM = {0xff9a0b25, 0xff37257d, 0xffcb410d, 0xff0e1932};

    static void tile(Ink p, boolean focus, int x, int y, int w, int h, int a, int b) {
        if (focus) {
            p.box(x-13, y-13, w+26, h+26, 39, MINT, 0xff6de4cb);
            p.box(x-7, y-7, w+14, h+14, 33, 0xff081320, 0xff081320);
        } else p.box(x-1, y-1, w+2, h+2, 27, 0x50ffffff, 0x10ffffff);
        p.box(x, y, w, h, 26, a, b);
    }

    static void button(Ink p, int x, int w, String text, int type, boolean focus) {
        int color = focus ? INK : WHITE;
        p.box(x, 869, w, 86, 43, focus ? MINT : 0xff203449, focus ? MINT : 0xff17283d);
        p.symbol(type, x+52, 912, color);
        p.text(text, x+88, 923, 31, color, 1, w-110, false);
    }

    static void draw(Ink p, Model m, String time, String date, boolean ready) {
        if (m.drawer) p.box(0,0,1920,1080,0,0xf2091929,0xff081420);
        p.symbol(0, 142, 103, MINT);
        p.text("Brisa", 186, 119, 46, WHITE, 1, 250, false);
        if (m.drawer) {
            p.text(time, 1660, 119, 42, WHITE, 1, 290, true);
            p.text(m.editing < 0 ? "Todas las apps" : "Elegí la favorita " + (m.editing+1),
                108, 226, 59, WHITE, 1, 1400, false);
            int first = m.index / Model.PAGE * Model.PAGE;
            int pages = Math.max(1, (m.apps.size()+Model.PAGE-1) / Model.PAGE);
            p.text((1+first/Model.PAGE) + "  /  " + pages, 1724, 224, 32, SOFT, 1, 172, true);
            if (m.apps.isEmpty()) p.text("No hay aplicaciones disponibles", 110, 387, 39, WHITE, 0, 1550, false);
            for (int i = first; i < Math.min(first+Model.PAGE, m.apps.size()); i++) {
                Model.App app = m.apps.get(i);
                int x = 110 + (i-first) % Model.COLS * 347;
                int y = 282 + (i-first) / Model.COLS * 223;
                boolean active = m.index == i;
                tile(p, active, x, y, 312, 184, active?0xff22535e:0xff1c354c, 0xff122339);
                p.picture(app, x+156, y+71, 90, app.name.substring(0,1));
                p.text(app.name, x+156, y+153, 29, WHITE, 1, 284, true);
            }
            p.text("Atrás para volver", 110, 991, 29, SOFT, 0, 550, false);
            return;
        }
        p.text(time, 102, 328, 166, WHITE, -1, 990, false);
        p.text(date, 114, 393, 39, 0xffd0e7ed, 0, 1060, false);
        p.text("Favoritas", 110, 529, 39, WHITE, 1, 700, false);
        for (int i=0;i<4;i++) {
            int x=110+i*434, cx=x+199;
            Model.App app = m.favorites[i];
            boolean missing = ready && app == null;
            String label = app == null ? Model.LABELS[i] : app.name;
            tile(p, m.focus == i, x, 578, 398, 224, TOP[i], BOTTOM[i]);
            p.picture(app, cx, 660, 104, missing ? "+" : Model.LABELS[i].substring(0,1));
            p.text(label, cx, 765, 39, WHITE, 1, 354, true);
        }
        button(p,110,332,"Todas las apps",1,m.focus==4);
        button(p,464,244,"Ajustes",2,m.focus==5);
        if (m.focus<4) p.text(!ready ? "Buscando aplicaciones…" :
            m.favorites[m.focus] == null ? "Pulsá OK para asignar esta favorita" : "Mantené OK para cambiar la app",
            1510,922,29,SOFT,0,600,true);
    }
}
