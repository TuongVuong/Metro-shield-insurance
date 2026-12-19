/*
 StandardCoverage
 Metro Shield Auto Insurance Quote Tool
 Middle coverage level. Multiplier of 1.35.
 */
public class StandardCoverage extends Coverage {

    // Calls the parent constructor with this level's name and multiplier.
    public StandardCoverage() {
        super("Standard", 1.35);
    }

    // Overrides the parent method to return Standard's multiplier.
    @Override
    public double getMultiplier() {
        return 1.35;
    }
}
