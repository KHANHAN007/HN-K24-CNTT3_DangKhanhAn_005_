package refactoring;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class TransferService {
    private final FeeStrategyFactory feeStrategyFactory;
    private final List<TransferTask> postTransferTasks;

    public TransferService(FeeStrategyFactory feeStrategyFactory, List<TransferTask> postTransferTasks) {
        this.feeStrategyFactory = Objects.requireNonNull(feeStrategyFactory, "feeStrategyFactory");
        this.postTransferTasks = List.copyOf(postTransferTasks);
    }

    public Transaction processTransfer(Account fromAccount, Account toAccount, BigDecimal amount,
                                       TransferType transferType) {
        validateTransfer(fromAccount, toAccount, amount, transferType);

        BigDecimal fee = feeStrategyFactory.getStrategy(transferType).calculate(amount);
        fromAccount.deduct(amount.add(fee));
        toAccount.add(amount);

        Transaction transaction = Transaction.success(fromAccount, toAccount, amount, fee);
        postTransferTasks.forEach(task -> task.execute(transaction));
        return transaction;
    }

    private void validateTransfer(Account fromAccount, Account toAccount, BigDecimal amount, TransferType transferType) {
        Objects.requireNonNull(fromAccount, "fromAccount");
        Objects.requireNonNull(toAccount, "toAccount");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(transferType, "transferType");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
    }
}
