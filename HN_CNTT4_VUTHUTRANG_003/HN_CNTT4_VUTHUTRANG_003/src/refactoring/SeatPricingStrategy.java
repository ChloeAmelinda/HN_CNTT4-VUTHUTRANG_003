package refactoring;

public interface SeatPricingStrategy {
    boolean supports(Seat seat);

    double calculatePrice(ShowTime showTime, Seat seat);
}
