package cr.brisa.tv;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.text.Normalizer;

/** Lógica de selección, sin referencias a vistas ni servicios Android. */
final class Model {
    static final int COLS = 5, PAGE = 15;
    static final String[] LABELS = { "YouTube", "Xuper", "Crunchyroll", "HBO Max" };
    static final String[] PACKAGES = { "com.google.android.youtube.tv", "", "com.crunchyroll.crunchyroid", "com.wbd.stream" };

    static final class App {
        final String pkg, activity, name;
        final boolean tv;
        App(String pkg, String activity, String name) {
            this(pkg, activity, name, true);
        }
        App(String pkg, String activity, String name, boolean tv) {
            this.pkg = pkg;
            this.activity = activity;
            this.name = name;
            this.tv = tv;
        }
    }

    List<App> apps = new ArrayList<>();
    final App[] favorites = new App[4];
    int focus = 0, slot = 0, index = 0, editing = -1;
    boolean drawer;

    static String norm(String name) {
        return Normalizer.normalize(name, Normalizer.Form.NFD).toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]", "");
    }

    static App find(List<App> list, int i, String saved) {
        String pkg = saved == null ? PACKAGES[i] : saved;
        for (App app : list) if (pkg.equals(app.pkg)) return app;
        if (saved != null) return null;
        String key = norm(LABELS[i]);
        App best = null;
        int rank = 0;
        boolean ambiguous = false;
        for (App app : list) {
            String name = norm(app.name);
            int score = name.equals(key) ? 3 :
                name.equals(key + "tv") || (i == 3 && name.equals("max")) ? 2 :
                (i == 1 || i == 2) && name.startsWith(key) ? 1 : 0;
            if (score > rank) { best = app; rank = score; ambiguous = false; }
            else if (score == rank && score > 0) ambiguous = true;
        }
        return ambiguous ? null : best;
    }

    void list(int edit) {
        drawer = true;
        editing = edit;
        index = 0;
        if (edit >= 0 && favorites[edit] != null)
            index = Math.max(0, apps.indexOf(favorites[edit]));
    }

    void close() {
        if (editing >= 0) focus = slot = editing;
        drawer = false;
        editing = -1;
    }

    void move(int dx, int dy) {
        if (drawer) {
            if (apps.isEmpty()) return;
            int next = index + dx + dy * COLS;
            if (dy == 1 && next >= apps.size() && index / COLS < (apps.size() - 1) / COLS)
                next = apps.size() - 1;
            if (next >= 0 && next < apps.size()) index = next;
            return;
        }
        if (focus < 4) {
            if (dy > 0) focus = 4;
            else focus = slot = Math.min(3, Math.max(0, focus + dx));
        } else if (dy < 0) focus = slot;
        else focus = Math.max(4, Math.min(5, focus + dx));
    }
}
