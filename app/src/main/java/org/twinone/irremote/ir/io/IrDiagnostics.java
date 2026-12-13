package org.twinone.irremote.ir.io;

import android.util.Log;
import java.util.ArrayDeque;

/** Bounded in-memory diagnostics; copied only by explicit user action. */
public final class IrDiagnostics {
    private static final ArrayDeque<String> entries = new ArrayDeque<>();
    private static final java.util.LinkedHashMap<String, String> environment = new java.util.LinkedHashMap<>();
    public static synchronized void environment(String key, String value) {
        environment.put(key, value);
    }
    public static synchronized void record(String entry) {
        if (entries.size() >= 250) entries.removeFirst();
        entries.addLast(entry);
        Log.d("IRRemotePlus", entry);
    }
    public static synchronized String report() {
        StringBuilder out = new StringBuilder("IR Remote Plus diagnostics\nSoftware timestamps are not optical measurements.\n");
        for (java.util.Map.Entry<String, String> field : environment.entrySet())
            out.append(field.getKey()).append('=').append(field.getValue()).append('\n');
        for (String entry : entries) out.append(entry).append('\n');
        return out.toString();
    }
}
