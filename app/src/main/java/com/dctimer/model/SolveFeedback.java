package com.dctimer.model;

/** Times include penalties. Compare the same truncated units the timer displays. */
public final class SolveFeedback {
    public final long fasterBy, recordBy;
    private SolveFeedback(long fasterBy,long recordBy){
        this.fasterBy=fasterBy;
        this.recordBy=recordBy;
    }
    public static SolveFeedback compare(int raw,int penalty,long previous,long best,boolean milliseconds){
        if(raw<=0 || penalty<0 || penalty>1 || previous<=0 || best<=0)return null;
        int unit=milliseconds?1:10;
        long now=(raw+2000L*penalty)/unit;
        long delta=(previous/unit-now)*unit;
        return new SolveFeedback(delta,Math.max(0,(best/unit-now)*unit));
    }
    public static String seconds(long value,boolean milliseconds,boolean comma){
        long ms=Math.abs(value);
        String digits=Long.toString(1000+ms%1000).substring(1,milliseconds?4:3);
        return ms/1000+(comma?",":".")+digits;
    }
}
