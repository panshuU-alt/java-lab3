package org.example.ui;

import org.example.model.Account;
import org.example.model.Transaction;
import org.example.service.Bank;

import java.util.List;

/**
 * Вывод информации о банке в консоль
 */
public class ConsolePrinter {
    private static final long MAX_AMOUNT_IN_RUBLES = 1_000_000_000_000L;

    private ConsolePrinter() {
    }

    /**
     * @param kopecks сумма в копейках
     * @return строка вида 1000 руб. 05 коп.
     */
    public static String formatKopecks(long kopecks) {
        return String.format("%d руб. %02d коп.", kopecks / 100, kopecks % 100);
    }

    /**
     * Разбирает сумму в формате рубли, копейки
     *
     * @param text введённый текст
     * @return сумма в копейках
     * @throws IllegalArgumentException если формат неверный
     */
    public static long parseKopecks(String text) {
        text = text.trim();
        String[] parts = text.split("[,.]");
        if (parts.length == 0 || parts.length > 2) {
            throw new IllegalArgumentException("Введите сумму в формате 1000 или 1000,5 (рубли,копейки)");
        }
        long rubles;
        long kopecks = 0;
        try {
            rubles = Long.parseLong(parts[0].trim());
            if (parts.length == 2) {
                kopecks = Long.parseLong(parts[1].trim());
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Введите сумму в формате 1000 или 1000,5 (рубли,копейки)");
        }
        if (rubles < 0 || kopecks < 0 || text.startsWith("-")) {
            throw new IllegalArgumentException("Сумма не может быть отрицательной");
        }
        if (kopecks > 99) {
            throw new IllegalArgumentException("Копеек должно быть от 0 до 99");
        }
        if (rubles > MAX_AMOUNT_IN_RUBLES) {
            throw new IllegalArgumentException("Слишком большая сумма");
        }
        return rubles * 100 + kopecks;
    }

    /**
     * Печатает балансы всех счетов
     *
     * @param bank банк
     */
    public static void printBalances(Bank bank) {
        for (Account account : bank.getAccounts()) {
            System.out.println("  Счёт " + account.getId() + ": " + formatKopecks(account.getBalance()));
        }
    }

    /**
     * Печатает итоговый отчёт по симуляции
     *
     * @param bank банк
     * @param totalBefore общая сумма до переводов
     * @param elapsedMs время выполнения в миллисекундах
     */
    public static void printReport(Bank bank, long totalBefore, long elapsedMs) {
        long totalAfter = bank.getTotalBalance();
        List<Transaction> all = bank.getLogger().getAllTransactions();

        long transfersTotal = all.stream()
                .filter(t -> t.getFromAccountId() >= 0 && t.getToAccountId() >= 0)
                .count();
        long transfersOk = all.stream()
                .filter(t -> t.getFromAccountId() >= 0 && t.getToAccountId() >= 0)
                .filter(t -> t.getStatus() == Transaction.Status.SUCCESS)
                .count();

        System.out.println("\nБалансы после переводов:");
        printBalances(bank);
        System.out.println("\nИТОГО");
        System.out.println("Сумма до переводов: " + formatKopecks(totalBefore));
        System.out.println("Сумма после переводов: " + formatKopecks(totalAfter));
        System.out.println("Всего переводов: " + transfersTotal);
        System.out.println("Успешные переводы: " + transfersOk);
        System.out.println("Отклонённые переводы: " + (transfersTotal - transfersOk));
        System.out.println("Записей в журнале (вместе с пополнением и снятием): " + all.size());
        System.out.println("Время: " + elapsedMs + " мс");
        System.out.println(totalBefore == totalAfter
                ? "Баланс системы сохранён"
                : "ОШИБКА: баланс системы нарушен!");
    }

    /**
     * Печатает последние записи журнала
     *
     * @param bank банк
     * @param limit сколько последних записей показать
     */
    public static void printJournal(Bank bank, int limit) {
        List<Transaction> all = bank.getLogger().getAllTransactions();
        int from = Math.max(0, all.size() - limit);
        System.out.println("Записей в журнале: " + all.size() + " (показаны последние " + (all.size() - from) + ")");
        System.out.println("Успешных: " + bank.getLogger().getSuccessfulCount()
                + ", отклонённых: " + bank.getLogger().getRejectedCount());
        for (int i = from; i < all.size(); i++) {
            System.out.println(formatTransaction(all.get(i)));
        }
    }

    public static String formatTransaction(Transaction t) {
        String fromText = t.getFromAccountId() < 0 ? "касса" : "счёт " + t.getFromAccountId();
        String toText = t.getToAccountId() < 0 ? "касса" : "счёт " + t.getToAccountId();
        String status = t.getStatus() == Transaction.Status.SUCCESS ? "УСПЕХ" : "ОТКАЗ";
        return "#" + t.getId() + "  " + fromText + " -> " + toText + "  "
                + formatKopecks(t.getAmountInKopecks()) + "  [" + status + "]  " + t.getMessage();
    }
}
