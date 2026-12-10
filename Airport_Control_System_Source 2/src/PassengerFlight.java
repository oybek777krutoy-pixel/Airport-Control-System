/** A flight that carries passengers. */
public class PassengerFlight extends Flight {
    private int passengerCount;

    public PassengerFlight(String flightNumber, String destination, String direction,
                           String priority, int passengerCount) {
        super(flightNumber, destination, direction, priority);
        if (passengerCount < 1 || passengerCount > 600) {
            throw new IllegalArgumentException("Passenger count must be from 1 to 600.");
        }
        this.passengerCount = passengerCount;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    @Override
    public String getFlightType() {
        return "PASSENGER";
    }

    @Override
    public String getExtraDetails() {
        return "Passengers: " + passengerCount;
    }

    @Override
    public String getExtraValueForFile() {
        return String.valueOf(passengerCount);
    }
}
