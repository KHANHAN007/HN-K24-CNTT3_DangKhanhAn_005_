package refactoring;

import java.math.BigDecimal;

public interface FeeStrategy {
    boolean supports(TransferType transferType);

    BigDecimal calculate(BigDecimal amount);
}
