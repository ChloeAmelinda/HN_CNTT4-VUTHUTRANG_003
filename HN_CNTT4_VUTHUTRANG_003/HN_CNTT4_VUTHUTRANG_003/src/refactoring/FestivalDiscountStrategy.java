package refactoring;

public class FestivalDiscountStrategy implements DiscountStrategy {
    private static final double DISCOUNT_AMOUNT = 40_000;

    @Override
    public String code() {
        return "FESTIVAL";
    }

    @Override
    public double apply(double totalPrice) {
        return Math.max(0, totalPrice - DISCOUNT_AMOUNT);
    }
}
