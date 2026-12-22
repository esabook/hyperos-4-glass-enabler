package id.glassenabler;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final String KERNELSU = "me.weishu.kernelsu";
    private static final String SHARK = "com.shark.kty";
    private static final int UNINSTALL = 1;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final List<Button> buttons = new ArrayList<>();
    private LinearLayout root;
    private TextView status;
    private ArrayList<String> toRemove = new ArrayList<>();

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (saved != null && saved.getStringArrayList("toRemove") != null) {
            toRemove = saved.getStringArrayList("toRemove");
        }
        int pad = Math.round(20 * getResources().getDisplayMetrics().density);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        addText(16).setText(R.string.intro);
        addButton(R.string.enable, this::confirmEnable);
        status = addText(14);
        status.setTextIsSelectable(true);
        addButton(R.string.refresh, () -> inBackground(this::refresh));
        addButton(R.string.restore, () -> inBackground(this::restore));
        addButton(R.string.remove, this::confirmRemove);
        addButton(R.string.open_ksu,
                () -> open(getPackageManager().getLaunchIntentForPackage(KERNELSU)));
        addButton(R.string.open_display, () -> open(new Intent(Settings.ACTION_DISPLAY_SETTINGS)));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets i = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            v.setPadding(i.left, i.top, i.right, i.bottom);
            return WindowInsets.CONSUMED;
        });
        setContentView(scroll);
        inBackground(this::refresh);
    }

    @Override
    protected void onDestroy() {
        worker.shutdown();
        super.onDestroy();
    }

    // --- Actions (run on the worker thread) ---

    private void refresh() {
        show(readState());
    }

    private void enable() {
        Map<String, String> before = readState();
        if (!GlassProps.isRoot(before)) {
            show(before);
            message(R.string.no_root);
            return;
        }
        if (!backup(before)) {
            message(R.string.backup_failed);
            return;
        }
        Shell.run("su", GlassProps.writeScript(GlassProps.toApply(before)));
        Map<String, String> after = readState();
        show(after);
        if (GlassProps.allSatisfied(after)) offerReboot(R.string.applied);
        else message(R.string.verify_failed);
    }

    private void restore() {
        SharedPreferences prefs = backupPrefs();
        Map<String, String> original = new LinkedHashMap<>();
        for (String key : GlassProps.TARGET.keySet()) {
            if (prefs.contains(key)) original.put(key, prefs.getString(key, ""));
        }
        if (original.isEmpty()) original.putAll(GlassProps.stock(Build.DEVICE));
        if (original.isEmpty()) {
            message(R.string.no_backup);
            return;
        }
        Map<String, String> state = readState();
        if (!GlassProps.isRoot(state)) {
            show(state);
            message(R.string.no_root);
            return;
        }
        Shell.run("su", GlassProps.writeScript(original));
        Map<String, String> after = readState();
        show(after);
        if (GlassProps.matches(after, original)) offerReboot(R.string.restored);
        else message(R.string.verify_failed);
    }

    /** Saves the untouched values once; later runs must not overwrite them. */
    private boolean backup(Map<String, String> state) {
        SharedPreferences prefs = backupPrefs();
        SharedPreferences.Editor editor = prefs.edit();
        for (String key : GlassProps.TARGET.keySet()) {
            String value = state.get(key);
            if (value == null) return false;
            if (!prefs.contains(key)) {
                editor.putString(key, GlassProps.original(Build.DEVICE, key, value));
            }
        }
        return editor.commit();
    }

    private Map<String, String> readState() {
        Map<String, String> state = GlassProps.parse(Shell.run("su", GlassProps.readScript()));
        return GlassProps.isRoot(state)
                ? state
                : GlassProps.parse(Shell.run("sh", GlassProps.readScript()));
    }

    private void reboot() {
        Shell.run("su", "svc power reboot || reboot");
        message(R.string.reboot_failed); // Only seen if the device is still running.
    }

    // --- UI ---

    private void confirmEnable() {
        String maker = Build.MANUFACTURER;
        if (!maker.equalsIgnoreCase("Xiaomi") && !maker.equalsIgnoreCase("Redmi")
                && !maker.equalsIgnoreCase("POCO")) {
            message(R.string.not_xiaomi);
            return;
        }
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirm)
                .setPositiveButton(R.string.yes, (d, w) -> inBackground(this::enable))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void confirmRemove() {
        ArrayList<String> tools = new ArrayList<>();
        StringBuilder names = new StringBuilder();
        for (String pkg : new String[] {SHARK, KERNELSU}) {
            if (isInstalled(pkg)) {
                tools.add(pkg);
                names.append("• ").append(pkg.equals(SHARK) ? "Shark-en" : "KernelSU").append("\n");
            }
        }
        names.append("• ").append(getString(R.string.app_name));
        ArrayList<String> all = new ArrayList<>(tools);
        all.add(getPackageName()); // Last: removing this app ends the sequence.

        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setMessage(getString(R.string.remove_message, names))
                .setPositiveButton(R.string.remove_all, (d, w) -> remove(all))
                .setNegativeButton(android.R.string.cancel, null);
        if (!tools.isEmpty()) {
            dialog.setNeutralButton(R.string.remove_keep, (d, w) -> remove(tools));
        }
        dialog.show();
    }

    private void remove(ArrayList<String> packages) {
        toRemove = packages;
        removeNext();
    }

    @SuppressWarnings("deprecation") // The simplest uninstall request that reports a result.
    private void removeNext() {
        if (toRemove.isEmpty()) return;
        startActivityForResult(new Intent(Intent.ACTION_UNINSTALL_PACKAGE,
                Uri.fromParts("package", toRemove.get(0), null))
                .putExtra(Intent.EXTRA_RETURN_RESULT, true), UNINSTALL);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != UNINSTALL || toRemove.isEmpty()) return;
        if (isInstalled(toRemove.remove(0))) {
            toRemove.clear();
            message(R.string.remove_stopped);
        } else {
            removeNext();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putStringArrayList("toRemove", toRemove);
    }

    private boolean isInstalled(String pkg) {
        try {
            getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private void offerReboot(int text) {
        ui(() -> new AlertDialog.Builder(this)
                .setMessage(text)
                .setPositiveButton(R.string.reboot, (d, w) -> inBackground(this::reboot))
                .setNegativeButton(R.string.later, null)
                .show());
    }

    private void show(Map<String, String> state) {
        StringBuilder s = new StringBuilder();
        s.append(Build.MODEL).append(" · Android ").append(Build.VERSION.RELEASE)
                .append("\n").append(Build.VERSION.INCREMENTAL).append("\n")
                .append(getString(GlassProps.isRoot(state)
                        ? R.string.root_ok : R.string.status_no_root)).append("\n");
        for (String key : GlassProps.TARGET.keySet()) {
            String value = state.get(key);
            s.append("\n").append(GlassProps.satisfied(key, value) ? "✓ " : "✗ ")
                    .append(key.substring("persist.sys.".length())).append(" = ")
                    .append(value == null || value.isEmpty()
                            ? getString(R.string.empty_value) : value);
        }
        ui(() -> status.setText(s));
    }

    private void message(int text) {
        ui(() -> new AlertDialog.Builder(this)
                .setMessage(text).setPositiveButton(android.R.string.ok, null).show());
    }

    private void open(Intent intent) {
        try {
            if (intent != null) {
                startActivity(intent);
                return;
            }
        } catch (RuntimeException ignored) {
            // Falls through to the message.
        }
        message(R.string.open_failed);
    }

    private void inBackground(Runnable action) {
        for (Button b : buttons) b.setEnabled(false);
        if (status.length() == 0) status.setText(R.string.working);
        worker.execute(() -> {
            try {
                action.run();
            } finally {
                ui(() -> {
                    for (Button b : buttons) b.setEnabled(true);
                });
            }
        });
    }

    private void ui(Runnable action) {
        runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) action.run();
        });
    }

    private SharedPreferences backupPrefs() {
        return getSharedPreferences("original_values", MODE_PRIVATE);
    }

    private TextView addText(int sp) {
        TextView t = new TextView(this);
        t.setTextSize(sp);
        int gap = Math.round(12 * getResources().getDisplayMetrics().density);
        t.setPadding(0, gap, 0, gap);
        root.addView(t);
        return t;
    }

    private void addButton(int label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        root.addView(b);
        buttons.add(b);
    }
}
