package id.glassenabler;

import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class GlassPropsTest {
    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    /** Runs the real scripts in sh, with file-backed setprop/getprop and uid 0. */
    private Map<String, String> run(String script) {
        String d = tmp.getRoot().getAbsolutePath();
        String stubs = "setprop() { printf '%s' \"$2\" > '" + d + "'/\"$1\"; }\n"
                + "getprop() { cat '" + d + "'/\"$1\" 2>/dev/null; }\n"
                + "id() { echo 0; }\n";
        return GlassProps.parse(Shell.run("sh", stubs + script));
    }

    @Test public void applyThenRestoreRoundTrip() throws Exception {
        String level = "persist.sys.computilityV2.devicelevel";
        Files.write(new File(tmp.getRoot(), level).toPath(), "2".getBytes());
        Map<String, String> before = run(GlassProps.readScript());
        assertTrue(GlassProps.isRoot(before));
        assertEquals("2", before.get(level));
        assertEquals("", before.get(GlassProps.VISUAL_RELEASE));
        assertFalse(GlassProps.allSatisfied(before));

        run(GlassProps.writeScript(GlassProps.toApply(before)));
        assertTrue(GlassProps.allSatisfied(run(GlassProps.readScript())));

        Map<String, String> original = new LinkedHashMap<>(before);
        original.remove("uid");
        run(GlassProps.writeScript(original));
        assertTrue(GlassProps.matches(run(GlassProps.readScript()), original));
    }

    @Test public void doesNotLowerVisualRelease() {
        Map<String, String> state = new LinkedHashMap<>();
        state.put(GlassProps.VISUAL_RELEASE, "6");
        assertFalse(GlassProps.toApply(state).containsKey(GlassProps.VISUAL_RELEASE));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsShellInjection() {
        Map<String, String> bad = new LinkedHashMap<>();
        bad.put(GlassProps.VISUAL_RELEASE, "4'; reboot; '");
        GlassProps.writeScript(bad);
    }

    @Test public void backupUsesStockWhenGlassIsAlreadyOn() {
        String level = "persist.sys.computilityV2.devicelevel";
        assertEquals("2", GlassProps.original("rodin", level, "3"));
        assertEquals("", GlassProps.original("rodin", GlassProps.VISUAL_RELEASE, "6"));
        assertEquals("1", GlassProps.original("rodin", level, "1"));
        assertEquals("3", GlassProps.original("other", level, "3"));
        GlassProps.writeScript(GlassProps.stock("rodin")); // Must be accepted as safe.
    }

    @Test public void missingSuIsNotRoot() {
        assertFalse(GlassProps.isRoot(GlassProps.parse(Shell.run("no-such-su", "id"))));
    }
}
