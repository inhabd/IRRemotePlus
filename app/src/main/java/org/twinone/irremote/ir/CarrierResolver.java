/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.ir;

/** Reconcile encoded carrier rounding with discrete hardware-supported carriers. */
public final class CarrierResolver {
    private CarrierResolver() { }

    public static int resolve(int requested, int[][] ranges) {
        if (requested <= 0) throw new IllegalArgumentException("Carrier must be positive");
        // An unavailable query does not establish that a carrier is unsupported.
        if (ranges == null || ranges.length == 0) return requested;
        int nearest = 0;
        long distance = Long.MAX_VALUE;
        for (int[] range : ranges) {
            if (range == null || range.length != 2 || range[0] <= 0 || range[1] < range[0]) continue;
            if (requested >= range[0] && requested <= range[1]) return requested;
            int candidate = requested < range[0] ? range[0] : range[1];
            long delta = Math.abs((long) requested - candidate);
            if (delta < distance || (delta == distance && candidate < nearest)) {
                nearest = candidate; distance = delta;
            }
        }
        // Pronto 006d decodes to 38028 Hz. Permit only a small rounding adjustment:
        // at most 0.5 percent AND 200 Hz. Never substitute a different carrier band.
        if (nearest > 0 && distance <= Math.min(200L, requested / 200L)) return nearest;
        throw new IllegalArgumentException("Carrier unsupported: " + requested
                + "; nearest=" + nearest + "; allowedAdjustmentHz=" + Math.min(200L, requested / 200L));
    }
}
