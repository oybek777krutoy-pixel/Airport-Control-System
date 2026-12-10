/** A flight that carries cargo instead of passengers. */
public class CargoFlight extends Flight {
    private double cargoWeight;

    public CargoFlight(String flightNumber, String destination, String direction,
                       String priority, double cargoWeight) {
        super(flightNumber, destination, direction, priority);
        if (cargoWeight <= 0 || !Double.isFinite(cargoWeight)) {
            throw new IllegalArgumentException("Cargo weight must be a finite number greater than zero.");
        }
        this.cargoWeight = cargoWeight;
    }

    public double getCargoWeight() {
        return cargoWeight;
    }

    @Override
    public String getFlightType() {
        return "CARGO";
    }

    @Override
    public String getExtraDetails() {
        return "Cargo weight: " + cargoWeight + " tonnes";
    }

    @Override
    public String getExtraValueForFile() {
        return String.valueOf(cargoWeight);
    }
}
