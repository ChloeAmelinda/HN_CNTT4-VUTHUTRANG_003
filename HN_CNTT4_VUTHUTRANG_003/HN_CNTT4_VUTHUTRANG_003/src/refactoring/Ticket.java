package refactoring;

import java.util.List;

public class Ticket {
    private final User user;
    private final ShowTime showTime;
    private final List<Seat> seats;
    private final double totalPrice;

    public Ticket(User user, ShowTime showTime, List<Seat> seats, double totalPrice) {
        this.user = user;
        this.showTime = showTime;
        this.seats = List.copyOf(seats);
        this.totalPrice = totalPrice;
    }

    public User getUser() {
        return user;
    }

    public ShowTime getShowTime() {
        return showTime;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public double getTotalPrice() {
        return totalPrice;
    }
}
