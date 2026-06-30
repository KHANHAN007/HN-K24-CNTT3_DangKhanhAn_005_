package refactoring;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SwiftFeeStrategy implements FeeStrategy {
    private static final BigDecimal PERCENT_FEE = BigDecimal.valueOf(0.05);
    private static final BigDecimal FIXED_FEE = BigDecimal.valueOf(50_000);

    @Override
    public boolean supports(TransferType transferType) {
        return transferType == TransferType.SWIFT;
    }

    @Override
    public BigDecimal calculate(BigDecimal amount) {
        return amount.multiply(PERCENT_FEE)
                .add(FIXED_FEE)
                .setScale(0, RoundingMode.HALF_UP);
    }
}
