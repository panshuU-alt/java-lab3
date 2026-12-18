package org.example.simulation;

import org.example.service.Bank;

/**
 * Создаёт несколько потоков, каждый выполняет свою часть случайных переводов,
 * и ждёт их завершения с помощью {@code join()}
 */
public class Simulation {

    private Simulation() {
    }

    /**
     * Выполняет переводы в нескольких потоках
     *
     * @param bank  банк
     * @param threadsCount количество потоков
     * @param transfersCount общее количество переводов
     * @param maxAmountInKopecks максимальная сумма одного перевода в копейках
     * @return время выполнения в миллисекундах
     * @throws InterruptedException если ожидание потоков было прервано
     * @throws IllegalArgumentException если параметры некорректны
     */
    public static long run(Bank bank, int threadsCount, int transfersCount, int maxAmountInKopecks)
            throws InterruptedException {
        if (threadsCount < 1) {
            throw new IllegalArgumentException("Должен быть хотя бы один поток");
        }
        if (transfersCount < 0) {
            throw new IllegalArgumentException("Количество переводов не может быть отрицательным");
        }

        Thread[] threads = new Thread[threadsCount];
        int perThread = transfersCount / threadsCount;
        int remainder = transfersCount % threadsCount;

        long start = System.currentTimeMillis();
        for (int i = 0; i < threadsCount; i++) {
            int count = perThread + (i < remainder ? 1 : 0);
            threads[i] = new Thread(new TransferTask(bank, count, maxAmountInKopecks));
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return System.currentTimeMillis() - start;
    }
}
