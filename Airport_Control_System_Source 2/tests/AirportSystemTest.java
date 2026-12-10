import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Scanner;

/** Simple test class. It checks the main airport features without extra libraries. */
public class AirportSystemTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testAddFlightAndDuplicate();
        testRunwayConflictAndLanding();
        testDepartureFlow();
        testWeatherRules();
        testInputValidation();
        testFileSavingAndLoading();
        testSaveFailureIsReported();
        testInvalidConstructors();
        testRunwayGetterDoesNotExposeInternalObjects();
        testInvalidAndDuplicateSavedRows();
        testLoadingTwiceResetsRunways();
        testProgramHandlesEndOfInput();

        System.out.println("\n========== TEST RESULTS ==========");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("==================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testAddFlightAndDuplicate() {
        AirportController airport = new AirportController(2, "data/test-flights.txt");
        Flight first = new PassengerFlight("TST101", "Tashkent", "INCOMING", "HIGH", 120);
        Flight duplicate = new CargoFlight("TST101", "Samarkand", "OUTGOING", "NORMAL", 10.5);

        check(airport.addFlight(first), "A new flight can be added");
        check(!airport.addFlight(duplicate), "A duplicate flight number is rejected");
    }

    private static void testRunwayConflictAndLanding() {
        AirportController airport = new AirportController(1, "data/test-flights.txt");
        Flight first = new PassengerFlight("TST201", "Tashkent", "INCOMING", "HIGH", 100);
        Flight second = new CargoFlight("TST202", "Bukhara", "INCOMING", "HIGH", 8.0);

        airport.addFlight(first);
        airport.addFlight(second);
        check(airport.assignRunway("TST201", 1), "The first flight gets the free runway");
        check(!airport.assignRunway("TST202", 1), "A second flight cannot use an occupied runway");
        check(airport.completeLanding("TST201"), "Landing can be completed");
        check(!airport.getRunways()[0].isOccupied(), "Runway becomes free after landing");
    }

    private static void testDepartureFlow() {
        AirportController airport = new AirportController(1, "data/test-flights.txt");
        Flight flight = new PassengerFlight("TST301", "Dubai", "OUTGOING", "NORMAL", 160);

        airport.addFlight(flight);
        check(airport.assignRunway("TST301", 1), "Outgoing flight gets a runway");
        check(airport.startDeparture("TST301"), "Departure can start");
        check(airport.completeDeparture("TST301"), "Departure can be completed");
        check(flight.getStatus().equals("DEPARTED"), "Flight status changes to DEPARTED");
    }

    private static void testWeatherRules() {
        AirportController airport = new AirportController(2, "data/test-flights.txt");
        Flight normalFlight = new PassengerFlight("TST401", "Istanbul", "INCOMING", "NORMAL", 140);
        Flight highFlight = new PassengerFlight("TST402", "Seoul", "INCOMING", "HIGH", 180);

        airport.addFlight(normalFlight);
        airport.addFlight(highFlight);
        airport.changeWeather("HEAVY RAIN");
        check(!airport.assignRunway("TST401", 1), "Normal priority flight waits in heavy rain");
        check(airport.assignRunway("TST402", 2), "High priority flight can use a runway in heavy rain");
        check(!airport.changeWeather(null), "Unknown or missing weather is rejected safely");
    }

    private static void testInputValidation() {
        Scanner testScanner = new Scanner("wrong\n4\n");
        InputHelper helper = new InputHelper(testScanner);
        int value = helper.readInt("Test number: ", 0, 10);
        check(value == 4, "Wrong text input is rejected and the next valid number is accepted");
        testScanner.close();
    }

    private static void testFileSavingAndLoading() {
        String testFile = "data/test-flights.txt";

        try {
            AirportController firstRun = new AirportController(2, testFile);
            Flight savedFlight = new PassengerFlight("TST501", "London", "INCOMING", "HIGH", 200);
            firstRun.addFlight(savedFlight);
            firstRun.assignRunway("TST501", 1);
            check(firstRun.saveData(), "Flight data is saved to a text file");

            AirportController secondRun = new AirportController(2, testFile);
            secondRun.loadData();
            Flight loadedFlight = secondRun.findFlight("TST501");
            check(loadedFlight != null, "Saved flight is loaded when the controller starts again");
            check(loadedFlight != null && loadedFlight.getRunwayNumber() == 1,
                    "Assigned runway number is restored after loading");
            check(secondRun.getRunways()[0].isOccupied(), "Restored runway is marked as occupied");
        } catch (Exception e) {
            check(false, "File saving and loading completes without an exception");
        } finally {
            deleteFile(testFile);
        }
    }


    private static void testSaveFailureIsReported() {
        String blockerFile = "data/test-save-blocker";
        String invalidPath = blockerFile + "/flights.txt";

        try {
            Files.write(Paths.get(blockerFile), "not a folder".getBytes(StandardCharsets.UTF_8));
            AirportController airport = new AirportController(1, invalidPath);
            check(!airport.saveData(), "A failed file save is reported as a failure");
        } catch (Exception e) {
            check(false, "The save-failure test completes without an unexpected exception");
        } finally {
            deleteFile(blockerFile);
        }
    }

    private static void testInvalidConstructors() {
        boolean badPassengerCountRejected = false;
        boolean badCargoWeightRejected = false;
        boolean badDirectionRejected = false;
        boolean zeroRunwaysRejected = false;
        boolean fileSeparatorRejected = false;

        try {
            new PassengerFlight("TST601", "Tashkent", "INCOMING", "HIGH", 0);
        } catch (IllegalArgumentException e) {
            badPassengerCountRejected = true;
        }

        try {
            new CargoFlight("TST602", "Tashkent", "OUTGOING", "NORMAL", Double.NaN);
        } catch (IllegalArgumentException e) {
            badCargoWeightRejected = true;
        }

        try {
            new PassengerFlight("TST603", "Tashkent", "SIDEWAYS", "HIGH", 100);
        } catch (IllegalArgumentException e) {
            badDirectionRejected = true;
        }

        try {
            new AirportController(0, "data/test-flights.txt");
        } catch (IllegalArgumentException e) {
            zeroRunwaysRejected = true;
        }

        try {
            new PassengerFlight("BAD|ID", "Tashkent", "INCOMING", "HIGH", 100);
        } catch (IllegalArgumentException e) {
            fileSeparatorRejected = true;
        }

        check(badPassengerCountRejected, "Invalid passenger count is rejected");
        check(badCargoWeightRejected, "Invalid cargo weight is rejected");
        check(badDirectionRejected, "Invalid flight direction is rejected");
        check(zeroRunwaysRejected, "An airport with zero runways is rejected");
        check(fileSeparatorRejected, "Flight numbers cannot break the text-file format");
    }

    private static void testRunwayGetterDoesNotExposeInternalObjects() {
        AirportController airport = new AirportController(1, "data/test-flights.txt");
        Flight flight = new PassengerFlight("TST701", "Tashkent", "INCOMING", "HIGH", 90);
        airport.addFlight(flight);
        airport.assignRunway("TST701", 1);

        // Changing a returned copy must not change the controller's real runway.
        Runway[] runwayCopies = airport.getRunways();
        runwayCopies[0].releaseFlight("TST701");

        check(airport.getRunways()[0].isOccupied(),
                "Changing a returned runway copy does not change the real runway");
        check(airport.completeLanding("TST701"),
                "The controller can complete landing using its protected runway state");
    }

    private static void testInvalidAndDuplicateSavedRows() {
        String testFile = "data/test-validation-flights.txt";

        try {
            ArrayList<String> lines = new ArrayList<String>();
            lines.add("# Test data");
            lines.add("PASSENGER|DUP701|Tashkent|INCOMING|HIGH|WAITING_FOR_LANDING|0|100");
            lines.add("CARGO|dup701|Samarkand|OUTGOING|NORMAL|WAITING_FOR_DEPARTURE|0|4.0");
            lines.add("PASSENGER|BAD701|Tashkent|INCOMING|HIGH|LANDED|1|100");
            lines.add("PASSENGER|OK701|Bukhara|INCOMING|HIGH|WAITING_FOR_LANDING|0|20");
            Files.write(Paths.get(testFile), lines, StandardCharsets.UTF_8);

            AirportController airport = new AirportController(2, testFile);
            airport.loadData();
            check(airport.getFlights().size() == 2,
                    "Duplicate and inconsistent saved rows are skipped");
            check(airport.findFlight("DUP701") != null && airport.findFlight("OK701") != null,
                    "Valid saved flights are still loaded");
            check(airport.findFlight("BAD701") == null,
                    "A completed flight with an occupied runway is rejected as invalid data");
        } catch (Exception e) {
            check(false, "Invalid saved data is handled without stopping the test");
        } finally {
            deleteFile(testFile);
        }
    }

    private static void testLoadingTwiceResetsRunways() {
        String testFile = "data/test-repeat-load.txt";

        try {
            AirportController firstRun = new AirportController(1, testFile);
            firstRun.addFlight(new PassengerFlight("TST801", "Tashkent", "INCOMING", "HIGH", 80));
            firstRun.assignRunway("TST801", 1);
            firstRun.saveData();

            AirportController secondRun = new AirportController(1, testFile);
            secondRun.loadData();
            secondRun.loadData();
            check(secondRun.getAvailableRunwayCount() == 0,
                    "Loading the same file twice does not create a false runway conflict");
            check(secondRun.findFlight("TST801").getRunwayNumber() == 1,
                    "The saved runway assignment remains correct after repeated loading");
        } catch (Exception e) {
            check(false, "Repeated data loading completes without an exception");
        } finally {
            deleteFile(testFile);
        }
    }

    private static void testProgramHandlesEndOfInput() {
        java.io.InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream capturedOutput = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(new byte[0]));
            System.setOut(new PrintStream(capturedOutput, true, "UTF-8"));
            Main.main(new String[0]);

            String output = new String(capturedOutput.toByteArray(), StandardCharsets.UTF_8);
            check(output.contains("Closing the program safely"),
                    "The application closes safely when no more keyboard input is available");
            check(!output.contains("Exception") && !output.contains("at Main."),
                    "End of input does not print a Java error stack trace");
        } catch (Exception e) {
            check(false, "End-of-input handling completes without an exception");
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    private static void deleteFile(String fileName) {
        File file = new File(fileName);
        if (file.exists() && !file.delete()) {
            System.out.println("Warning: could not delete test file " + fileName + ".");
        }
    }

    private static void check(boolean condition, String testName) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + testName);
        } else {
            failed++;
            System.out.println("FAIL: " + testName);
        }
    }
}
