package id.glassenabler;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The system properties this app manages, and the shell scripts that read and write them. */
final class GlassProps {
    static final String VISUAL_RELEASE = "persist.sys.advanced_visual_release";
    static final Map<String, String> TARGET;

    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(VISUAL_RELEASE, "4");
        m.put("persist.sys.background_blur_supported", "true");
        m.put("persist.sys.bionic_material_supported", "true");
        m.put("persist.sys.computilityV2.devicelevel", "3");
        TARGET = Collections.unmodifiableMap(m);
    }

    /** Stock values read from a POCO X7 Pro (rodin) on OS4.0.1.0.XOJIDXM. */
    private static final Map<String, String> RODIN_STOCK;

    static {
        Map<String, String> m = new LinkedHashMap<>();
        for (String key : TARGET.keySet()) m.put(key, "");
        m.put("persist.sys.computilityV2.devicelevel", "2");
        RODIN_STOCK = Collections.unmodifiableMap(m);
    }

    private GlassProps() {}

    /** Known stock values for the device, or an empty map. */
    static Map<String, String> stock(String device) {
        return "rodin".equals(device) ? RODIN_STOCK : Collections.emptyMap();
    }

    /**
     * The value to back up. If a property already has the glass value (for example, the app was
     * reinstalled after enabling), the known stock value is the real original.
     */
    static String original(String device, String key, String current) {
        String stock = stock(device).get(key);
        return stock != null && satisfied(key, current) ? stock : current;
    }

    static String readScript() {
        StringBuilder s = new StringBuilder("echo \"uid=$(id -u)\"\n");
        for (String key : TARGET.keySet()) {
            s.append("echo \"").append(key).append("=$(getprop ").append(key).append(")\"\n");
        }
        return s.toString();
    }

    static String writeScript(Map<String, String> values) {
        StringBuilder s = new StringBuilder();
        for (Map.Entry<String, String> e : values.entrySet()) {
            if (!TARGET.containsKey(e.getKey()) || !e.getValue().matches("[A-Za-z0-9._-]*")) {
                throw new IllegalArgumentException("Unsafe property: " + e);
            }
            s.append("setprop ").append(e.getKey()).append(" '").append(e.getValue()).append("'\n");
        }
        return s.toString();
    }

    static Map<String, String> parse(String output) {
        Map<String, String> result = new LinkedHashMap<>();
        for (String line : output.split("\n")) {
            int eq = line.indexOf('=');
            if (eq > 0) result.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
        }
        return result;
    }

    static boolean isRoot(Map<String, String> state) {
        return "0".equals(state.get("uid"));
    }

    /** What to write: HyperOS raises the visual release to 6 by itself, so never lower it. */
    static Map<String, String> toApply(Map<String, String> state) {
        Map<String, String> m = new LinkedHashMap<>(TARGET);
        if (satisfied(VISUAL_RELEASE, state.get(VISUAL_RELEASE))) m.remove(VISUAL_RELEASE);
        return m;
    }

    static boolean satisfied(String key, String value) {
        if (value == null) return false;
        if (!key.equals(VISUAL_RELEASE)) return TARGET.get(key).equals(value);
        try {
            return Integer.parseInt(value) >= 4;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    static boolean allSatisfied(Map<String, String> state) {
        for (String key : TARGET.keySet()) if (!satisfied(key, state.get(key))) return false;
        return true;
    }

    static boolean matches(Map<String, String> state, Map<String, String> expected) {
        for (Map.Entry<String, String> e : expected.entrySet()) {
            if (!e.getValue().equals(state.get(e.getKey()))) return false;
        }
        return true;
    }
}
