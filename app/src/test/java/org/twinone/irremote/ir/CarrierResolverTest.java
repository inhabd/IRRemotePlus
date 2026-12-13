package org.twinone.irremote.ir;

import org.junit.Test;
import static org.junit.Assert.*;

public class CarrierResolverTest {
    @Test public void pronto38028MapsToDiscrete38000() {
        assertEquals(38000, CarrierResolver.resolve(38028, new int[][]{{38000,38000}}));
    }
    @Test public void supportedCarrierIsNeverRounded() {
        assertEquals(38028, CarrierResolver.resolve(38028, new int[][]{{38000,40000}}));
    }
    @Test public void nearestRangeBoundaryIsSelected() {
        assertEquals(38000, CarrierResolver.resolve(38028, new int[][]{{36000,36000},{37900,38000},{40000,40000}}));
    }
    @Test public void unknownRangesDeferToHal() {
        assertEquals(38028, CarrierResolver.resolve(38028, null));
        assertEquals(38028, CarrierResolver.resolve(38028, new int[0][]));
    }
    @Test(expected=IllegalArgumentException.class) public void differentCarrierBandIsRejected() {
        CarrierResolver.resolve(38028, new int[][]{{40000,40000}});
    }
    @Test(expected=IllegalArgumentException.class) public void adjustmentOutsideHalfPercentIsRejected() {
        CarrierResolver.resolve(38200, new int[][]{{38000,38000}});
    }
    @Test(expected=IllegalArgumentException.class) public void adjustmentOver200HzIsRejected() {
        CarrierResolver.resolve(100201, new int[][]{{100000,100000}});
    }
    @Test(expected=IllegalArgumentException.class) public void invalidRangesDoNotBypassValidation() {
        CarrierResolver.resolve(38028, new int[][]{{40000,38000},{0,50000}});
    }
}
