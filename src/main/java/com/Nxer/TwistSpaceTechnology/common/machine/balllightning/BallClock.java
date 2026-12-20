package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

/** A scan may start the clock immediately. Once started, only round boundaries can accept work. */
public final class BallClock {

    private int phase = -1;
    private boolean processing;

    public int phase() {
        return phase;
    }

    public boolean processing() {
        return processing;
    }

    public int progress() {
        return processing ? phase % BallPower.ROUND : 0;
    }

    public boolean tick(boolean wake) {
        if (phase < 0) return wake;
        return ++phase % BallPower.ROUND == 0;
    }

    public void settle(boolean working) {
        processing = working;
        if (phase == BallPower.CYCLE || phase < 0) phase = working ? 0 : -1;
    }

    public void restore(int savedPhase, boolean working) {
        phase = savedPhase >= 0 && savedPhase < BallPower.CYCLE ? savedPhase : -1;
        processing = phase >= 0 && working;
    }
}
