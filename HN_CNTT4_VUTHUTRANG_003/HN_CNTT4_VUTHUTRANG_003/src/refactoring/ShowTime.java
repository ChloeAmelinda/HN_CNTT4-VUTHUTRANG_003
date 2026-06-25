package refactoring;

import java.time.LocalDateTime;

public class ShowTime {
    private final String movieName;
    private final LocalDateTime startTime;
    private final double basePrice;

    public ShowTime(String movieName, LocalDateTime startTime, double basePrice) {
        this.movieName = movieName;
        this.startTime = startTime;
        this.basePrice = basePrice;
    }

    public String getMovieName() {
        return movieName;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public double getBasePrice() {
        return basePrice;
    }
}
