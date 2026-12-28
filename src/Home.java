package cr.brisa.tv;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.LruCache;
import android.widget.Toast;
import java.text.Collator;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class Home extends Activity {
    final Model model = new Model();
    final ExecutorService worker = Executors.newSingleThreadExecutor();
    final LruCache<String, Bitmap> icons = new LruCache<>(36);
    final HashSet<String> pending = new HashSet<>();
    SharedPreferences prefs;
    Screen screen;
    boolean alive = true, resumed, ready, packagesDirty;
    int generation;
    int openWhenReady = -1;
    String time = "", date = "";
    Bitmap landscape;
    private final BroadcastReceiver packages = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            packagesDirty = true;
            if (resumed) refresh();
        }
    };
    private final Runnable minute = new Runnable() {
        @Override public void run() {
            screen.removeCallbacks(this);
            long now = System.currentTimeMillis();
            time = android.text.format.DateFormat.getTimeFormat(Home.this).format(new java.util.Date(now));
            String d = new SimpleDateFormat("EEEE, d 'de' MMMM", new Locale("es", "CR"))
                .format(new java.util.Date(now));
            date = Character.toUpperCase(d.charAt(0)) + d.substring(1);
            screen.invalidate();
            if (resumed) screen.postDelayed(this, 60030L - now % 60000);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("brisa", MODE_PRIVATE);
        screen = new Screen(this);
        setContentView(screen);
        screen.requestFocus();
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_PACKAGE_ADDED);
        f.addAction(Intent.ACTION_PACKAGE_REMOVED);
        f.addAction(Intent.ACTION_PACKAGE_CHANGED);
        f.addDataScheme("package");
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(packages, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(packages, f);
        // La primera vista no espera a la imagen, el inventario o los iconos.
        refresh();
        worker.execute(() -> {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap image = BitmapFactory.decodeResource(getResources(), R.drawable.valle, opts);
            runOnUiThread(() -> {
                if (alive) { landscape = image; screen.invalidate(); }
            });
        });
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        model.close();
        model.focus = model.slot;
        openWhenReady = -1;
        screen.redraw();
    }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        if (packagesDirty) refresh();
        minute.run();
    }

    @Override protected void onPause() {
        resumed = false;
        openWhenReady = -1;
        screen.removeCallbacks(minute);
        screen.cancelPress();
        super.onPause();
    }

    @Override protected void onDestroy() {
        alive = false;
        unregisterReceiver(packages);
        worker.shutdownNow();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (model.drawer) { model.close(); screen.redraw(); }
        else if (!getIntent().hasCategory(Intent.CATEGORY_HOME)) finish();
        else { model.focus = model.slot; screen.redraw(); }
    }

    void message(String text) { Toast.makeText(this, text, Toast.LENGTH_SHORT).show(); }

    void refresh() {
        packagesDirty = false;
        final int id = ++generation;
        worker.execute(() -> {
            PackageManager pm = getPackageManager();
            List<Model.App> list = new ArrayList<>();
            HashSet<String> seen = new HashSet<>();
            seen.add(getPackageName());
            for (String cat : new String[] { Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER }) {
                Intent query = new Intent(Intent.ACTION_MAIN).addCategory(cat);
                for (ResolveInfo info : pm.queryIntentActivities(query, 0)) {
                    if (info.activityInfo == null || !info.activityInfo.exported || !info.activityInfo.enabled) continue;
                    String pkg = info.activityInfo.packageName;
                    if (!seen.add(pkg)) continue;
                    String name = pkg;
                    try { name = info.loadLabel(pm).toString().trim(); } catch (RuntimeException ignored) {}
                    list.add(new Model.App(pkg, info.activityInfo.name, name.isEmpty() ? pkg : name,
                        Intent.CATEGORY_LEANBACK_LAUNCHER.equals(cat)));
                }
            }
            Collator collator = Collator.getInstance(new Locale("es"));
            Collections.sort(list, (a, b) -> collator.compare(a.name, b.name));
            Model.App[] resolved = new Model.App[4];
            for (int i = 0; i < 4; i++) resolved[i] = Model.find(list, i, prefs.getString("slot" + i, null));
            runOnUiThread(() -> {
                if (!alive || id != generation) return;
                model.apps = list;
                model.index = Math.max(0, Math.min(model.index, list.size() - 1));
                System.arraycopy(resolved, 0, model.favorites, 0, 4);
                boolean first = !ready;
                ready = true;
                icons.evictAll();
                screen.redraw();
                if (first) reportFullyDrawn();
                int deferred = openWhenReady;
                openWhenReady = -1;
                if (deferred >= 0 && resumed && model.focus == deferred && !model.drawer) select();
            });
        });
    }

    Bitmap icon(Model.App app) {
        Bitmap cached = icons.get(app.pkg);
        if (cached != null || !resumed || !pending.add(app.pkg)) return cached;
        final int id = generation;
        worker.execute(() -> {
            Bitmap output = Bitmap.createBitmap(112, 112, Bitmap.Config.ARGB_8888);
            try {
                Drawable d = getPackageManager().getApplicationIcon(app.pkg);
                int w = Math.max(1, d.getIntrinsicWidth()), h = Math.max(1, d.getIntrinsicHeight());
                float k = 112f / Math.max(w, h);
                int x = (112 - Math.round(k * w)) / 2, y = (112 - Math.round(k * h)) / 2;
                d.setBounds(x, y, 112 - x, 112 - y);
                d.draw(new Canvas(output));
            } catch (PackageManager.NameNotFoundException | RuntimeException ignored) {}
            runOnUiThread(() -> {
                pending.remove(app.pkg);
                if (alive && generation == id) icons.put(app.pkg, output);
                if (alive && resumed) screen.invalidate();
            });
        });
        return null;
    }

    void open(Model.App app) {
        Intent i = new Intent(Intent.ACTION_MAIN)
            .addCategory(app.tv ? Intent.CATEGORY_LEANBACK_LAUNCHER : Intent.CATEGORY_LAUNCHER)
            .setClassName(app.pkg, app.activity)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try { startActivity(i); }
        catch (ActivityNotFoundException | SecurityException ex) {
            message("No se pudo abrir " + app.name + ". Revisá la aplicación.");
            refresh();
        }
    }

    void choose(int slot) {
        if (!ready) { message("Buscando aplicaciones…"); return; }
        model.list(slot);
        screen.redraw();
    }

    void select() {
        if (!ready && model.focus != 5) { openWhenReady = model.focus; return; }
        if (model.drawer) {
            if (model.apps.isEmpty()) return;
            Model.App selected = model.apps.get(model.index);
            if (model.editing < 0) open(selected);
            else {
                int slot = model.editing;
                prefs.edit().putString("slot" + slot, selected.pkg).apply();
                model.favorites[slot] = selected;
                model.close();
                screen.redraw();
            }
        } else if (model.focus == 4) choose(-1);
        else if (model.focus == 5) {
            try { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            catch (ActivityNotFoundException | SecurityException ex) { message("Usá el botón Ajustes del control."); }
        } else if (model.favorites[model.focus] != null) open(model.favorites[model.focus]);
        else choose(model.focus);
    }
}
