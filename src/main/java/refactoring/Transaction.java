package refactoring;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Transaction(
        UUID id,
        Account fromAccount,
        Account toAccount,
        BigDecimal amount,
        BigDecimal fee,
        TransactionStatus status,
        Instant createdAt
) {
    public static Transaction success(Account fromAccount, Account toAccount, BigDecimal amount, BigDecimal fee) {
        return new Transaction(UUID.randomUUID(), fromAccount, toAccount, amount, fee, TransactionStatus.SUCCESS,
                Instant.now());
    }
}
