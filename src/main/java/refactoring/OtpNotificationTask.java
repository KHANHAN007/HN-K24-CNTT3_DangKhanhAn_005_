package refactoring;

public class OtpNotificationTask implements TransferTask {
    @Override
    public void execute(Transaction transaction) {
        System.out.printf("Sending OTP for transaction %s to user email...%n", transaction.id());
    }
}
