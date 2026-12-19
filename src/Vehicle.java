import java.time.LocalDate;

/*
 Vehicle
 Metro Shield Auto Insurance Quote Tool
 The car being insured. Cleans up the make and model and checks the
 year and value, throwing IllegalArgumentException when they are invalid.
 */
public class Vehicle {

    private static final int OLDEST_YEAR = 1900;

    private int year;
    private String make;
    private String model;
    private double estimatedValue;

    public Vehicle(int year, String make, String model, double estimatedValue) {
        this.year = year;
        this.make = capitalize(make);
        this.model = capitalize(model);
        this.estimatedValue = estimatedValue;

        if (this.make.isEmpty() || this.model.isEmpty()) {
            throw new IllegalArgumentException("Vehicle make and model cannot be blank.");
        }
        if (!validateYear()) {
            throw new IllegalArgumentException("Vehicle year must be between " + OLDEST_YEAR + " and "
                    + (LocalDate.now().getYear() + 1) + ".");
        }
        if (!validateValue()) {
            throw new IllegalArgumentException("Estimated vehicle value must be greater than $0.");
        }
    }

    /*
     Trims the text and makes the first letter uppercase, e.g. " honda " -> "Honda".
     The rest of the word is left alone so names like "BMW" or "RAV4" stay intact.
     */
    private static String capitalize(String text) {
        String cleaned = text.trim();
        if (cleaned.isEmpty()) {
            return cleaned;
        }
        return cleaned.substring(0, 1).toUpperCase() + cleaned.substring(1);
    }

    // True when the year is 1900 through next year (dealers sell next year's models).
    public boolean validateYear() {
        int currentYear = LocalDate.now().getYear();
        return year >= OLDEST_YEAR && year <= currentYear + 1;
    }

    // True when the car is worth more than zero dollars.
    public boolean validateValue() {
        return estimatedValue > 0;
    }

    @Override
    public String toString() {
        return String.format("%d %s %s\nValue: $%,.2f", year, make, model, estimatedValue);
    }

    public int getYear() {
        return year;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public double getEstimatedValue() {
        return estimatedValue;
    }
}
