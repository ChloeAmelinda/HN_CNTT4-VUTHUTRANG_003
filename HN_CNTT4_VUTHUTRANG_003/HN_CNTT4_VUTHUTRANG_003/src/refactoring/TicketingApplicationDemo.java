package refactoring;

import java.time.LocalDateTime;
import java.util.List;

public class TicketingApplicationDemo {
    public static void main(String[] args) {
        SeatPriceCalculator priceCalculator = new SeatPriceCalculator(List.of(
                new StandardSeatPricingStrategy(),
                new VipSeatPricingStrategy(),
                new SweetboxSeatPricingStrategy()
        ));

        DiscountResolver discountResolver = new DiscountResolver(List.of(
                new StudentDiscountStrategy(),
                new FestivalDiscountStrategy()
        ));

        TicketingService ticketingService = new TicketingService(
                priceCalculator,
                discountResolver,
                new DefaultLoyaltyPolicy(),
                new PushNotificationService()
        );

        User user = new User("U001", "Vu Thu Trang");
        ShowTime showTime = new ShowTime("Rikkei Movie", LocalDateTime.now(), 80_000);
        List<Seat> seats = List.of(
                new Seat("A01", SeatType.STANDARD),
                new Seat("B01", SeatType.VIP),
                new Seat("C01", SeatType.SWEETBOX)
        );

        Ticket ticket = ticketingService.bookTicket(user, showTime, seats, "STUDENT");
        System.out.println("Tong tien sau giam gia: " + ticket.getTotalPrice());
        System.out.println("Diem tich luy cua user: " + user.getPoints());
    }
}
