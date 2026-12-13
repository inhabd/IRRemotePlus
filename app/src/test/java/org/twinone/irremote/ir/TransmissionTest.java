package org.twinone.irremote.ir;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class TransmissionTest {
    static Signal microseconds(Signal raw) {
        int[] p = raw.getPattern().clone();
        for (int i = 0; i < p.length; i++) p[i] = Math.round(p[i] * 1000000f / raw.getFrequency());
        Signal s = new Signal(raw.getFrequency(), p); s.setIntroLength(raw.getIntroLength()); return s;
    }
    static TransmissionPlan lg() throws Exception {
        String code = new String(Files.readAllBytes(Paths.get("src/main/assets/db/TV/LG/b_17.button")), "UTF-8");
        return TransmissionPlan.fromMicroseconds(microseconds(SignalFactory.parse(code)));
    }
    static final class Fake implements TransmissionEngine.Driver {
        long now;
        final PriorityQueue<Task> tasks = new PriorityQueue<>(Comparator.comparingLong(t -> t.at));
        final List<Long> starts = new ArrayList<>();
        final List<int[]> frames = new ArrayList<>();
        final List<String> log = new ArrayList<>();
        boolean fail;
        long extraLatency;
        Runnable duringSend;
        public long nowUs() { return now; }
        public void schedule(Runnable r, long delay) { tasks.add(new Task(now + delay, r)); }
        public void send(int frequency, int[] p) {
            starts.add(now); frames.add(p);
            if (duringSend != null) { Runnable r = duringSend; duringSend = null; r.run(); }
            if (fail) throw new IllegalStateException("fake HAL failure");
            now += TransmissionPlan.sum(p) + extraLatency;
        }
        public void diagnostic(String s) { log.add(s); }
        void next() { Task t = tasks.remove(); now = Math.max(now, t.at); t.run.run(); }
        void drain() { int watchdog = 1000; while (!tasks.isEmpty() && watchdog-- > 0) next(); assertTrue(watchdog > 0); }
    }
    static final class Task { long at; Runnable run; Task(long a, Runnable r) { at = a; run = r; } }

    @Test public void lgDatabaseBecomesShortNecFrames() throws Exception {
        TransmissionPlan p = lg();
        assertTrue(p.protocol.startsWith("NEC32"));
        assertEquals(67, p.first.length); assertTrue(TransmissionPlan.sum(p.first) < 70000);
        assertArrayEquals(new int[]{9000,2250,560}, p.repeat);
        assertEquals(108000, p.firstPeriodUs); assertEquals(108000, p.repeatPeriodUs);
    }
    @Test public void durationMatrixHasCorrectCadence() throws Exception {
        int[] durations = {100,324,540,1000,1500,1870};
        StringBuilder csv = new StringBuilder("simulation,duration_ms,frame_index,start_us,payload_us,kind\n");
        for (int ms : durations) {
            Fake f = new Fake(); new TransmissionEngine(f).start(lg(), true, ms); f.drain();
            assertEquals((ms * 1000 + 107999) / 108000, f.frames.size());
            for (int i = 0; i < f.starts.size(); i++) assertEquals(i * 108000L, (long)f.starts.get(i));
            for (int i = 1; i < f.frames.size(); i++) assertArrayEquals(new int[]{9000,2250,560}, f.frames.get(i));
            for (int i = 0; i < f.starts.size(); i++) csv.append("fake_driver,").append(ms).append(',').append(i)
                    .append(',').append(f.starts.get(i)).append(',').append(TransmissionPlan.sum(f.frames.get(i)))
                    .append(',').append(i == 0 ? "intro" : "repeat").append('\n');
            if (ms == 1870) {
                Files.createDirectories(Paths.get("build/reports"));
                Files.write(Paths.get("build/reports/simulated-1870ms-diagnostics.txt"), f.log, java.nio.charset.StandardCharsets.UTF_8);
            }
        }
        Files.write(Paths.get("build/reports/simulated-nec-cadence.csv"), csv.toString().getBytes("UTF-8"));
    }
    @Test public void releaseBeforeWorkerSendsNothing() throws Exception {
        Fake f = new Fake(); TransmissionEngine e = new TransmissionEngine(f);
        e.start(lg(), true, 0); e.stop(); f.drain(); assertEquals(0, f.frames.size());
    }
    @Test public void normalTapReleasePreservesExactlyOneQueuedIntro() throws Exception {
        Fake f=new Fake(); TransmissionEngine e=new TransmissionEngine(f);
        e.start(lg(),true,0); e.finishTap(); f.drain(); assertEquals(1,f.frames.size());
    }
    @Test public void normalTapReleaseDuringHalDoesNotDuplicateIntro() throws Exception {
        Fake f=new Fake(); TransmissionEngine e=new TransmissionEngine(f);
        f.duringSend=e::finishTap; e.start(lg(),true,0); f.drain(); assertEquals(1,f.frames.size());
    }
    @Test public void normalTapReleaseAfterIntroCancelsQueuedRepeats() throws Exception {
        Fake f=new Fake(); TransmissionEngine e=new TransmissionEngine(f);
        e.start(lg(),true,0); f.next(); e.finishTap(); f.drain(); assertEquals(1,f.frames.size());
    }
    @Test public void cancelAfterNormalReleaseStillInvalidatesPendingIntro() throws Exception {
        Fake f=new Fake(); TransmissionEngine e=new TransmissionEngine(f);
        e.start(lg(),true,0); e.finishTap(); e.stop(); f.drain(); assertEquals(0,f.frames.size());
    }
    @Test public void newCommandSupersedesAnUnsentReleasedTap() throws Exception {
        Fake f=new Fake(); TransmissionEngine e=new TransmissionEngine(f);
        e.start(lg(),true,0); e.finishTap(); e.start(lg(),false,0); f.drain(); assertEquals(1,f.frames.size());
    }
    @Test public void releaseDuringHalCannotResurrectRepeat() throws Exception {
        Fake f = new Fake(); TransmissionEngine e = new TransmissionEngine(f);
        f.duringSend = e::stop; e.start(lg(), true, 0); f.drain(); assertEquals(1, f.frames.size());
    }
    @Test public void releaseAfterIntroCancelsQueuedRepeat() throws Exception {
        Fake f = new Fake(); TransmissionEngine e = new TransmissionEngine(f);
        e.start(lg(), true, 0); f.next(); e.stop(); f.drain(); assertEquals(1, f.frames.size());
    }
    @Test public void newCommandInvalidatesOldQueuedCommand() throws Exception {
        Fake f = new Fake(); TransmissionEngine e = new TransmissionEngine(f);
        e.start(lg(), true, 0); e.start(lg(), false, 0); f.drain(); assertEquals(1, f.frames.size());
    }
    @Test public void halFailureStopsAndReports() throws Exception {
        Fake f = new Fake(); f.fail = true; TransmissionEngine e = new TransmissionEngine(f);
        e.start(lg(), true, 0); f.drain(); assertEquals(1, f.frames.size());
        assertTrue(f.log.stream().anyMatch(s -> s.contains("fake HAL failure")));
    }
    @Test public void slowHalNeverOverlapsOrQueuesCatchupFrames() throws Exception {
        Fake f = new Fake(); f.extraLatency = 160000;
        new TransmissionEngine(f).start(lg(), true, 1000); f.drain();
        for (int i = 1; i < f.starts.size(); i++)
            assertTrue(f.starts.get(i) - f.starts.get(i-1) >= 160000 + TransmissionPlan.sum(f.frames.get(i-1)));
    }
    @Test public void unknownProtocolWithoutRepeatSendsOnce() {
        Fake f = new Fake(); Signal s = new Signal(38000, new int[]{500,500,500,20000});
        new TransmissionEngine(f).start(TransmissionPlan.fromMicroseconds(s), true, 1500); f.drain();
        assertEquals(1, f.frames.size());
    }
    @Test public void explicitProntoSectionsSurviveParseExportClone() {
        String code = "0000 006d 0002 0001 0015 0016 0015 0100 0015 0200";
        Signal s = SignalFactory.parse("  " + code.replace(" ", " \n\t") + "  ");
        assertEquals(4, s.getIntroLength());
        assertEquals(code, SignalFactory.toPronto(s.clone()));
        TransmissionPlan p = TransmissionPlan.fromMicroseconds(microseconds(s));
        assertEquals(3, p.first.length); assertEquals(1, p.repeat.length);
    }
    @Test public void explicitProntoCadenceIncludesTrailingSpace() {
        Signal s = new Signal(38000, new int[]{1000,1000,500,20000,800,30000}); s.setIntroLength(4);
        Fake f = new Fake(); new TransmissionEngine(f).start(TransmissionPlan.fromMicroseconds(s), true, 100); f.drain();
        assertEquals(Arrays.asList(0L,22500L,53300L,84100L), f.starts);
        assertArrayEquals(new int[]{800}, f.frames.get(1));
    }
    @Test public void repeatOnlyProntoStartsWithRepeat() {
        Signal s = new Signal(38000, new int[]{500,20000}); s.setIntroLength(0);
        Fake f = new Fake(); new TransmissionEngine(f).start(TransmissionPlan.fromMicroseconds(s), true, 50); f.drain();
        assertEquals(Arrays.asList(0L,20500L,41000L), f.starts);
    }
    @Test public void watchdogBoundsLostRelease() throws Exception {
        Fake f = new Fake(); new TransmissionEngine(f).start(lg(), true, 0); f.drain();
        assertTrue(f.starts.get(f.starts.size()-1) < 30000000);
        assertEquals(278, f.frames.size());
    }
    @Test(expected=IllegalArgumentException.class) public void malformedProntoRejected() {
        SignalFactory.parse("0000 006d 0002 0001 0015 0016");
    }
    @Test(expected=IllegalArgumentException.class) public void zeroCarrierRejected() {
        SignalFactory.parse("0000 0000 0001 0000 0015 0016");
    }
    @Test(expected=IllegalArgumentException.class) public void oversizePayloadRejected() {
        TransmissionPlan.fromMicroseconds(new Signal(38000, new int[]{2000000,1000}));
    }
    @Test public void globalCacheLegacyRoundTrip() {
        String input = "38000,342,171,21,21";
        assertEquals(input, SignalFactory.toGlobalCache(SignalFactory.parse(input)));
    }

    @Test public void jsonAndTxtLayoutsRoundTripWithoutReorganization() {
        String fixture = "{\"name\":\"Custom LG\",\"details\":{\"w\":1080,\"h\":2200,\"organize\":false,\"marginLeft\":13},"
                + "\"buttons\":[{\"id\":17,\"uid\":93,\"text\":\"One\",\"code\":\"0000 006d 0001 0001 0015 0100 0015 0200\","
                + "\"x\":27.5,\"y\":98,\"w\":231,\"h\":105,\"r\":12,\"bg\":8,\"fg\":23,\"ts\":19}]}";
        org.twinone.irremote.components.Remote r = org.twinone.irremote.components.Remote.deserialize(fixture);
        org.twinone.irremote.components.Remote round = org.twinone.irremote.components.Remote.deserialize(r.serialize());
        com.google.gson.JsonObject expected = new com.google.gson.JsonParser().parse(fixture).getAsJsonObject();
        com.google.gson.JsonObject actual = new com.google.gson.JsonParser().parse(round.serialize()).getAsJsonObject();
        for (String key : new String[]{"details", "buttons"}) {
            com.google.gson.JsonObject e = key.equals("buttons") ? expected.getAsJsonArray(key).get(0).getAsJsonObject() : expected.getAsJsonObject(key);
            com.google.gson.JsonObject a = key.equals("buttons") ? actual.getAsJsonArray(key).get(0).getAsJsonObject() : actual.getAsJsonObject(key);
            for (java.util.Map.Entry<String, com.google.gson.JsonElement> field : e.entrySet()) assertEquals(field.getValue(), a.get(field.getKey()));
        }
        assertEquals(r.serialize(), round.serialize());
        assertEquals(93, round.buttons.get(0).uid); assertEquals(27.5, round.buttons.get(0).x, 0.001);
        assertFalse(round.details.organize); assertEquals(2, round.buttons.get(0).getSignal().getIntroLength());
    }

    @Test public void bundledLgDigitsRemainImportable() throws Exception {
        for (int id = 16; id <= 25; id++) {
            String code = new String(Files.readAllBytes(Paths.get("src/main/assets/db/TV/LG/b_" + id + ".button")), "UTF-8");
            Signal s = SignalFactory.parse(code);
            assertArrayEquals(s.getPattern(), SignalFactory.parse(SignalFactory.toPronto(s)).getPattern());
            assertTrue(TransmissionPlan.fromMicroseconds(microseconds(s)).protocol.startsWith("NEC32"));
        }
    }
}
