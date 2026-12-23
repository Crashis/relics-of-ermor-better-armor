package cz.sturc.frostarmor;

/** How the wings stand in one frame: 0 folded to 1 spread for each side of the wearer, phase of the beat and its power. */
public record Flight(float left, float right, float phase, float power) {
    public static final Flight FOLDED = new Flight(0, 0, 0, 0);

    /** Kept by the entity's elytra animation. */
    public interface Source { Flight frostarmor$flight(float partialTick); }
    /** Kept by the render state. */
    public interface Holder { Flight frostarmor$flight(); void frostarmor$flight(Flight flight); }
}
