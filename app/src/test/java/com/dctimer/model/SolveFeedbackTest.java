package com.dctimer.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class SolveFeedbackTest {
    @Test public void firstAndDnfNeverCelebrate(){
        assertNull(SolveFeedback.compare(12340,0,0,0,false));
        assertNull(SolveFeedback.compare(8000,2,12000,10000,false));
        assertNull(SolveFeedback.compare(0,0,12000,10000,false));
    }
    @Test public void betterThanLastNotAlwaysPb(){
        SolveFeedback result=SolveFeedback.compare(11340,0,12500,10900,false);
        assertEquals(1160,result.fasterBy);assertEquals(0,result.recordBy);
    }
    @Test public void pbComparedWithAllTimeBest(){
        SolveFeedback result=SolveFeedback.compare(9820,0,12000,10000,false);
        assertEquals(2180,result.fasterBy);assertEquals(180,result.recordBy);
    }
    @Test public void penaltyCanReverseTheDirection(){
        SolveFeedback result=SolveFeedback.compare(9000,1,10670,10000,false);
        assertEquals(-330,result.fasterBy);assertEquals(0,result.recordBy);
    }
    @Test public void tieUsesVisiblePrecision(){
        SolveFeedback result=SolveFeedback.compare(10001,0,10009,10005,false);
        assertEquals(0,result.fasterBy);assertEquals(0,result.recordBy);
        result=SolveFeedback.compare(10001,0,10009,10005,true);
        assertEquals(8,result.fasterBy);assertEquals(4,result.recordBy);
        assertEquals(0,SolveFeedback.compare(10005,0,10560,10005,true).recordBy);
    }
    @Test public void exactDecimals(){
        assertEquals("0.01",SolveFeedback.seconds(10,false,false));
        assertEquals("0,004",SolveFeedback.seconds(-4,true,true));
        assertEquals("65.50",SolveFeedback.seconds(65500,false,false));
    }
}
