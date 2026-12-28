package cr.brisa.inicio;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;

public final class Inicio extends AccessibilityService {
    private Gate gate;
    static boolean connected;
    static boolean supported;
    static boolean launchError;

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("inicio", MODE_PRIVATE);
    }

    static Intent openBrisa() {
        return new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
            .setClassName(Gate.BRISA, "cr.brisa.tv.Home")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
    }

    static boolean hasBrisa(Context context) {
        return openBrisa().resolveActivityInfo(context.getPackageManager(), 0) != null;
    }

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        Gate next = new Gate();
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(Gate.GOOGLE);
        for (ResolveInfo r : getPackageManager().queryIntentActivities(home, PackageManager.MATCH_DEFAULT_ONLY)) {
            ActivityInfo a = r.activityInfo;
            if (a != null && a.exported && a.enabled) {
                next.add(a.packageName, a.name);
                next.add(a.packageName, a.targetActivity);
            }
        }
        gate = next;
        connected = true;
        supported = gate.available();
        launchError = false;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        if (!connected || gate == null || e == null ||
            e.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            !Gate.GOOGLE.contentEquals(String.valueOf(e.getPackageName()))) return;
        if (e.getClassName() == null) return;
        PowerManager power = getSystemService(PowerManager.class);
        KeyguardManager lock = getSystemService(KeyguardManager.class);
        boolean awake = power != null && power.isInteractive() && lock != null && !lock.isKeyguardLocked();
        if (!gate.shouldOpen(Gate.GOOGLE,e.getClassName().toString(),prefs(this).getBoolean("paused",false),
            awake,SystemClock.elapsedRealtime())) return;
        try {
            startActivity(openBrisa());
            launchError = false;
        } catch (android.content.ActivityNotFoundException | SecurityException ex) {
            launchError = true;
        }
    }

    @Override public void onInterrupt() {}
    @Override public boolean onUnbind(Intent intent) {
        connected = false;
        gate = null;
        return super.onUnbind(intent);
    }
}
