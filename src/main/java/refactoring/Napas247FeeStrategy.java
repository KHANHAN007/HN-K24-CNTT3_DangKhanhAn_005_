package refactoring;

import java.math.BigDecimal;

public class Napas247FeeStrategy implements FeeStrategy {
    private static final BigDecimal THRESHOLD = BigDecimal.valueOf(2_000_000);
    private static final BigDecimal LOW_AMOUNT_FEE = BigDecimal.valueOf(2_000);
    private static final BigDecimal HIGH_AMOUNT_FEE = BigDecimal.valueOf(5_000);

    @Override
    public boolean supports(TransferType transferType) {
        return transferType == TransferType.NAPAS_247;
    }

    @Override
    public BigDecimal calculate(BigDecimal amount) {
        return amount.compareTo(THRESHOLD) < 0 ? LOW_AMOUNT_FEE : HIGH_AMOUNT_FEE;
    }
}
