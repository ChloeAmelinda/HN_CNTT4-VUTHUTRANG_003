package refactoring;

public class StudentDiscountStrategy implements DiscountStrategy {
    @Override
    public String code() {
        return "STUDENT";
    }

    @Override
    public double apply(double totalPrice) {
        return totalPrice * 0.9;
    }
}
