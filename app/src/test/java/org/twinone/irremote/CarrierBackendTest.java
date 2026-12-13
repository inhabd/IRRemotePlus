package org.twinone.irremote;

import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.os.Looper;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implements;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.RealObject;
import org.twinone.irremote.ir.Signal;
import org.twinone.irremote.ir.SignalFactory;
import org.twinone.irremote.ir.SignalCorrector;
import org.twinone.irremote.ir.io.Transmitter;
import org.twinone.irremote.ir.io.IrDiagnostics;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=28, shadows=CarrierBackendTest.DiscreteCarrierHardware.class)
public class CarrierBackendTest {
    @Implements(ConsumerIrManager.class)
    public static class DiscreteCarrierHardware {
        @RealObject ConsumerIrManager manager;
        @Implementation protected void __constructor__(Context context) { }
        static final CountDownLatch called = new CountDownLatch(1);
        static int frequency;
        static int[] pattern;
        static Thread thread;
        @Implementation public boolean hasIrEmitter() { return true; }
        @Implementation public ConsumerIrManager.CarrierFrequencyRange[] getCarrierFrequencies() {
            return new ConsumerIrManager.CarrierFrequencyRange[]{manager.new CarrierFrequencyRange(38000,38000)};
        }
        @Implementation public void transmit(int hz, int[] input) {
            if (hz != 38000) throw new IllegalArgumentException("Fake HAL supports only 38000 Hz");
            frequency = hz; pattern = input.clone(); thread = Thread.currentThread(); called.countDown();
        }
    }

    @Test public void importedProntoActuallyReachesHalWithSupportedCarrierOffMainThread() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        Signal raw = SignalFactory.parse("0000 006d 0001 0000 0015 0100");
        int[] expected = raw.clone().fix(new SignalCorrector(context)).getPattern();
        Transmitter transmitter = Transmitter.getInstance(context);
        assertNotNull(transmitter);
        assertTrue(transmitter instanceof org.twinone.irremote.ir.io.KitKatTransmitter);
        transmitter.transmit(raw);
        assertTrue("No HAL call after Pronto parse", DiscreteCarrierHardware.called.await(5, TimeUnit.SECONDS));
        assertEquals(38000, DiscreteCarrierHardware.frequency);
        // Carrier adjustment must not rescale the already converted envelope timings.
        assertArrayEquals(Arrays.copyOf(expected, expected.length-1), DiscreteCarrierHardware.pattern);
        assertNotSame(Looper.getMainLooper().getThread(), DiscreteCarrierHardware.thread);
        assertEquals("IRRemotePlus-IR", DiscreteCarrierHardware.thread.getName());
        assertTrue(IrDiagnostics.report().contains("requestedHz=38028 actualHz=38000"));
        for (int i=0;i<300;i++) IrDiagnostics.record("noise " + i);
        assertTrue(IrDiagnostics.report().contains("lastCarrier=requestedHz=38028 actualHz=38000"));
        assertTrue(IrDiagnostics.report().contains("carrierRanges=38000..38000"));
        transmitter.pause();
    }
}
