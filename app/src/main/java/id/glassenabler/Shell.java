package id.glassenabler;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

final class Shell {
    private Shell() {}

    /** Runs a short script in the given shell ("su" or "sh"). Returns "" if it cannot run. */
    static String run(String shell, String script) {
        Process p = null;
        try {
            p = new ProcessBuilder(shell).redirectErrorStream(true).start();
            try (OutputStream in = p.getOutputStream()) {
                in.write((script + "\nexit\n").getBytes(StandardCharsets.UTF_8));
            }
            // Output is a few lines, well below the pipe buffer, so waiting first cannot deadlock.
            // The long timeout leaves time to answer a superuser prompt.
            if (!p.waitFor(30, TimeUnit.SECONDS)) return "";
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            try (InputStream is = p.getInputStream()) {
                for (int n; (n = is.read(buf)) > 0; ) out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        } finally {
            if (p != null) p.destroy();
        }
    }
}
