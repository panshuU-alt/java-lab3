package org.example.exception;

/**
 * Исключение - на счёте не хватает денег для снятия или перевода
 * <p>
 */
public class InsufficientFundsException extends Exception {
    private final int accountId;
    private final long requestedInKopecks;
    private final long availableInKopecks;

    /**
     * @param accountId номер счёта, на котором не хватило денег
     * @param requestedInKopecks запрошенная сумма в копейках
     * @param availableInKopecks доступный остаток в копейках
     */
    public InsufficientFundsException(int accountId, long requestedInKopecks, long availableInKopecks) {
        super("Недостаточно средств на счёте " + accountId);
        this.accountId = accountId;
        this.requestedInKopecks = requestedInKopecks;
        this.availableInKopecks = availableInKopecks;
    }

    public int getAccountId() {
        return accountId;
    }

    public long getRequestedInKopecks() {
        return requestedInKopecks;
    }

    public long getAvailableInKopecks() {
        return availableInKopecks;
    }
}
