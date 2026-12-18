package org.example.model;

import java.util.Date;

/**
 * Запись в журнале транзакций
 * <p>
 * Одна операция (пополнение, снятие или перевод) и её результат
 */
public class Transaction {

    /**
     * Результат операции
     * <ul>
     *     <li>SUCCESS — операция выполнена</li>
     *     <li>REJECTED — операция отклонена (например, не хватило денег)</li>
     * </ul>
     */
    public enum Status {
        SUCCESS,
        REJECTED
    }

    private final long id;
    private final int fromAccountId;
    private final int toAccountId;
    private final long amountInKopecks;
    private final Date timestamp;
    private final Status status;
    private final String message;

    /**
     * @param id уникальный номер транзакции
     * @param fromAccountId счёт-отправитель (-1, если это пополнение)
     * @param toAccountId счёт-получатель (-1, если это снятие)
     * @param amountInKopecks сумма в копейках
     * @param status результат операции
     * @param message пояснение (например, причина отказа)
     */
    public Transaction(long id, int fromAccountId, int toAccountId, long amountInKopecks, Status status, String message) {
        this.id = id;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amountInKopecks = amountInKopecks;
        this.timestamp = new Date();
        this.status = status;
        this.message = message;
    }

    public long getId() {
        return id;
    }

    public int getFromAccountId() {
        return fromAccountId;
    }

    public int getToAccountId() {
        return toAccountId;
    }

    public long getAmountInKopecks() {
        return amountInKopecks;
    }

    /**
     * @return копия времени создания записи (чтобы объект остался неизменяемым)
     */
    public Date getTimestamp() {
        return new Date(timestamp.getTime());
    }

    public Status getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "Transaction #" + id +
                " | From: " + fromAccountId +
                " | To: " + toAccountId +
                " | Amount: " + amountInKopecks +
                " | Status: " + status +
                " | Time: " + timestamp +
                " | Message: " + message;
    }
}
