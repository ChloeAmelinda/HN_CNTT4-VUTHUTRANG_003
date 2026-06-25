package refactoring;

public class VipSeatPricingStrategy implements SeatPricingStrategy {
    private static final double VIP_SURCHARGE = 20_000;

    @Override
    public boolean supports(Seat seat) {
        return seat.getType() == SeatType.VIP;
    }

    @Override
    public double calculatePrice(ShowTime showTime, Seat seat) {
        return showTime.getBasePrice() + VIP_SURCHARGE;
    }
}
