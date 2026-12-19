import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import javax.swing.JOptionPane;

/*
 InsuranceApp
 Metro Shield Auto Insurance Quote Tool
 Runs the program: loads the rates, asks every question with JOptionPane,
 sends the answers to Quote, then shows and saves the finished quote.
 */
public class InsuranceApp {

    // Every saved quote is added to the bottom of this file
    private static final String QUOTES_FILE = "quotes.txt";

    // Title shown on every dialog so the driver knows which app is asking
    private static final String APP_TITLE = "Metro Shield Insurance";

    /*
     My main method only puts the steps in order. It creates the
     configuration, then calls my input methods to get the customer,
     vehicle and coverage. By the time I create Quote, I've got those four
     objects, the add-on names in a String array and the payment plan as a
     String. My methods are static, so these values stay local to main.
     */
    public static void main(String[] args) {
        SurchargeConfig config = new SurchargeConfig();

        Customer customer = getUserInput();
        Vehicle vehicle = getVehicleInput();
        Coverage coverage = getCoverageSelection();
        String[] addOns = getAddOns();
        String paymentPlan = getPaymentPlan();

        Quote quote = new Quote(customer, vehicle, coverage, addOns, paymentPlan, config);

        displayAndSave(quote);
    }

    /*
     I ask for the seven applicant answers and build the Customer.
     If I enter abc for age, Integer.parseInt can't turn it into a whole
     number, so I catch the error and ask again. If I enter 15, it's a
     whole number, but Customer still rejects it because the minimum age is
     16. In that case I show Customer's message and start the questions over.
     */
    public static Customer getUserInput() {
        Customer customer = null;

        while (customer == null) {
            String name = askForText("Enter customer name:");
            int age = askForWholeNumber("Enter customer age:", 0);
            String license = askForText("Enter driver's license number:");
            String state = askForText("Enter state (TX, LA, or OK):");
            String address = askForText("Enter residential address:");

            // Zero accidents or violations is a valid answer; a negative count is asked again
            int accidents = askForWholeNumber("Enter number of accidents in last 3 years:", 0);
            int violations = askForWholeNumber("Enter number of violations in last 3 years:", 0);

            try {
                customer = new Customer(name, age, license, state, address, accidents, violations);
            } catch (IllegalArgumentException e) {
                showError("Applicant information problem:\n" + e.getMessage()
                        + "\n\nPlease re-enter the applicant information.");
            }
        }

        return customer;
    }

    /*
     I ask for the vehicle year, make, model and value and build the Vehicle.
     Double.parseDouble can read a vehicle value of zero, but Vehicle
     requires a value above zero, so I catch that and repeat the questions.
     */
    public static Vehicle getVehicleInput() {
        Vehicle vehicle = null;

        while (vehicle == null) {
            int year = askForWholeNumber("Enter vehicle year:", 0);
            String make = askForText("Enter vehicle make:");
            String model = askForText("Enter vehicle model:");
            double value = askForDecimal("Enter estimated vehicle value:");

            try {
                vehicle = new Vehicle(year, make, model, value);
            } catch (IllegalArgumentException e) {
                showError("Vehicle information problem:\n" + e.getMessage()
                        + "\n\nPlease re-enter the vehicle information.");
            }
        }

        return vehicle;
    }

    /*
     The driver picks one coverage level and I switch on the selected
     button. Choosing Standard gives me a StandardCoverage object, and Quote
     calls its overridden getMultiplier method to get 1.35. Closing the
     window returns -1, so I keep asking until a level is picked.
     */
    public static Coverage getCoverageSelection() {
        String[] options = {"Basic (1.0x)", "Standard (1.35x)", "Premium (1.75x)"};
        Coverage coverage = null;

        do {
            int choice = JOptionPane.showOptionDialog(null, "Select coverage level:", APP_TITLE,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, options, options[0]);

            switch (choice) {
                case 0:
                    coverage = new BasicCoverage();
                    break;
                case 1:
                    coverage = new StandardCoverage();
                    break;
                case 2:
                    coverage = new PremiumCoverage();
                    break;
                default:
                    showError("Please choose a coverage level to continue.");
                    break;
            }
        } while (coverage == null);

        return coverage;
    }

    /*
     I ask about roadside assistance and rental coverage separately. If the
     driver says No to roadside and Yes to rental, Rental Car Coverage is
     the only name in the array. Two No answers give me an empty array. The
     names I store match the cases Quote switches on to add each fee.
     */
    public static String[] getAddOns() {
        int roadsideAnswer = JOptionPane.showConfirmDialog(null,
                "Add Roadside Assistance ($50/year)?", APP_TITLE, JOptionPane.YES_NO_OPTION);
        int rentalAnswer = JOptionPane.showConfirmDialog(null,
                "Add Rental Car Coverage ($75/year)?", APP_TITLE, JOptionPane.YES_NO_OPTION);

        boolean wantsRoadside = roadsideAnswer == JOptionPane.YES_OPTION;
        boolean wantsRental = rentalAnswer == JOptionPane.YES_OPTION;

        // I count the Yes answers first so my array is exactly the right size
        int addOnCount = 0;
        if (wantsRoadside) {
            addOnCount += 1;
        }
        if (wantsRental) {
            addOnCount += 1;
        }

        String[] addOns = new String[addOnCount];
        int nextSlot = 0;
        if (wantsRoadside) {
            addOns[nextSlot] = "Roadside Assistance";
            nextSlot += 1;
        }
        if (wantsRental) {
            addOns[nextSlot] = "Rental Car Coverage";
        }

        return addOns;
    }

    /*
     * I show the four payment plans and pass the one picked along as a
     * separate String answer, like "Quarterly". Quote uses that name to look
     * up the processing fee.
     */
    public static String getPaymentPlan() {
        String[] plans = {"Annual", "Semi-Annual", "Quarterly", "Monthly"};
        int choice = -1;

        while (choice < 0 || choice >= plans.length) {
            choice = JOptionPane.showOptionDialog(null, "Select payment plan:", APP_TITLE,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, plans, plans[0]);

            if (choice < 0) {
                showError("Please choose a payment plan to continue.");
            }
        }

        return plans[choice];
    }

    /*
     I use the same summary for the dialog and the file so the driver and
     the office see the same price. I open quotes.txt in append mode so the
     second quote goes below the first. The driver can still see the price
     if the file fails to open. In that case I show a separate save error.
     */
    public static void displayAndSave(Quote quote) {
        String summary = quote.toString();

        JOptionPane.showMessageDialog(null, summary, APP_TITLE, JOptionPane.INFORMATION_MESSAGE);

        // Timestamp for when this record was written to the file
        LocalDateTime savedAt = LocalDateTime.now();
        String timestamp = String.format("%d-%02d-%02d %02d:%02d:%02d",
                savedAt.getYear(), savedAt.getMonthValue(), savedAt.getDayOfMonth(),
                savedAt.getHour(), savedAt.getMinute(), savedAt.getSecond());

        PrintWriter writer = null;
        try {
            // true = append mode, so my earlier quotes are not erased
            writer = new PrintWriter(new FileWriter(QUOTES_FILE, true));
            writer.println("Saved: " + timestamp);
            writer.print(summary);
            writer.println();
            System.out.println("Quote " + quote.getPolicyNumber() + " saved to " + QUOTES_FILE + ".");
        } catch (IOException e) {
            showError("The quote above is still valid, but it could not be saved to "
                    + QUOTES_FILE + ".\n" + e.getMessage());
        } finally {
            // Closing flushes the summary to the file
            if (writer != null) {
                writer.close();
            }
        }
    }

    // ---------- Input helpers used by the methods above ----------

    /*
     I ask a text question until something other than blank is typed.
     Clicking Cancel returns null, so I treat it the same as a blank
     answer. That way Customer and Vehicle never receive null text.
     */
    private static String askForText(String prompt) {
        String answer = JOptionPane.showInputDialog(null, prompt, APP_TITLE,
                JOptionPane.QUESTION_MESSAGE);

        while (answer == null || answer.trim().isEmpty()) {
            showError("This answer is required to build the quote.");
            answer = JOptionPane.showInputDialog(null, prompt, APP_TITLE,
                    JOptionPane.QUESTION_MESSAGE);
        }

        return answer.trim();
    }

    /*
     I ask until the answer is a whole number at or above the minimum.
     Typing abc or 3.5 makes Integer.parseInt throw NumberFormatException,
     so I catch it and ask the same question again.
     */
    private static int askForWholeNumber(String prompt, int minimum) {
        boolean validAnswer = false;
        int wholeNumber = 0;

        while (!validAnswer) {
            String answer = askForText(prompt);
            try {
                wholeNumber = Integer.parseInt(answer);
                if (wholeNumber < minimum) {
                    showError("Please enter " + minimum + " or higher.");
                } else {
                    validAnswer = true;
                }
            } catch (NumberFormatException e) {
                showError("That is not a whole number: " + answer
                        + "\nPlease enter digits only, like 2.");
            }
        }

        return wholeNumber;
    }

    /*
     I ask until the answer converts to a double. Typing $28,500 makes
     Double.parseDouble throw NumberFormatException, so I tell the driver
     to type just the number (28500) and ask the question again.
     */
    private static double askForDecimal(String prompt) {
        boolean validAnswer = false;
        double dollarAmount = 0;

        while (!validAnswer) {
            String answer = askForText(prompt);
            try {
                dollarAmount = Double.parseDouble(answer);
                validAnswer = true;
            } catch (NumberFormatException e) {
                showError("That is not a dollar amount: " + answer
                        + "\nPlease enter numbers only (no $ or commas), like 28500.");
            }
        }

        return dollarAmount;
    }

    // I use one error dialog everywhere so the driver always sees what to fix
    private static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, APP_TITLE, JOptionPane.ERROR_MESSAGE);
    }
}
