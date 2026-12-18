package org.example.exception;

/**
 * Исключение - счёта с таким номером не существует
 */
public class AccountNotFoundException extends Exception {
    private final int accountId;

    /**
     * @param accountId номер счёта, которого нет в банке
     */
    public AccountNotFoundException(int accountId) {
        super("Счёт не существует: " + accountId);
        this.accountId = accountId;
    }

    public int getAccountId() {
        return accountId;
    }
}
