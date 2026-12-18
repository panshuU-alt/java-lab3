package org.example.model;

import org.example.exception.InsufficientFundsException;

/**
 * Банковский счёт (баланс хранится в копейках ({@code long}))
 * <p>
 * Методы счёта {@code synchronized}, пока один поток меняет баланс, другие ждут
 * Монитор счёта также использует {@link org.example.service.Bank}, чтобы выполнить перевод между двумя счетами атомарно
 */
public class Account {
    private final int id;
    private long balanceInKopecks;

    /**
     * Создаёт счёт с начальным балансом
     *
     * @param id номер счёта
     * @param initialBalanceInKopecks начальный баланс
     * @throws IllegalArgumentException если начальный баланс отрицательный
     */
    public Account(int id, long initialBalanceInKopecks) {
        if (initialBalanceInKopecks < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным");
        }
        this.id = id;
        this.balanceInKopecks = initialBalanceInKopecks;
    }

    /**
     * @return номер счёта
     */
    public int getId() {
        return id;
    }

    /**
     * Читает баланс
     *
     * @return баланс в копейках
     */
    public synchronized long getBalance() {
        return balanceInKopecks;
    }

    /**
     * Пополняет счёт
     *
     * @param amountInKopecks сумма пополнения
     * @throws IllegalArgumentException если сумма не положительная или баланс переполнится
     */
    public synchronized void deposit(long amountInKopecks) {
        if (amountInKopecks <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть положительной");
        }
        if (!canDeposit(amountInKopecks)) {
            throw new IllegalArgumentException("Переполнение баланса счёта " + id);
        }
        balanceInKopecks += amountInKopecks;
    }

    /**
     * Проверяет, что после пополнения баланс не выйдет за границы {@code long}
     *
     * @param amountInKopecks сумма пополнения в копейках
     * @return {@code true}, если пополнение безопасно
     */
    public synchronized boolean canDeposit(long amountInKopecks) {
        return balanceInKopecks <= Long.MAX_VALUE - amountInKopecks;
    }

    /**
     * Снимает деньги со счёта, отрицательный баланс запрещён
     *
     * @param amountInKopecks сумма снятия в копейках
     * @throws IllegalArgumentException если сумма не положительная
     * @throws InsufficientFundsException если на счёте не хватает денег
     */
    public synchronized void withdraw(long amountInKopecks) throws InsufficientFundsException {
        if (amountInKopecks <= 0) {
            throw new IllegalArgumentException("Сумма снятия должна быть положительной");
        }
        if (balanceInKopecks < amountInKopecks) {
            throw new InsufficientFundsException(id, amountInKopecks, balanceInKopecks);
        }
        balanceInKopecks -= amountInKopecks;
    }

}
