package refactoring;

public class SweetboxSeatPricingStrategy implements SeatPricingStrategy {
    private static final double SWEETBOX_SURCHARGE = 50_000;

    @Override
    public boolean supports(Seat seat) {
        return seat.getType() == SeatType.SWEETBOX;
    }

    @Override
    public double calculatePrice(ShowTime showTime, Seat seat) {
        return showTime.getBasePrice() + SWEETBOX_SURCHARGE;
    }
}
