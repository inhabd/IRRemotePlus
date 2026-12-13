/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.ir;

/** One serialized worker supplied by the platform. Cancellation never blocks the caller. */
public final class TransmissionEngine {
    public interface Driver {
        long nowUs();
        void schedule(Runnable task, long delayUs);
        void send(int frequency, int[] pattern);
        void diagnostic(String message);
    }
    private final Driver driver;
    private long generation;
    private volatile boolean sent;
    private boolean admitted, repeatAllowed;
    private TransmissionPlan activePlan;

    public TransmissionEngine(Driver driver) { this.driver = driver; }

    public synchronized void start(TransmissionPlan plan, boolean continuous, long durationMs) {
        long token = ++generation;
        sent = false;
        admitted=false; repeatAllowed=true; activePlan=plan;
        long deadline = driver.nowUs() + Math.min(durationMs > 0 ? durationMs : 30000, 30000) * 1000;
        driver.diagnostic("start " + plan.protocol + " carrier=" + plan.frequency
                + " firstUs=" + TransmissionPlan.sum(plan.first) + " repeatUs="
                + TransmissionPlan.sum(plan.repeat) + " periodUs=" + plan.repeatPeriodUs);
        driver.schedule(() -> tick(plan, token, true, continuous, deadline, driver.nowUs()), 0);
    }

    public synchronized void stop() { ++generation; activePlan=null; repeatAllowed=false; driver.diagnostic("stop requested"); }
    /** Normal button release preserves one pending intro; cancel still discards it. */
    public synchronized void finishTap() {
        if (activePlan==null) return;
        repeatAllowed=false;
        if (admitted) { ++generation; activePlan=null; }
        driver.diagnostic("tap released; pending intro=" + !admitted);
    }
    public boolean hasSent() { return sent; }

    private void tick(TransmissionPlan plan, long token, boolean first, boolean continuous,
                      long deadline, long due) {
        long started;
        synchronized (this) {
            if (token != generation || driver.nowUs() >= deadline) return;
            // Once admitted, this frame is in flight: ConsumerIrManager has no abort API.
            started = driver.nowUs();
            admitted=true;
        }
        try {
            int[] frame = first ? plan.first : plan.repeat;
            driver.send(plan.frequency, frame.clone());
            driver.diagnostic("frame=" + (first ? "intro" : "repeat") + " startUs=" + started
                    + " lateUs=" + Math.max(0, started - due) + " callUs=" + (driver.nowUs() - started));
            synchronized (this) {
                if (token != generation) return;
                sent = true;
                if (!continuous || !repeatAllowed || plan.repeat.length == 0) { activePlan=null; return; }
                long next = Math.max(started + (first ? plan.firstPeriodUs : plan.repeatPeriodUs), driver.nowUs());
                if (next >= deadline) { activePlan=null; return; }
                driver.schedule(() -> tick(plan, token, false, true, deadline, next),
                        Math.max(0, next - driver.nowUs()));
            }
        } catch (RuntimeException e) {
            synchronized (this) { if (token == generation) { ++generation; activePlan=null; } }
            driver.diagnostic("ERROR " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
