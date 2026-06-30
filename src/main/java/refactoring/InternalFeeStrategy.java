package refactoring;

import java.math.BigDecimal;

public class InternalFeeStrategy implements FeeStrategy {
    @Override
    public boolean supports(TransferType transferType) {
        return transferType == TransferType.INTERNAL;
    }

    @Override
    public BigDecimal calculate(BigDecimal amount) {
        return BigDecimal.ZERO;
    }
}
