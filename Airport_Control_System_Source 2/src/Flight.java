import java.util.Locale;

/**
 * Parent class for all flights in the airport simulator.
 * This is an abstract class because the program creates passenger or cargo flights.
 */
public abstract class Flight {
    private String flightNumber;
    private String destination;
    private String direction;
    private String priority;
    private String status;
    private int runwayNumber;

    public Flight(String flightNumber, String destination, String direction, String priority) {
        if (flightNumber == null || flightNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Flight number cannot be empty.");
        }
        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination cannot be empty.");
        }
        if (containsFileSeparator(flightNumber) || containsFileSeparator(destination)) {
            throw new IllegalArgumentException("Flight details cannot contain | or line breaks.");
        }

        String checkedDirection = direction == null ? "" : direction.trim().toUpperCase(Locale.ROOT);
        String checkedPriority = priority == null ? "" : priority.trim().toUpperCase(Locale.ROOT);

        if (!checkedDirection.equals("INCOMING") && !checkedDirection.equals("OUTGOING")) {
            throw new IllegalArgumentException("Direction must be INCOMING or OUTGOING.");
        }
        if (!checkedPriority.equals("HIGH") && !checkedPriority.equals("NORMAL")
                && !checkedPriority.equals("LOW")) {
            throw new IllegalArgumentException("Priority must be HIGH, NORMAL or LOW.");
        }

        this.flightNumber = flightNumber.trim().toUpperCase(Locale.ROOT);
        this.destination = destination.trim();
        this.direction = checkedDirection;
        this.priority = checkedPriority;
        this.runwayNumber = 0;

        if (this.direction.equals("INCOMING")) {
            this.status = "WAITING_FOR_LANDING";
        } else {
            this.status = "WAITING_FOR_DEPARTURE";
        }
    }

    private boolean containsFileSeparator(String value) {
        return value.contains("|") || value.contains("\n") || value.contains("\r");
    }

    public abstract String getFlightType();

    public abstract String getExtraDetails();

    public abstract String getExtraValueForFile();

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getDestination() {
        return destination;
    }

    public String getDirection() {
        return direction;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public int getRunwayNumber() {
        return runwayNumber;
    }

    void setStatus(String status) {
        this.status = status;
    }

    void setRunwayNumber(int runwayNumber) {
        this.runwayNumber = runwayNumber;
    }

    /** Restores the saved status and runway number when data is loaded from a file. */
    void restoreSavedState(String status, int runwayNumber) {
        this.status = status;
        this.runwayNumber = runwayNumber;
    }

    public String toFileLine() {
        return getFlightType() + "|" + flightNumber + "|" + destination + "|"
                + direction + "|" + priority + "|" + status + "|"
                + runwayNumber + "|" + getExtraValueForFile();
    }

    @Override
    public String toString() {
        return flightNumber + " | " + getFlightType() + " | " + direction
                + " | To: " + destination + " | Priority: " + priority
                + " | Status: " + status + " | Runway: "
                + (runwayNumber == 0 ? "Not assigned" : runwayNumber)
                + " | " + getExtraDetails();
    }
}
