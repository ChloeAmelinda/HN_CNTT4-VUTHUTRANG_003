package refactoring;

import java.util.List;

public class SeatPriceCalculator {
    private final List<SeatPricingStrategy> pricingStrategies;

    public SeatPriceCalculator(List<SeatPricingStrategy> pricingStrategies) {
        this.pricingStrategies = List.copyOf(pricingStrategies);
    }

    public double calculate(ShowTime showTime, List<Seat> seats) {
        if (seats == null || seats.isEmpty()) {
            throw new IllegalArgumentException("Danh sach ghe khong duoc rong");
        }

        double total = 0;
        for (Seat seat : seats) {
            total += findStrategy(seat).calculatePrice(showTime, seat);
        }
        return total;
    }

    private SeatPricingStrategy findStrategy(Seat seat) {
        return pricingStrategies.stream()
                .filter(strategy -> strategy.supports(seat))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Chua cau hinh cach tinh gia cho loai ghe: " + seat.getType()));
    }
}
