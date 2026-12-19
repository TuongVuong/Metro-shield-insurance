/*
 PremiumCoverage
 Metro Shield Auto Insurance Quote Tool
 Highest coverage level. Multiplier of 1.75.
 */
public class PremiumCoverage extends Coverage {

    // Calls the parent constructor with this level's name and multiplier.
    public PremiumCoverage() {
        super("Premium", 1.75);
    }

    // Overrides the parent method to return Premium's multiplier.
    @Override
    public double getMultiplier() {
        return 1.75;
    }
}
