package com.khsaadany.medtracker;

import android.content.Context;
import android.content.SharedPreferences;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.lang.ref.WeakReference;
import org.json.JSONException;

/**
 * Exposes background-queued notification actions to the Capacitor WebView.
 */
@CapacitorPlugin(name = "BgActionSync")
public class BgActionSyncPlugin extends Plugin {

    private static WeakReference<BgActionSyncPlugin> activeInstance = null;

    @Override
    public void load() {
        super.load();
        activeInstance = new WeakReference<>(this);
    }

    @Override
    protected void handleOnDestroy() {
        super.handleOnDestroy();
        if (activeInstance != null && activeInstance.get() == this) {
            activeInstance = null;
        }
    }

    public static void notifyIfActive() {
        BgActionSyncPlugin instance = activeInstance != null ? activeInstance.get() : null;
        if (instance != null) {
            instance.notifyListeners("bgTakenAction", new JSObject(), true);
        }
    }

    @PluginMethod
    public void consumePendingTakenActions(PluginCall call) {
        Context context = getContext();
        SharedPreferences prefs = context.getSharedPreferences(
            NotificationActionReceiver.PREFS_NAME,
            Context.MODE_PRIVATE
        );
        String raw = prefs.getString(NotificationActionReceiver.KEY_PENDING_ACTIONS, "[]");
        prefs.edit().remove(NotificationActionReceiver.KEY_PENDING_ACTIONS).apply();

        JSObject ret = new JSObject();
        try {
            ret.put("actions", new JSArray(raw));
        } catch (JSONException e) {
            ret.put("actions", new JSArray());
        }
        call.resolve(ret);
    }
}
