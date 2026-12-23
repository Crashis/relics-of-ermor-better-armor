package cz.sturc.frostarmor;

/** Added to the horse's render state: the look this frame shows instead of the vanilla horse, or null. */
public interface SteedState {
    Look frostarmor$steed();
    void frostarmor$steed(Look look);
}
