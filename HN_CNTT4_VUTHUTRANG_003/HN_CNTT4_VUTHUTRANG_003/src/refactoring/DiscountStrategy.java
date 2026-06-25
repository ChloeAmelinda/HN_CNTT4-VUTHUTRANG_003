package refactoring;

public interface DiscountStrategy {
    String code();

    double apply(double totalPrice);
}
