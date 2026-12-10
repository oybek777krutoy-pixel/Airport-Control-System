import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

/** Controls flights, runways, weather rules and airport statistics. */
public class AirportController implements FlightOperations {
    private ArrayList<Flight> flights;
    private Runway[] runways;
    private HashMap<String, Integer> flightTypeCounts;
    private String weather;
    private FlightFileManager fileManager;

    public AirportController(int runwayCount) {
        this(runwayCount, "data/flights.txt");
    }

    public AirportController(int runwayCount, String dataFileName) {
        if (runwayCount < 1) {
            throw new IllegalArgumentException("The airport must have at least one runway.");
        }

        flights = new ArrayList<Flight>();
        runways = new Runway[runwayCount];
        flightTypeCounts = new HashMap<String, Integer>();
        weather = "CLEAR";
        fileManager = new FlightFileManager(dataFileName);

        for (int i = 0; i < runways.length; i++) {
            runways[i] = new Runway(i + 1);
        }
    }

    @Override
    public boolean addFlight(Flight flight) {
        if (flight == null) {
            System.out.println("Flight was not added. Flight details are missing.");
            return false;
        }

        if (findFlight(flight.getFlightNumber()) != null) {
            System.out.println("Flight was not added. This flight number already exists.");
            return false;
        }

        flights.add(flight);
        System.out.println("Flight " + flight.getFlightNumber() + " was added.");
        return true;
    }

    @Override
    public boolean assignRunway(String flightNumber, int runwayNumber) {
        Flight flight = findFlight(flightNumber);

        if (flight == null) {
            System.out.println("Flight not found.");
            return false;
        }

        if (!flight.getStatus().equals("WAITING_FOR_LANDING")
                && !flight.getStatus().equals("WAITING_FOR_DEPARTURE")) {
            System.out.println("This flight is not waiting for a runway.");
            return false;
        }

        if (runwayNumber < 1 || runwayNumber > runways.length) {
            System.out.println("That runway number does not exist.");
            return false;
        }

        if (!weatherAllowsFlight(flight)) {
            System.out.println("Weather warning: this flight must wait because of " + weather + ".");
            return false;
        }

        Runway runway = runways[runwayNumber - 1];
        if (!runway.assignFlight(flight.getFlightNumber())) {
            System.out.println("CONFLICT: " + runway + ". Choose another runway.");
            return false;
        }

        flight.setRunwayNumber(runwayNumber);
        flight.setStatus("RUNWAY_ASSIGNED");
        System.out.println("Runway " + runwayNumber + " assigned to " + flight.getFlightNumber() + ".");
        return true;
    }

    @Override
    public boolean completeLanding(String flightNumber) {
        Flight flight = findFlight(flightNumber);

        if (flight == null || !flight.getDirection().equals("INCOMING")
                || !flight.getStatus().equals("RUNWAY_ASSIGNED")
                || !hasRunwayAssignment(flight)) {
            System.out.println("Landing cannot be completed. Check the flight and its runway assignment.");
            return false;
        }

        if (!releaseRunwayForFlight(flight)) {
            System.out.println("The runway could not be released. Please check runway status.");
            return false;
        }

        flight.setStatus("LANDED");
        System.out.println("Flight " + flight.getFlightNumber()
                + " has landed. The runway is now free.");
        return true;
    }

    @Override
    public boolean startDeparture(String flightNumber) {
        Flight flight = findFlight(flightNumber);

        if (flight == null || !flight.getDirection().equals("OUTGOING")
                || !flight.getStatus().equals("RUNWAY_ASSIGNED")
                || !hasRunwayAssignment(flight)) {
            System.out.println("Departure cannot start. Check the flight and its runway assignment.");
            return false;
        }

        flight.setStatus("DEPARTURE_IN_PROGRESS");
        System.out.println("Departure started for " + flight.getFlightNumber() + ".");
        return true;
    }

    @Override
    public boolean completeDeparture(String flightNumber) {
        Flight flight = findFlight(flightNumber);

        if (flight == null || !flight.getDirection().equals("OUTGOING")
                || !flight.getStatus().equals("DEPARTURE_IN_PROGRESS")
                || !hasRunwayAssignment(flight)) {
            System.out.println("Departure cannot be completed. Check the flight and its runway assignment.");
            return false;
        }

        if (!releaseRunwayForFlight(flight)) {
            System.out.println("The runway could not be released. Please check runway status.");
            return false;
        }

        flight.setStatus("DEPARTED");
        System.out.println("Flight " + flight.getFlightNumber()
                + " has departed. The runway is now free.");
        return true;
    }

    public boolean changeWeather(String newWeather) {
        if (newWeather == null) {
            System.out.println("Unknown weather condition.");
            return false;
        }

        String checkedWeather = newWeather.trim().toUpperCase(Locale.ROOT);
        if (!checkedWeather.equals("CLEAR") && !checkedWeather.equals("FOG")
                && !checkedWeather.equals("HEAVY RAIN")) {
            System.out.println("Unknown weather condition.");
            return false;
        }

        weather = checkedWeather;
        System.out.println("Weather changed to: " + weather + ".");
        return true;
    }

    private boolean weatherAllowsFlight(Flight flight) {
        if (weather.equals("HEAVY RAIN") && !flight.getPriority().equals("HIGH")) {
            return false;
        }

        if (weather.equals("FOG") && flight.getPriority().equals("LOW")) {
            return false;
        }

        return true;
    }

    private boolean hasRunwayAssignment(Flight flight) {
        int runwayNumber = flight.getRunwayNumber();
        if (runwayNumber < 1 || runwayNumber > runways.length) {
            return false;
        }

        Runway runway = runways[runwayNumber - 1];
        return runway.isOccupied()
                && runway.getAssignedFlightNumber().equalsIgnoreCase(flight.getFlightNumber());
    }

    private boolean releaseRunwayForFlight(Flight flight) {
        int runwayNumber = flight.getRunwayNumber();
        if (runwayNumber < 1 || runwayNumber > runways.length) {
            return false;
        }

        boolean released = runways[runwayNumber - 1].releaseFlight(flight.getFlightNumber());
        if (released) {
            flight.setRunwayNumber(0);
        }
        return released;
    }

    public Flight findFlight(String flightNumber) {
        if (flightNumber == null) {
            return null;
        }

        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(flightNumber.trim())) {
                return flight;
            }
        }
        return null;
    }

    public ArrayList<Flight> getFlights() {
        return new ArrayList<Flight>(flights);
    }

    public Runway[] getRunways() {
        Runway[] runwayCopies = new Runway[runways.length];

        for (int i = 0; i < runways.length; i++) {
            Runway original = runways[i];
            Runway copy = new Runway(original.getRunwayNumber());

            if (original.isOccupied()) {
                copy.assignFlight(original.getAssignedFlightNumber());
            }

            runwayCopies[i] = copy;
        }

        return runwayCopies;
    }

    public String getWeather() {
        return weather;
    }

    public int getAvailableRunwayCount() {
        int count = 0;
        for (Runway runway : runways) {
            if (!runway.isOccupied()) {
                count++;
            }
        }
        return count;
    }

    public void printStatistics() {
        flightTypeCounts.clear();

        int incoming = 0;
        int outgoing = 0;
        int landed = 0;
        int departed = 0;
        int waiting = 0;

        for (Flight flight : flights) {
            String type = flight.getFlightType();
            if (flightTypeCounts.containsKey(type)) {
                flightTypeCounts.put(type, flightTypeCounts.get(type) + 1);
            } else {
                flightTypeCounts.put(type, 1);
            }

            if (flight.getDirection().equals("INCOMING")) {
                incoming++;
            } else {
                outgoing++;
            }

            if (flight.getStatus().equals("LANDED")) {
                landed++;
            } else if (flight.getStatus().equals("DEPARTED")) {
                departed++;
            } else if (flight.getStatus().startsWith("WAITING")) {
                waiting++;
            }
        }

        System.out.println("\n========== AIRPORT STATISTICS ==========");
        System.out.println("Total flights: " + flights.size());
        System.out.println("Incoming flights: " + incoming);
        System.out.println("Outgoing flights: " + outgoing);
        System.out.println("Landed flights: " + landed);
        System.out.println("Departed flights: " + departed);
        System.out.println("Waiting flights: " + waiting);
        System.out.println("Available runways: " + getAvailableRunwayCount() + "/" + runways.length);
        System.out.println("Flight types:");

        for (String type : flightTypeCounts.keySet()) {
            System.out.println("- " + type + ": " + flightTypeCounts.get(type));
        }
        System.out.println("========================================\n");
    }

    public void loadData() {
        try {
            ArrayList<Flight> loadedFlights = fileManager.loadFlights();
            flights.clear();

            // Reset runways before restoring saved assignments. This also makes repeated loading safe.
            for (int i = 0; i < runways.length; i++) {
                runways[i] = new Runway(i + 1);
            }

            for (Flight flight : loadedFlights) {
                flights.add(flight);
                int savedRunway = flight.getRunwayNumber();

                if (savedRunway > runways.length) {
                    resetFlightToWaiting(flight);
                } else if (savedRunway > 0) {
                    boolean runwayRestored = runways[savedRunway - 1]
                            .assignFlight(flight.getFlightNumber());
                    if (!runwayRestored) {
                        resetFlightToWaiting(flight);
                        System.out.println("Warning: runway conflict in saved data. Flight "
                                + flight.getFlightNumber() + " was returned to the waiting list.");
                    }
                }
            }

            System.out.println("Loaded " + flights.size() + " flight(s) from the data file.");
        } catch (IOException e) {
            System.out.println("Could not load saved data: " + e.getMessage());
        }
    }

    private void resetFlightToWaiting(Flight flight) {
        flight.setRunwayNumber(0);
        if (flight.getDirection().equals("INCOMING")) {
            flight.setStatus("WAITING_FOR_LANDING");
        } else {
            flight.setStatus("WAITING_FOR_DEPARTURE");
        }
    }

    public boolean saveData() {
        try {
            fileManager.saveFlights(flights);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
            return false;
        }
    }
}
