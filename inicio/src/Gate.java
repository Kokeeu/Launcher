package cr.brisa.inicio;

import java.util.HashSet;
import java.util.Set;

/** Solo se aceptan actividades HOME que Android declara para el Google TV de este equipo. */
final class Gate {
    static final String GOOGLE = "com.google.android.apps.tv.launcherx";
    static final String BRISA = "cr.brisa.tv";
    private final Set<String> homes = new HashSet<>();
    private long last = -10000;

    private static String full(String name) {
        if (name == null || name.isEmpty()) return "";
        if (name.startsWith(".")) return GOOGLE + name;
        return name.indexOf('.') < 0 ? GOOGLE + "." + name : name;
    }

    void add(String pkg, String activity) {
        if (GOOGLE.equals(pkg) && !full(activity).isEmpty()) homes.add(full(activity));
    }

    boolean available() { return !homes.isEmpty(); }

    boolean shouldOpen(String pkg, String activity, boolean paused, boolean awake, long now) {
        if (paused || !awake || !GOOGLE.equals(pkg) || !homes.contains(full(activity))) return false;
        // Evitar que una transición con varios avisos o un cierre inesperado cree un bucle.
        if (now - last < 2000) return false;
        last = now;
        return true;
    }
}
