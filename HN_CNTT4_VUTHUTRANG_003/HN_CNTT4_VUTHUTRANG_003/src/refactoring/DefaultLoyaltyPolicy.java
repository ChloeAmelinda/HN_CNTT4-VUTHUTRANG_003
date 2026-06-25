package refactoring;

public class DefaultLoyaltyPolicy implements LoyaltyPolicy {
    @Override
    public int calculatePoints(double paidAmount) {
        return (int) (paidAmount / 10_000);
    }
}
