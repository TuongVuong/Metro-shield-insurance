/*
 BasicCoverage
 Metro Shield Auto Insurance Quote Tool
 Lowest coverage level. Multiplier of 1.0 (no markup).
 */
public class BasicCoverage extends Coverage {

    // Calls the parent constructor with this level's name and multiplier.
    public BasicCoverage() {
        super("Basic", 1.0);
    }

    // Overrides the parent method to return Basic's multiplier.
    @Override
    public double getMultiplier() {
        return 1.0;
    }
}
