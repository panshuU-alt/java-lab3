package org.example.ui;

import org.example.model.Transaction;
import org.example.service.Bank;
import org.example.simulation.Simulation;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Консольное меню для работы с банком
 * {@code 1000} — 1000 руб., {@code 1000,5} — 1000 руб. 5 коп.
 * <p>
 * Ввод читается через {@link Scanner}
 * Некорректный ввод (буквы вместо числа, отрицательная сумма и тп) не приводит к падению,
 * программа сообщает об ошибке и просит повторить ввод.
 */
public class ConsoleMenu {
    private static final int MAX_THREADS = 64;
    private static final int MAX_TRANSFER_AMOUNT_IN_KOPECKS = 300_000; // в копейках

    private final Bank bank = new Bank();
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Главный цикл меню
     */
    public void run() {
        System.out.println("Банковская система. Счетов пока нет: создайте их пунктом 1.");

        boolean working = true;
        while (working) {
            printMenu();
            try {
                int choice = readInt("Ваш выбор: ");
                switch (choice) {
                    case 1:
                        createAccount();
                        break;
                    case 2:
                        deposit();
                        break;
                    case 3:
                        withdraw();
                        break;
                    case 4:
                        transfer();
                        break;
                    case 5:
                        ConsolePrinter.printBalances(bank);
                        System.out.println("Всего на счетах: " + ConsolePrinter.formatKopecks(bank.getTotalBalance()));
                        break;
                    case 6:
                        runSimulation();
                        break;
                    case 7:
                        ConsolePrinter.printJournal(bank, 20);
                        break;
                    case 0:
                        working = false;
                        break;
                    default:
                        System.out.println("Нет такого пункта меню");
                }
            } catch (NoSuchElementException e) {
                // ввод закрыт (например, Ctrl+D) — завершаем работу
                working = false;
            }
        }
        System.out.println("До свидания!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1 - Создать счёт");
        System.out.println("2 - Пополнить счёт");
        System.out.println("3 - Снять со счёта");
        System.out.println("4 - Перевести между счетами");
        System.out.println("5 - Показать счета");
        System.out.println("6 - Запустить симуляцию (много потоков)");
        System.out.println("7 - Показать журнал транзакций");
        System.out.println("0 - Выход");
        System.out.println("Сумма вводится как рубли,копейки: 1000 = 1000 руб., 1000,5 = 1000 руб. 5 коп.");
    }

    private void createAccount() {
        long rubles = readAmount("Начальный баланс (руб,коп): ");
        bank.createAccount(rubles);
        System.out.println("Создан счёт №" + (bank.getAccountCount() - 1));
    }

    private void deposit() {
        int to = readInt("Номер счёта: ");
        long rubles = readAmount("Сумма (руб,коп): ");
        printResult(bank.deposit(to, rubles), "Счёт пополнен");
    }

    private void withdraw() {
        int from = readInt("Номер счёта: ");
        long rubles = readAmount("Сумма (руб,коп): ");
        printResult(bank.withdraw(from, rubles), "Деньги сняты");
    }

    private void transfer() {
        int from = readInt("Со счёта №: ");
        int to = readInt("На счёт №: ");
        long rubles = readAmount("Сумма (руб,коп): ");
        printResult(bank.transfer(from, to, rubles), "Перевод выполнен");
    }

    private void runSimulation() {
        if (bank.getAccountCount() < 2) {
            System.out.println("Для симуляции нужно минимум 2 счёта");
            return;
        }
        int threads = readInt("Количество потоков (1-" + MAX_THREADS + "): ");
        int transfers = readInt("Количество переводов: ");
        if (threads < 1 || threads > MAX_THREADS) {
            System.out.println("Ошибка: потоков должно быть от 1 до " + MAX_THREADS);
            return;
        }
        if (transfers < 1) {
            System.out.println("Ошибка: переводов должно быть не меньше 1");
            return;
        }

        long totalBefore = bank.getTotalBalance();
        try {
            long elapsed = Simulation.run(bank, threads, transfers, MAX_TRANSFER_AMOUNT_IN_KOPECKS);
            ConsolePrinter.printReport(bank, totalBefore, elapsed);
        } catch (InterruptedException e) {
            System.out.println("Симуляция была прервана");
        }
    }


    private void printResult(boolean success, String successText) {
        if (success) {
            System.out.println(successText);
        } else {
            List<Transaction> all = bank.getLogger().getAllTransactions();
            System.out.println("Отказ: " + all.get(all.size() - 1).getMessage());
        }
    }

    /**
     * Читает целое число, при ошибке просит повторить ввод
     */
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число");
            }
        }
    }

    /**
     * Читает сумму в формате рубли, копейки и возвращает копейки
     * {@code 1000,50} = 1000 руб. 50 коп.
     * Разделителем может быть запятая или точка
     * При ошибке просит повторить ввод
     */
    private long readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return ConsolePrinter.parseKopecks(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }
}
