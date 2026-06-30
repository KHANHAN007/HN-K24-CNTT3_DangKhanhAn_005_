package refactoring;

public class CoreBankingSyncTask implements TransferTask {
    @Override
    public void execute(Transaction transaction) {
        System.out.printf("Syncing transaction %s to core banking...%n", transaction.id());
    }
}
