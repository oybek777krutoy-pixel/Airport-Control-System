/*
 * Project team:
 * - Gafurov Umidjon (B0610058)
 * - Abdumannopov Ravshan (B0610043)
 * - Muxitdinov Amirxo’ja (B0610071)
 * - Klementev Rodion (B0610070)
 * - Xudaybergenov Oybek (B0610062)
 * - Asadbek Raxmonberdiev (B0610044)
 * - Normukhammadov Kamronbek (B0610069)
 */

import java.util.Scanner;
import java.util.NoSuchElementException;

/** Starts the Airport Control System console application. */
public class Main {
    private Scanner scanner;
    private InputHelper input;
    private AirportController airport;

    public Main() {
        scanner = new Scanner(System.in);
        input = new InputHelper(scanner);
        airport = new AirportController(3);
    }

    public static void main(String[] args) {
        Main application = new Main();
        application.start();
    }

    public void start() {
        System.out.println("============================================");
        System.out.println("          AIRPORT CONTROL SYSTEM");
        System.out.println("        AIRPORT TRAFFIC SIMULATOR");
        System.out.println("============================================");

        airport.loadData();
        boolean running = true;

        try {
            while (running) {
                showDashboard();
                showMenu();
                int command = input.readInt("COMMAND: ", 0, 10);

                switch (command) {
                    case 1:
                        showFlights();
                        break;
                    case 2:
                        addFlight("INCOMING");
                        break;
                    case 3:
                        addFlight("OUTGOING");
                        break;
                    case 4:
                        assignRunway();
                        break;
                    case 5:
                        completeLanding();
                        break;
                    case 6:
                        startDeparture();
                        break;
                    case 7:
                        completeDeparture();
                        break;
                    case 8:
                        changeWeather();
                        break;
                    case 9:
                        showRunways();
                        break;
                    case 10:
                        airport.printStatistics();
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Unknown command.");
                }

                airport.saveData();
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nNo more input was received. Closing the program safely.");
        }

        boolean savedSuccessfully = airport.saveData();
        if (savedSuccessfully) {
            System.out.println("Airport data saved. Goodbye!");
        } else {
            System.out.println("The program is closing, but airport data could not be saved.");
        }
        scanner.close();
    }

    private void showDashboard() {
        System.out.println("\n--------------------------------------------");
        System.out.println("CURRENT WEATHER: " + airport.getWeather());
        System.out.println("AVAILABLE RUNWAYS: " + airport.getAvailableRunwayCount()
                + " available out of " + airport.getRunways().length);
        System.out.println("TOTAL FLIGHTS: " + airport.getFlights().size());
        System.out.println("--------------------------------------------");
    }

    private void showMenu() {
        System.out.println("1. View all flights");
        System.out.println("2. Add incoming flight");
        System.out.println("3. Add outgoing flight");
        System.out.println("4. Assign runway");
        System.out.println("5. Complete landing");
        System.out.println("6. Start departure");
        System.out.println("7. Complete departure");
        System.out.println("8. Change weather");
        System.out.println("9. Runway status");
        System.out.println("10. Airport statistics");
        System.out.println("0. Exit");
    }

    private void showFlights() {
        System.out.println("\n=============== FLIGHT LIST ===============");
        if (airport.getFlights().isEmpty()) {
            System.out.println("There are no flights in the system.");
        } else {
            for (Flight flight : airport.getFlights()) {
                System.out.println(flight);
            }
        }
        System.out.println("============================================\n");
    }

    private void addFlight(String direction) {
        System.out.println("\nAdd " + direction.toLowerCase() + " flight");
        String type = input.readOption("Flight type (PASSENGER/CARGO): ",
                new String[] { "PASSENGER", "CARGO" });
        String flightNumber = input.readText("Flight number: ").toUpperCase(java.util.Locale.ROOT);
        String destination = input.readText("Destination: ");
        String priority = input.readOption("Priority (HIGH/NORMAL/LOW): ",
                new String[] { "HIGH", "NORMAL", "LOW" });

        Flight flight;
        if (type.equals("PASSENGER")) {
            int passengers = input.readInt("Number of passengers (1-600): ", 1, 600);
            flight = new PassengerFlight(flightNumber, destination, direction, priority, passengers);
        } else {
            double weight = input.readPositiveDouble("Cargo weight in tonnes: ");
            flight = new CargoFlight(flightNumber, destination, direction, priority, weight);
        }

        airport.addFlight(flight);
    }

    private void assignRunway() {
        String flightNumber = input.readText("Flight number: ").toUpperCase(java.util.Locale.ROOT);
        int runwayNumber = input.readInt("Runway number (1-" + airport.getRunways().length + "): ",
                1, airport.getRunways().length);
        airport.assignRunway(flightNumber, runwayNumber);
    }

    private void completeLanding() {
        String flightNumber = input.readText("Flight number that has landed: ").toUpperCase(java.util.Locale.ROOT);
        airport.completeLanding(flightNumber);
    }

    private void startDeparture() {
        String flightNumber = input.readText("Outgoing flight number: ").toUpperCase(java.util.Locale.ROOT);
        airport.startDeparture(flightNumber);
    }

    private void completeDeparture() {
        String flightNumber = input.readText("Flight number that has departed: ").toUpperCase(java.util.Locale.ROOT);
        airport.completeDeparture(flightNumber);
    }

    private void changeWeather() {
        String weather = input.readOption("Weather (CLEAR/FOG/HEAVY RAIN): ",
                new String[] { "CLEAR", "FOG", "HEAVY RAIN" });
        airport.changeWeather(weather);
    }

    private void showRunways() {
        System.out.println("\n============= RUNWAY STATUS =============");
        for (Runway runway : airport.getRunways()) {
            System.out.println(runway);
        }
        System.out.println("=========================================\n");
    }
}
