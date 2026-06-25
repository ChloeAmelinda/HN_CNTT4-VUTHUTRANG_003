package refactoring;

import java.util.List;

public class TicketingService {
    private final SeatPriceCalculator seatPriceCalculator;
    private final DiscountResolver discountResolver;
    private final LoyaltyPolicy loyaltyPolicy;
    private final NotificationService notificationService;

    public TicketingService(
            SeatPriceCalculator seatPriceCalculator,
            DiscountResolver discountResolver,
            LoyaltyPolicy loyaltyPolicy,
            NotificationService notificationService
    ) {
        this.seatPriceCalculator = seatPriceCalculator;
        this.discountResolver = discountResolver;
        this.loyaltyPolicy = loyaltyPolicy;
        this.notificationService = notificationService;
    }

    /**
     * Ham tinh toan cot loi chi dieu phoi quy trinh dat ve.
     * Khi them loai ghe, them ma khuyen mai, doi tich diem hoac doi kenh thong bao
     * thi chi can them class moi implements interface tuong ung, khong sua ham nay.
     */
    public Ticket bookTicket(User user, ShowTime showTime, List<Seat> seats, String discountCode) {
        double originalTotal = seatPriceCalculator.calculate(showTime, seats);
        double finalTotal = discountResolver.resolve(discountCode).apply(originalTotal);

        int loyaltyPoints = loyaltyPolicy.calculatePoints(finalTotal);
        user.addPoints(loyaltyPoints);

        notificationService.notify(user, "Ticket booked!");
        return new Ticket(user, showTime, seats, finalTotal);
    }
}
