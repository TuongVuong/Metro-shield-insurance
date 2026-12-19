/*
 Coverage
 Metro Shield Auto Insurance Quote Tool
 Parent class for the three coverage levels. Each level stores its
 name and price multiplier, so Quote only calls getMultiplier().
 */
public class Coverage {

    // Protected so the child classes (BasicCoverage, etc.) can use them
    protected String coverageType;
    protected double multiplier;

    /*
     Sets the coverage name and its multiplier.
     Called by each child class through super(...).
     */
    public Coverage(String coverageType, double multiplier) {
        this.coverageType = coverageType;
        this.multiplier = multiplier;
    }

    /* Returns the multiplier (each child class overrides this). */
    public double getMultiplier() {
        return multiplier;
    }

    /* Returns the coverage name, like "Standard". */
    public String getCoverageType() {
        return coverageType;
    }
}
