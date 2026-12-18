package org.example;

import org.example.service.Bank;
import org.example.simulation.Simulation;
import org.example.ui.ConsolePrinter;

import java.util.Random;

/**
 * Автоматическая демонстрация без ввода, создаёт банк, запускает параллельные переводы
 * и печатает итоговый отчёт
 * Интерактивная версия с меню запускается через {@link Main}
 */
public class Demo {
    private static final int ACCOUNTS_COUNT = 10;
    private static final int THREADS_COUNT = 8;
    private static final int TOTAL_TRANSFERS = 10_000;
    private static final int MIN_INITIAL_BALANCE = 100_000; // 1000 руб.
    private static final int MAX_INITIAL_BALANCE = 1_000_000; // 10 000 руб.
    private static final int MAX_TRANSFER_AMOUNT = 300_000; // 3000 руб.

    public static void main(String[] args) {
        Bank bank = new Bank();
        Random random = new Random();

        for (int i = 0; i < ACCOUNTS_COUNT; i++) {
            long balance = MIN_INITIAL_BALANCE + random.nextInt(MAX_INITIAL_BALANCE - MIN_INITIAL_BALANCE + 1);
            bank.createAccount(balance);
        }

        bank.deposit(0, 50_000); // +500 руб.
        bank.withdraw(1, 20_000); // -200 руб.
        bank.withdraw(2, Long.MAX_VALUE);
        bank.deposit(99, 10_000);

        long totalBefore = bank.getTotalBalance();
        System.out.println("Сумма перед переводами: " + ConsolePrinter.formatKopecks(totalBefore));
        System.out.println("Начальные балансы:");
        ConsolePrinter.printBalances(bank);

        try {
            long elapsed = Simulation.run(bank, THREADS_COUNT, TOTAL_TRANSFERS, MAX_TRANSFER_AMOUNT);
            ConsolePrinter.printReport(bank, totalBefore, elapsed);
        } catch (InterruptedException e) {
            System.out.println("Симуляция была прервана");
        }
    }
}
