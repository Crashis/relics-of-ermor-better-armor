package cz.sturc.frostarmor;

/** Movement of the wings, advanced once per tick from what the wearer is doing. */
public final class Beat {
    private static final float TURN = (float) (Math.PI * 2);
    private float open, openOld, pull, phase, phaseOld, power, powerOld, bank, bankOld;
    private double lastSpeed;
    private int air;

    /** turn is the change of heading in degrees, positive to the right. */
    public void tick(boolean flying, boolean crouching, double vx, double vy, double vz, float turn) {
        openOld = open; phaseOld = phase; powerOld = power; bankOld = bank;
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        // As in vanilla, falling steeply tucks the wings in; a dive keeps them half swept instead of closed.
        float dive = vy < 0 && speed > 1e-4 ? (float) Math.pow(-vy / speed, 1.5) : 0;
        float target = flying ? 1 - .62f * dive : crouching ? .14f : 0;
        pull = pull * .55f + (target - open) * .13f;
        open = clamp(open + pull, 0, 1.06f);
        air = flying ? air + 1 : 0;
        // Strong beats after take off, while climbing and when a rocket pushes; a glide only sways.
        float effort = Math.max(air < 18 ? 1 : 0, Math.max(clamp((float) vy * 1.7f, 0, 1), clamp((float) (speed - lastSpeed) * 8, 0, 1)));
        lastSpeed = speed;
        power += ((flying ? (.12f + .88f * effort) * (1 - dive) : 0) - power) * .13f;
        phase += flying || power > .01f ? .2f + .2f * power : 0;
        if (phase > TURN) { phase -= TURN; phaseOld -= TURN; }
        bank += ((flying ? clamp(turn / 9, -1, 1) : 0) - bank) * .15f;
    }

    public Flight at(float partial) {
        float o = lerp(partial, openOld, open), b = lerp(partial, bankOld, bank);
        // The wing on the inside of a turn is drawn in.
        return new Flight(o * (1 - .2f * Math.max(0, -b)), o * (1 - .2f * Math.max(0, b)), lerp(partial, phaseOld, phase), lerp(partial, powerOld, power));
    }

    private static float lerp(float t, float a, float b) { return a + (b - a) * t; }
    private static float clamp(float v, float low, float high) { return Math.max(low, Math.min(high, v)); }
}
