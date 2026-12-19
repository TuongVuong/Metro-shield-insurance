/*
 Customer
 Metro Shield Auto Insurance Quote Tool
 The driver applying for the quote. Checks age, state and license, and
 throws IllegalArgumentException with a message InsuranceApp can show.
 */
public class Customer {

    private static final int MIN_AGE = 16;
    private static final int MAX_AGE = 100;
    private static final int LICENSE_LENGTH = 8;

    private String name;
    private int age;
    private String licenseNumber;
    private String state;
    private String address;
    private int accidents;
    private int violations;

    //Constructor 1: full applicant record (used by the quote tool).
    public Customer(String name, int age, String licenseNumber, String state,
                    String address, int accidents, int violations) {
        this.name = name.trim();
        this.age = age;
        this.licenseNumber = licenseNumber.trim().toUpperCase();
        this.state = state.trim().toUpperCase();
        this.address = address.trim();
        this.accidents = accidents;
        this.violations = violations;

        validateAll(true);
    }

    /*
     Constructor 2: quick record with only name, age, and state.
     License and address default to "Not Provided"; driving history to zero.
     */
    public Customer(String name, int age, String state) {
        this.name = name.trim();
        this.age = age;
        this.state = state.trim().toUpperCase();
        this.licenseNumber = "Not Provided";
        this.address = "Not Provided";
        this.accidents = 0;
        this.violations = 0;

        validateAll(false);
    }

    /*
     Runs the validation methods and throws if any of them fail.
     The license is only checked when one was actually provided.
     */
    private void validateAll(boolean checkLicense) {
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be blank.");
        }
        if (!validateAge()) {
            throw new IllegalArgumentException("Age must be between " + MIN_AGE + " and " + MAX_AGE + ".");
        }
        if (!validateState()) {
            throw new IllegalArgumentException("State must be TX, LA, or OK.");
        }
        if (checkLicense && !validateLicense()) {
            throw new IllegalArgumentException("Driver's license must be exactly " + LICENSE_LENGTH
                    + " letters or digits (example: TX123456).");
        }
        if (accidents < 0 || violations < 0) {
            throw new IllegalArgumentException("Accidents and violations cannot be negative.");
        }
    }

    //True when the driver is 16 to 100 years old (inclusive).
    public boolean validateAge() {
        return age >= MIN_AGE && age <= MAX_AGE;
    }

    // True when the state is one Metro Shield writes policies in.
    public boolean validateState() {
        switch (state) {
            case "TX":
            case "LA":
            case "OK":
                return true;
            default:
                return false;
        }
    }

    // True when the license is exactly 8 characters and all letters or digits.
    public boolean validateLicense() {
        if (licenseNumber.length() != LICENSE_LENGTH) {
            return false;
        }
        for (int i = 0; i < licenseNumber.length(); i++) {
            if (!Character.isLetterOrDigit(licenseNumber.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // Turns the two-letter code into the full state name for display.
    public String getStateName() {
        switch (state) {
            case "TX":
                return "Texas";
            case "LA":
                return "Louisiana";
            case "OK":
                return "Oklahoma";
            default:
                return state;
        }
    }

    @Override
    public String toString() {
        return String.format("%-12s%s\n%-12s%d\n%-12s%s\n%-12s%s\n%-12s%s\n%-12s%d\n%-12s%d",
                "Name:", name,
                "Age:", age,
                "License:", licenseNumber,
                "State:", getStateName(),
                "Address:", address,
                "Accidents:", accidents,
                "Violations:", violations);
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getState() {
        return state;
    }

    public String getAddress() {
        return address;
    }

    public int getAccidents() {
        return accidents;
    }

    public int getViolations() {
        return violations;
    }
}
