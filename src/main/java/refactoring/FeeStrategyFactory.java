package refactoring;

import java.util.List;

public class FeeStrategyFactory {
    private final List<FeeStrategy> strategies;

    public FeeStrategyFactory(List<FeeStrategy> strategies) {
        this.strategies = List.copyOf(strategies);
    }

    public FeeStrategy getStrategy(TransferType transferType) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(transferType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported transfer type: " + transferType));
    }
}
