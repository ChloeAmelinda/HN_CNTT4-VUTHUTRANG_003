package refactoring;

public class StandardSeatPricingStrategy implements SeatPricingStrategy {
    @Override
    public boolean supports(Seat seat) {
        return seat.getType() == SeatType.STANDARD;
    }

    @Override
    public double calculatePrice(ShowTime showTime, Seat seat) {
        return showTime.getBasePrice();
    }
}
