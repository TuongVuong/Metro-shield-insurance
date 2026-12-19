import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

/*
 SurchargeConfig
 Metro Shield Auto Insurance Quote Tool
 Holds the ten rates Quote needs. Sets the defaults, then reads config.txt
 so the office can change a price without changing the code.
 */
public class SurchargeConfig {

    // Name of the rate file that sits in the project folder
    private static final String CONFIG_FILE = "config.txt";

    // Starting price before any adjustments
    private double basePremium;

    // Age rates are stored as decimals: 0.15 = 15% surcharge, 0.10 = 10% discount
    private double ageUnder25Surcharge;
    private double ageOver60Discount;

    // Driving record fees are charged once per accident or violation
    private double accidentFee;
    private double violationFee;

    // Flat yearly add-on fees (added after the coverage multiplier)
    private double roadsideAssistanceFee;
    private double rentalCarFee;

    // Processing fees for plans with more than one payment (Annual has none)
    private double semiAnnualFee;
    private double quarterlyFee;
    private double monthlyFee;

    /*
     I set the ten defaults before I read config.txt. If the file has
     BASE_PREMIUM=900, I want the quote to start at $900, and setting the
     defaults last would put the base right back at $850. Setting them first
     also gives me a price to use if the file is missing.
     */
    public SurchargeConfig() {
        basePremium = 850.0;
        ageUnder25Surcharge = 0.15;
        ageOver60Discount = 0.10;
        accidentFee = 200.0;
        violationFee = 75.0;
        roadsideAssistanceFee = 50.0;
        rentalCarFee = 75.0;
        semiAnnualFee = 25.0;
        quarterlyFee = 50.0;
        monthlyFee = 75.0;

        readConfigFile(CONFIG_FILE);
    }

    /*
     I open the rate file once and work through it one line at a time.
     I skip blanks and # comments, split each entry at the equals sign and
     use a switch to match the key to its rate. If the first line is
     BASE_PREMIUM=abc and the next is ACCIDENT_FEE=250, catching the
     NumberFormatException on that first line lets me keep the $850 base
     and still pick up the $250 fee. When I reach the end, I close the reader.
     */
    public void readConfigFile(String filename) {
        BufferedReader reader = null;
        int ratesLoaded = 0;

        try {
            reader = new BufferedReader(new FileReader(filename));
            String line = reader.readLine();

            // readLine() returns null once there are no lines left
            while (line != null) {
                line = line.trim();

                // I only work on lines that are not blank and not a # comment
                if (!line.isEmpty() && !line.startsWith("#")) {
                    String[] keyAndValue = line.split("=");

                    // A usable entry has exactly one key and one value
                    if (keyAndValue.length != 2) {
                        System.out.println("Skipping line with no key=value pair: " + line);
                    } else {
                        String key = keyAndValue[0].trim().toUpperCase();
                        String value = keyAndValue[1].trim();

                        try {
                            double rate = Double.parseDouble(value);

                            if (rate < 0) {
                                System.out.println("Skipping negative rate for " + key + ": " + value);
                            } else {
                                boolean knownKey = true;

                                // Match the key to its rate
                                switch (key) {
                                    case "BASE_PREMIUM":
                                        basePremium = rate;
                                        break;
                                    case "AGE_UNDER_25_SURCHARGE":
                                        ageUnder25Surcharge = rate;
                                        break;
                                    case "AGE_OVER_60_DISCOUNT":
                                        ageOver60Discount = rate;
                                        break;
                                    case "ACCIDENT_FEE":
                                        accidentFee = rate;
                                        break;
                                    case "VIOLATION_FEE":
                                        violationFee = rate;
                                        break;
                                    case "ROADSIDE_ASSISTANCE":
                                        roadsideAssistanceFee = rate;
                                        break;
                                    case "RENTAL_CAR_COVERAGE":
                                        rentalCarFee = rate;
                                        break;
                                    case "SEMI_ANNUAL_FEE":
                                        semiAnnualFee = rate;
                                        break;
                                    case "QUARTERLY_FEE":
                                        quarterlyFee = rate;
                                        break;
                                    case "MONTHLY_FEE":
                                        monthlyFee = rate;
                                        break;
                                    default:
                                        // I report a typo like ACIDENT_FEE instead of silently ignoring it
                                        knownKey = false;
                                        break;
                                }

                                if (knownKey) {
                                    ratesLoaded += 1;
                                } else {
                                    System.out.println("Skipping unknown key: " + key);
                                }
                            }
                        } catch (NumberFormatException e) {
                            // Example: BASE_PREMIUM=abc keeps the $850 default
                            System.out.println("Skipping invalid number for " + key + ": " + value);
                        }
                    }
                }

                line = reader.readLine();
            }

            System.out.println("Loaded " + ratesLoaded + " rate(s) from " + filename + ".");
        } catch (FileNotFoundException e) {
            // No file at all: I use all ten of my defaults
            System.out.println(filename + " not found. Using all ten default rates.");
        } catch (IOException e) {
            // The read stopped partway: I keep the values I already loaded
            System.out.println("Error reading " + filename + ": " + e.getMessage()
                    + ". Keeping the rates loaded so far.");
        } finally {
            // I close the reader whether or not the read finished cleanly
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    System.out.println("Could not close " + filename + ": " + e.getMessage());
                }
            }
        }
    }

    // ---------- Getters (Quote reads each rate here; none of them take arguments) ----------

    // Starting premium, $850 by default
    public double getBasePremium() {
        return basePremium;
    }

    // Under-25 surcharge as a decimal (0.15 adds $127.50 to an $850 base).
    public double getAgeUnder25Surcharge() {
        return ageUnder25Surcharge;
    }

    // Over-60 discount as a decimal (0.10 takes $85.00 off an $850 base).
    public double getAgeOver60Discount() {
        return ageOver60Discount;
    }

    // Fee charged for each accident the driver reports.
    public double getAccidentFee() {
        return accidentFee;
    }

    // Fee charged for each traffic violation the driver reports.
    public double getViolationFee() {
        return violationFee;
    }

    // Yearly price of the Roadside Assistance add-on.
    public double getRoadsideAssistanceFee() {
        return roadsideAssistanceFee;
    }

    // Yearly price of the Rental Car Coverage add-on.
    public double getRentalCarFee() {
        return rentalCarFee;
    }

    // Processing fee for the two-payment Semi-Annual plan.
    public double getSemiAnnualFee() {
        return semiAnnualFee;
    }

    // Processing fee for the four-payment Quarterly plan.
    public double getQuarterlyFee() {
        return quarterlyFee;
    }

    // Processing fee for the twelve-payment Monthly plan.
    public double getMonthlyFee() {
        return monthlyFee;
    }
}
