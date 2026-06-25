package refactoring;

public class NoDiscountStrategy implements DiscountStrategy {
    @Override
    public String code() {
        return "NO_DISCOUNT";
    }

    @Override
    public double apply(double totalPrice) {
        return totalPrice;
    }
}
