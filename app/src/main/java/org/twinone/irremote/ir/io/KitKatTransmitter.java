/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.ir.io;

import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.os.Build;
import android.os.SystemClock;
import org.twinone.irremote.ir.Signal;
import org.twinone.irremote.ir.SignalCorrector;
import org.twinone.irremote.ir.TransmissionEngine;
import org.twinone.irremote.ir.TransmissionPlan;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Shared for every preview, remote, keyboard and diagnostic path in this process. */
public class KitKatTransmitter extends Transmitter {
    private static final ScheduledThreadPoolExecutor WORKER = new ScheduledThreadPoolExecutor(1, r -> {
        Thread t = new Thread(r, "IRRemotePlus-IR"); t.setDaemon(true); return t;
    });
    @android.annotation.SuppressLint("StaticFieldLeak") // shared() retains application context only.
    private static KitKatTransmitter instance;
    private final ConsumerIrManager manager;
    private final SignalCorrector corrector;
    private final TransmissionEngine engine;
    private Signal signal;

    static synchronized KitKatTransmitter shared(Context context) {
        if (instance == null) instance = new KitKatTransmitter(context.getApplicationContext());
        return instance;
    }

    private KitKatTransmitter(Context context) {
        super(context);
        manager = (ConsumerIrManager) context.getSystemService(Context.CONSUMER_IR_SERVICE);
        if (manager == null || !manager.hasIrEmitter())
            throw new ComponentNotAvailableException("No ConsumerIrManager emitter");
        corrector = new SignalCorrector(context);
        engine = new TransmissionEngine(new TransmissionEngine.Driver() {
            public long nowUs() { return SystemClock.elapsedRealtimeNanos() / 1000; }
            public void schedule(Runnable task, long delayUs) { WORKER.schedule(task, delayUs, TimeUnit.MICROSECONDS); }
            public void diagnostic(String message) { IrDiagnostics.record(message); }
            public void send(int frequency, int[] pattern) {
                if (!supported(frequency)) throw new IllegalArgumentException("Carrier unsupported: " + frequency);
                setTransmitting(true);
                try { manager.transmit(frequency, pattern); }
                finally { setTransmitting(false); }
            }
        });
        IrDiagnostics.record("device=" + Build.MANUFACTURER + " " + Build.MODEL + " Android="
                + Build.VERSION.RELEASE + " sdk=" + Build.VERSION.SDK_INT + " emitter=true");
        ConsumerIrManager.CarrierFrequencyRange[] ranges = manager.getCarrierFrequencies();
        if (ranges != null) for (ConsumerIrManager.CarrierFrequencyRange range : ranges)
            IrDiagnostics.record("carrierRange=" + range.getMinFrequency() + ".." + range.getMaxFrequency());
    }

    private boolean supported(int frequency) {
        ConsumerIrManager.CarrierFrequencyRange[] ranges = manager.getCarrierFrequencies();
        if (ranges == null || ranges.length == 0) return true;
        for (ConsumerIrManager.CarrierFrequencyRange range : ranges)
            if (frequency >= range.getMinFrequency() && frequency <= range.getMaxFrequency()) return true;
        return false;
    }

    public synchronized void setSignal(Signal value) { signal = value == null ? null : value.clone(); }
    public synchronized void transmit() { begin(false, 0); }
    public synchronized void startTransmitting() { begin(true, 0); }
    @Override public synchronized void startTransmitting(Signal value) { setSignal(value); begin(true, 0); }
    @Override public synchronized void transmit(Signal value) { setSignal(value); begin(false, 0); }
    @Override public synchronized void transmitFor(Signal value, long milliseconds) {
        setSignal(value); begin(true, milliseconds);
    }
    private void begin(boolean continuous, long milliseconds) {
        engine.stop();
        try {
            if (signal == null) throw new IllegalArgumentException("No signal selected");
            Signal microseconds = signal.clone().fix(corrector);
            IrDiagnostics.record("sourceIntroEntries=" + signal.getIntroLength() + " sourceRepeatEntries="
                    + (signal.getPattern().length - signal.getIntroLength()) + " sourceTotalUs="
                    + TransmissionPlan.sum(microseconds.getPattern()));
            TransmissionPlan plan = TransmissionPlan.fromMicroseconds(microseconds);
            engine.start(plan, continuous, milliseconds);
        } catch (RuntimeException e) { IrDiagnostics.record("ERROR " + e.getMessage()); }
    }
    public void stopTransmitting(boolean ignored) { engine.stop(); }
    public boolean hasTransmittedOnce() { return engine.hasSent(); }
    public void pause() { engine.stop(); }
}
