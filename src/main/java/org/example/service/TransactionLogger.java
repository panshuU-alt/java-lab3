package org.example.service;

import org.example.model.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Журнал транзакций. Потокобезопасен: внутри используется
 * {@link ConcurrentLinkedQueue}, поэтому потоки могут писать в журнал одновременно.
 * Класс ничего не выводит на экран.
 */
public class TransactionLogger {
    private final ConcurrentLinkedQueue<Transaction> transactions = new ConcurrentLinkedQueue<>();

    /**
     * Добавляет запись в журнал.
     *
     * @param transaction транзакция
     */
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    /**
     * @return копия всех записей журнала
     */
    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    /**
     * @return количество успешных операций
     */
    public long getSuccessfulCount() {
        return transactions.stream()
                .filter(t -> t.getStatus() == Transaction.Status.SUCCESS)
                .count();
    }

    /**
     * @return количество отклонённых операций
     */
    public long getRejectedCount() {
        return transactions.stream()
                .filter(t -> t.getStatus() == Transaction.Status.REJECTED)
                .count();
    }
}
