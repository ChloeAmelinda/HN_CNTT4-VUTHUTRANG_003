package refactoring;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DiscountResolver {
    private final Map<String, DiscountStrategy> discountMap = new HashMap<>();
    private final DiscountStrategy noDiscountStrategy = new NoDiscountStrategy();

    public DiscountResolver(List<DiscountStrategy> discountStrategies) {
        for (DiscountStrategy strategy : discountStrategies) {
            discountMap.put(strategy.code(), strategy);
        }
    }

    public DiscountStrategy resolve(String discountCode) {
        if (discountCode == null || discountCode.isBlank()) {
            return noDiscountStrategy;
        }
        return discountMap.getOrDefault(discountCode.toUpperCase(), noDiscountStrategy);
    }
}
