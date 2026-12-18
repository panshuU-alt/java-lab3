package org.example.simulation;

import org.example.service.Bank;

import java.util.Random;

/**
 * Поток выполняет заданное количество случайных переводов между случайными счетами банка
 */
public class TransferTask implements Runnable {
    private final Bank bank;
    private final int transfersCount;
    private final int maxAmountInKopecks;

    /**
     * @param bank банк, в котором выполняются переводы
     * @param transfersCount сколько переводов выполнить этому потоку
     * @param maxAmountInKopecks максимальная сумма одного перевода в копейках
     * @throws IllegalArgumentException если параметры некорректны
     */
    public TransferTask(Bank bank, int transfersCount, int maxAmountInKopecks) {
        if (bank == null || bank.getAccountCount() < 2) {
            throw new IllegalArgumentException("Для переводов нужен банк минимум с двумя счетами");
        }
        if (transfersCount < 0) {
            throw new IllegalArgumentException("Количество переводов не может быть отрицательным");
        }
        if (maxAmountInKopecks <= 0) {
            throw new IllegalArgumentException("Максимальная сумма перевода должна быть положительной");
        }
        this.bank = bank;
        this.transfersCount = transfersCount;
        this.maxAmountInKopecks = maxAmountInKopecks;
    }

    @Override
    public void run() {
        Random random = new Random();
        int accountCount = bank.getAccountCount();
        for (int i = 0; i < transfersCount; i++) {
            int from = random.nextInt(accountCount);
            int to = random.nextInt(accountCount);
            long amount = 1 + random.nextInt(maxAmountInKopecks);
            bank.transfer(from, to, amount);
        }
    }
}
