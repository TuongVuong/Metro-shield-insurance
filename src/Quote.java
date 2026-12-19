import java.time.LocalDateTime;

/*
 Quote
 Metro Shield Auto Insurance Quote Tool
 Calculates the total annual premium, creates the policy number and
 builds the quote summary that InsuranceApp shows and saves.
 */
public class Quote {

    // Instance fields (one set per quote)
    private Customer customer;
    private Vehicle vehicle;
    private Coverage coverage;
    private String[] addOns;
    private String paymentPlan;
    private double totalPremium;
    private String policyNumber;
    private LocalDateTime quoteDate;

    // Each step of the math is saved so the summary can show the breakdown
    private double basePremium;
    private double ageAdjustment;     // + surcharge or - discount
    private double accidentCharge;
    private double violationCharge;
    private double beforeMultiplier;          // before the coverage multiplier
    private double afterMultiplier;   // after the coverage multiplier
    private double roadsideFee;
    private double rentalFee;
    private double paymentPlanFee;

    // Static field (one counter shared by every quote) 
    private static int policyCounter = 1000;

    // Constructor 1: full quote with add-ons and a chosen payment plan.
    public Quote(Customer customer, Vehicle vehicle, Coverage coverage,
                 String[] addOns, String paymentPlan, SurchargeConfig config) {
        this.customer = customer;
        this.vehicle = vehicle;
        this.coverage = coverage;
        this.addOns = addOns;
        this.paymentPlan = paymentPlan;
        this.quoteDate = LocalDateTime.now();

        calculatePremium(config);
        this.policyNumber = generatePolicyNumber();
    }

    // Constructor 2: quick quote with no add-ons, paid annually.
    public Quote(Customer customer, Vehicle vehicle, Coverage coverage,
                 SurchargeConfig config) {
        this.customer = customer;
        this.vehicle = vehicle;
        this.coverage = coverage;
        this.addOns = new String[0];   // empty list = no add-on fees
        this.paymentPlan = "Annual";   // annual has no processing fee
        this.quoteDate = LocalDateTime.now();

        calculatePremium(config);
        this.policyNumber = generatePolicyNumber();
    }

    /*
     calculatePremium is the process and order of operations of the
     calculation. Step by step the order is: base -> age ->
     accidents/violations -> coverage multiplier -> add-ons -> payment plan fee.
     */
    public void calculatePremium(SurchargeConfig config) {
        basePremium = config.getBasePremium();
        double premium = basePremium;

        // STEP 1: Age adjustment (based on the base premium)
        int age = customer.getAge();
        if (age < 25) {
            ageAdjustment = basePremium * config.getAgeUnder25Surcharge();
        } else if (age > 60) {
            ageAdjustment = -(basePremium * config.getAgeOver60Discount());
        } else {
            ageAdjustment = 0;
        }
        premium += ageAdjustment;

        // STEP 2: Driving record
        accidentCharge = customer.getAccidents() * config.getAccidentFee();
        violationCharge = customer.getViolations() * config.getViolationFee();
        premium += accidentCharge;
        premium += violationCharge;
        beforeMultiplier = premium;

        // STEP 3: Coverage multiplier (Basic 1.0, Standard 1.35, Premium 1.75)
        premium *= coverage.getMultiplier();
        afterMultiplier = premium;

        // STEP 4: Any add-on is a flat yearly fee, so it needs to be added
        // to the total after the multiplier is applied
        roadsideFee = 0;
        rentalFee = 0;
        for (int i = 0; i < addOns.length; i++) {
            switch (addOns[i]) {
                case "Roadside Assistance":
                    roadsideFee = config.getRoadsideAssistanceFee();
                    premium += roadsideFee;
                    break;
                case "Rental Car Coverage":
                    rentalFee = config.getRentalCarFee();
                    premium += rentalFee;
                    break;
                default:
                    // Unknown add-on name: no charge
                    break;
            }
        }

        // STEP 5: Payment plan processing fee (more installments = more fee)
        switch (paymentPlan) {
            case "Semi-Annual":
                paymentPlanFee = config.getSemiAnnualFee();
                break;
            case "Quarterly":
                paymentPlanFee = config.getQuarterlyFee();
                break;
            case "Monthly":
                paymentPlanFee = config.getMonthlyFee();
                break;
            default:
                paymentPlanFee = 0;   // Annual = one payment, no fee
                break;
        }
        premium += paymentPlanFee;

        totalPremium = premium;
    }

    /*
     generatePolicyNumber generates the 1 of 1 unique policy number in
     "MS" + date/time + the shared counter format. Static because the
     counter belongs to the whole program and not just one quote.
     */
    public static String generatePolicyNumber() {
        LocalDateTime now = LocalDateTime.now();
        // Seconds are included so two runs in the same minute never share a number
        String number = String.format("MS%d%02d%02d%02d%02d%02d%d",
                now.getYear(), now.getMonthValue(), now.getDayOfMonth(),
                now.getHour(), now.getMinute(), now.getSecond(), policyCounter);
        policyCounter += 1;   // next quote gets the next number
        return number;
    }

    // Converts a state code to its full name for the summary.
    private String fullStateName(String code) {
        switch (code) {
            case "TX": return "Texas";
            case "LA": return "Louisiana";
            case "OK": return "Oklahoma";
            default:   return code;
        }
    }

    /*
     Builds the quote date as "April 28, 2026 2:30:22 PM" using the
     LocalDateTime getters, a month-name array, and a 12-hour clock.
     */
    private String formatQuoteDate() {
        String[] monthNames = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

        int hour = quoteDate.getHour();
        String amPm = "AM";
        if (hour >= 12) {
            amPm = "PM";
        }
        hour = hour % 12;
        if (hour == 0) {
            hour = 12;   // midnight and noon show as 12, not 0
        }

        return String.format("%s %d, %d %d:%02d:%02d %s",
                monthNames[quoteDate.getMonthValue() - 1], quoteDate.getDayOfMonth(),
                quoteDate.getYear(), hour, quoteDate.getMinute(), quoteDate.getSecond(), amPm);
    }

    // Formats a number as currency, like $1,417.50
    private String money(double amount) {
        // A discount (negative amount) shows as -$85.00 instead of $-85.00
        if (amount < 0) {
            return String.format("-$%,.2f", -amount);
        }
        return String.format("$%,.2f", amount);
    }

    /*
     Returns the full multi-line quote summary for the message dialog
     and the quotes.txt file.
     */
    @Override
    public String toString() {
        String line = "===========================================\n";

        String addOnText = "";
        if (roadsideFee > 0) {
            addOnText += "- Roadside Assistance: " + money(roadsideFee) + "\n";
        }
        if (rentalFee > 0) {
            addOnText += "- Rental Car Coverage: " + money(rentalFee) + "\n";
        }
        if (addOnText.isEmpty()) {
            addOnText = "- None\n";
        }

        return line
                + "METRO SHIELD INSURANCE QUOTE\n"
                + line
                + String.format("Policy Number: %s\n", policyNumber)
                + String.format("Quote Date: %s\n\n", formatQuoteDate())
                + "CUSTOMER INFORMATION:\n"
                + String.format("Name: %s\n", customer.getName())
                + String.format("Age: %d\n", customer.getAge())
                + String.format("License: %s\n", customer.getLicenseNumber())
                + String.format("State: %s\n", fullStateName(customer.getState()))
                + String.format("Address: %s\n", customer.getAddress())
                + String.format("Accidents: %d\n", customer.getAccidents())
                + String.format("Violations: %d\n\n", customer.getViolations())
                + "VEHICLE INFORMATION:\n"
                + String.format("%d %s %s\n", vehicle.getYear(), vehicle.getMake(), vehicle.getModel())
                + String.format("Value: %s\n\n", money(vehicle.getEstimatedValue()))
                + "COVERAGE DETAILS:\n"
                + String.format("Coverage Level: %s (%.2fx)\n", coverage.getCoverageType(), coverage.getMultiplier())
                + String.format("Base Premium: %s\n", money(basePremium))
                + String.format("Age Surcharge: %s\n", money(ageAdjustment))
                + String.format("Accidents: %s\n", money(accidentCharge))
                + String.format("Violations: %s\n", money(violationCharge))
                + String.format("Subtotal: %s\n", money(beforeMultiplier))
                + String.format("After Multiplier: %s\n\n", money(afterMultiplier))
                + "OPTIONAL ADD-ONS:\n"
                + addOnText + "\n"
                + "PAYMENT PLAN:\n"
                + String.format("Plan: %s\n", paymentPlan)
                + String.format("Processing Fee: %s\n", money(paymentPlanFee))
                + line
                + String.format("TOTAL ANNUAL PREMIUM: %s\n", money(totalPremium))
                + line;
    }

    // ---------- Getters ----------
    public Customer getCustomer()   { return customer; }
    public Vehicle getVehicle()     { return vehicle; }
    public Coverage getCoverage()   { return coverage; }
    public String[] getAddOns()     { return addOns; }
    public String getPaymentPlan()  { return paymentPlan; }
    public double getTotalPremium() { return totalPremium; }
    public String getPolicyNumber() { return policyNumber; }
}
