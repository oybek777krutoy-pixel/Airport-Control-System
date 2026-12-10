import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;

/** Saves flight information to a simple text file and loads it at startup. */
public class FlightFileManager {
    private String fileName;

    public FlightFileManager(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("Data file name cannot be empty.");
        }
        this.fileName = fileName;
    }

    public void saveFlights(ArrayList<Flight> flights) throws IOException {
        File file = new File(fileName);
        File parentFolder = file.getParentFile();

        if (parentFolder != null && !parentFolder.exists()) {
            if (!parentFolder.mkdirs()) {
                throw new IOException("Could not create the data folder.");
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            writer.write("# Type|FlightNumber|Destination|Direction|Priority|Status|Runway|ExtraValue");
            writer.newLine();

            for (Flight flight : flights) {
                writer.write(flight.toFileLine());
                writer.newLine();
            }
        }
    }

    public ArrayList<Flight> loadFlights() throws IOException {
        ArrayList<Flight> flights = new ArrayList<Flight>();
        File file = new File(fileName);

        if (!file.exists()) {
            return flights;
        }

        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                try {
                    String[] parts = line.split("\\|", -1);
                    if (parts.length != 8) {
                        throw new IllegalArgumentException("Wrong number of values.");
                    }

                    String type = parts[0];
                    String flightNumber = parts[1];
                    String destination = parts[2];
                    String direction = parts[3];
                    String priority = parts[4];
                    String status = parts[5];
                    int runwayNumber = Integer.parseInt(parts[6]);
                    String extraValue = parts[7];

                    Flight flight;
                    if (type.equals("PASSENGER")) {
                        int passengerCount = Integer.parseInt(extraValue);
                        flight = new PassengerFlight(flightNumber, destination, direction,
                                priority, passengerCount);
                    } else if (type.equals("CARGO")) {
                        double cargoWeight = Double.parseDouble(extraValue);
                        flight = new CargoFlight(flightNumber, destination, direction,
                                priority, cargoWeight);
                    } else {
                        throw new IllegalArgumentException("Unknown flight type.");
                    }

                    if (runwayNumber < 0 || !isValidRunwayState(direction, status, runwayNumber)) {
                        throw new IllegalArgumentException("Invalid flight status or runway number.");
                    }

                    if (containsFlightNumber(flights, flight.getFlightNumber())) {
                        System.out.println("Warning: duplicate flight number on line "
                                + lineNumber + " was skipped.");
                        continue;
                    }

                    flight.restoreSavedState(status, runwayNumber);
                    flights.add(flight);
                } catch (IllegalArgumentException e) {
                    System.out.println("Warning: skipped invalid data on line " + lineNumber + ".");
                }
            }
        }

        return flights;
    }

    private boolean containsFlightNumber(ArrayList<Flight> flights, String flightNumber) {
        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                return true;
            }
        }
        return false;
    }

    /** Checks that the saved status and saved runway number make sense together. */
    private boolean isValidRunwayState(String direction, String status, int runwayNumber) {
        if (direction.equals("INCOMING")) {
            if (status.equals("WAITING_FOR_LANDING") || status.equals("LANDED")) {
                return runwayNumber == 0;
            }
            return status.equals("RUNWAY_ASSIGNED") && runwayNumber > 0;
        }

        if (direction.equals("OUTGOING")) {
            if (status.equals("WAITING_FOR_DEPARTURE") || status.equals("DEPARTED")) {
                return runwayNumber == 0;
            }
            return (status.equals("RUNWAY_ASSIGNED")
                    || status.equals("DEPARTURE_IN_PROGRESS")) && runwayNumber > 0;
        }

        return false;
    }
}
