/** Represents one runway in the airport. */
public class Runway {
    private int runwayNumber;
    private boolean occupied;
    private String assignedFlightNumber;

    public Runway(int runwayNumber) {
        if (runwayNumber < 1) {
            throw new IllegalArgumentException("Runway number must be at least 1.");
        }
        this.runwayNumber = runwayNumber;
        this.occupied = false;
        this.assignedFlightNumber = "";
    }

    public int getRunwayNumber() {
        return runwayNumber;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public String getAssignedFlightNumber() {
        return assignedFlightNumber;
    }

    public boolean assignFlight(String flightNumber) {
        if (occupied || flightNumber == null || flightNumber.trim().isEmpty()) {
            return false;
        }

        occupied = true;
        assignedFlightNumber = flightNumber.trim();
        return true;
    }

    public boolean releaseFlight(String flightNumber) {
        if (!occupied || flightNumber == null
                || !assignedFlightNumber.equalsIgnoreCase(flightNumber.trim())) {
            return false;
        }

        occupied = false;
        assignedFlightNumber = "";
        return true;
    }

    @Override
    public String toString() {
        if (occupied) {
            return "Runway " + runwayNumber + ": OCCUPIED by " + assignedFlightNumber;
        }
        return "Runway " + runwayNumber + ": AVAILABLE";
    }
}
