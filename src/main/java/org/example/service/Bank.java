package org.example.service;

import org.example.exception.AccountNotFoundException;
import org.example.exception.InsufficientFundsException;
import org.example.model.Account;
import org.example.model.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Банк хранит счета, выполняет операции над ними и ведёт журнал транзакций
 * <p>
 * Перевод блокирует (через {@code synchronized}) оба счёта в порядке возрастания их номеров
 * <p>
 * 2 потока никогда не ждут друг друга по кругу, поэтому deadlock невозможен
 * <p>
 * Операции {@link #deposit}, {@link #withdraw} и {@link #transfer} не бросают
 * исключения наружу, а записывают в журнал отклонённую транзакцию и возвращают {@code false}
 */
public class Bank {
    private final List<Account> accounts = new ArrayList<>();
    private final TransactionLogger logger = new TransactionLogger();
    private final AtomicLong transactionIdGenerator = new AtomicLong(1);

    /**
     * Создаёт новый счёт
     *
     * @param initialBalanceInKopecks начальный баланс в копейках
     * @return созданный счёт
     * @throws IllegalArgumentException если начальный баланс отрицательный
     */
    public Account createAccount(long initialBalanceInKopecks) {
        Account account = new Account(accounts.size(), initialBalanceInKopecks);
        accounts.add(account);
        return account;
    }

    /**
     * @param id номер счёта
     * @return счёт с указанным номером
     * @throws AccountNotFoundException если счёта с таким номером нет
     */
    public Account getAccount(int id) throws AccountNotFoundException {
        if (id < 0 || id >= accounts.size()) {
            throw new AccountNotFoundException(id);
        }
        return accounts.get(id);
    }

    /**
     * @return копия списка всех счетов
     */
    public List<Account> getAccounts() {
        return new ArrayList<>(accounts);
    }

    /**
     * @return количество счетов в банке
     */
    public int getAccountCount() {
        return accounts.size();
    }

    /**
     * @return журнал транзакций банка
     */
    public TransactionLogger getLogger() {
        return logger;
    }

    /**
     * Пополняет счёт и записывает операцию в журнал
     *
     * @param accountId номер счёта
     * @param amountInKopecks сумма в копейках
     * @return {@code true}, если пополнение выполнено
     */
    public boolean deposit(int accountId, long amountInKopecks) {
        long id = transactionIdGenerator.getAndIncrement();
        try {
            Account account = getAccount(accountId);
            account.deposit(amountInKopecks);
            logger.addTransaction(new Transaction(id, -1, accountId, amountInKopecks,
                    Transaction.Status.SUCCESS, "Пополнение"));
            return true;
        } catch (AccountNotFoundException e) {
            return reject(id, -1, accountId, amountInKopecks, e.getMessage());
        } catch (IllegalArgumentException e) {
            return reject(id, -1, accountId, amountInKopecks, e.getMessage());
        }
    }

    /**
     * Снимает деньги со счёта и записывает операцию в журнал
     *
     * @param accountId номер счёта
     * @param amountInKopecks сумма в копейках
     * @return {@code true}, если снятие выполнено, {@code false}, если оно отклонено
     */
    public boolean withdraw(int accountId, long amountInKopecks) {
        long id = transactionIdGenerator.getAndIncrement();
        try {
            Account account = getAccount(accountId);
            account.withdraw(amountInKopecks);
            logger.addTransaction(new Transaction(id, accountId, -1, amountInKopecks,
                    Transaction.Status.SUCCESS, "Снятие"));
            return true;
        } catch (AccountNotFoundException e) {
            return reject(id, accountId, -1, amountInKopecks, e.getMessage());
        } catch (InsufficientFundsException e) {
            return reject(id, accountId, -1, amountInKopecks, e.getMessage());
        } catch (IllegalArgumentException e) {
            return reject(id, accountId, -1, amountInKopecks, e.getMessage());
        }
    }

    /**
     * Переводит деньги между счетами
     * <p>
     * Либо деньги списаны и зачислены,
     * либо перевод отклонён и балансы не изменились
     * <p>
     * Результат в любом случае попадает в журнал
     *
     * @param fromId счёт-отправитель
     * @param toId счёт-получатель
     * @param amountInKopecks сумма в копейках
     * @return {@code true}, если перевод выполнен
     */
    public boolean transfer(int fromId, int toId, long amountInKopecks) {
        long id = transactionIdGenerator.getAndIncrement();

        if (fromId == toId) {
            return reject(id, fromId, toId, amountInKopecks, "Перевод на тот же счёт");
        }
        if (amountInKopecks <= 0) {
            return reject(id, fromId, toId, amountInKopecks, "Некорректная сумма");
        }

        try {
            Account from = getAccount(fromId);
            Account to = getAccount(toId);

            Account first = fromId < toId ? from : to;
            Account second = fromId < toId ? to : from;

            synchronized (first) {
                synchronized (second) {
                    if (!to.canDeposit(amountInKopecks)) {
                        return reject(id, fromId, toId, amountInKopecks, "Переполнение баланса получателя");
                    }
                    from.withdraw(amountInKopecks);
                    to.deposit(amountInKopecks);
                    logger.addTransaction(new Transaction(id, fromId, toId, amountInKopecks,
                            Transaction.Status.SUCCESS, "Перевод выполнен"));
                }
            }
            return true;
        } catch (AccountNotFoundException e) {
            return reject(id, fromId, toId, amountInKopecks, e.getMessage());
        } catch (InsufficientFundsException e) {
            return reject(id, fromId, toId, amountInKopecks, e.getMessage());
        }
    }

    private boolean reject(long id, int fromId, int toId, long amountInKopecks, String message) {
        logger.addTransaction(new Transaction(id, fromId, toId, amountInKopecks,
                Transaction.Status.REJECTED, message));
        return false;
    }

    /**
     * Считает общую сумму на всех счетах (чтобы проверить сохранение денег)
     *
     * @return сумма в копейках
     */
    public long getTotalBalance() {
        long total = 0;
        for (Account account : accounts) {
            total += account.getBalance();
        }
        return total;
    }
}
