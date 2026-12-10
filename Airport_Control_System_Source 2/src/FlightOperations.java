/** Operations that an airport controller must provide. */
public interface FlightOperations {
    boolean addFlight(Flight flight);

    boolean assignRunway(String flightNumber, int runwayNumber);

    boolean completeLanding(String flightNumber);

    boolean startDeparture(String flightNumber);

    boolean completeDeparture(String flightNumber);
}
