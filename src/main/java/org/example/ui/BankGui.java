package org.example.ui;

import org.example.model.Account;
import org.example.model.Transaction;
import org.example.service.Bank;
import org.example.simulation.Simulation;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Окно банка, вызывает методы {@link Bank} (логика и синхронизация остаются в сервисе)
 * Сумма вводится как рубли, копейки
 */
public class BankGui extends JFrame {
    private static final int MAX_TRANSFER_AMOUNT_IN_KOPECKS = 300_000;

    private final Bank bank = new Bank();
    private final JTextField fromField = new JTextField("0", 5);
    private final JTextField toField = new JTextField("1", 5);
    private final JTextField amountField = new JTextField("100", 10);
    private final JTextField threadsField = new JTextField("8", 4);
    private final JTextField transfersField = new JTextField("10000", 6);
    private final JTextArea accountsArea = new JTextArea(12, 28);
    private final JTextArea journalArea = new JTextArea(12, 50);
    private final JLabel statusLabel = new JLabel("Создайте счета");
    private final JButton[] buttons;

    public BankGui() {
        super("Банковская система");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        accountsArea.setEditable(false);
        journalArea.setEditable(false);

        JButton create = new JButton("Создать счёт");
        JButton deposit = new JButton("Пополнить");
        JButton withdraw = new JButton("Снять");
        JButton transfer = new JButton("Перевести");
        JButton simulate = new JButton("Запустить симуляцию");
        buttons = new JButton[]{create, deposit, withdraw, transfer, simulate};

        create.addActionListener(e -> createAccount());
        deposit.addActionListener(e -> operate("deposit"));
        withdraw.addActionListener(e -> operate("withdraw"));
        transfer.addActionListener(e -> operate("transfer"));
        simulate.addActionListener(e -> runSimulation());

        JPanel ops = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ops.add(new JLabel("Со счёта:"));
        ops.add(fromField);
        ops.add(new JLabel("На счёт:"));
        ops.add(toField);
        ops.add(new JLabel("Сумма (руб,коп):"));
        ops.add(amountField);
        for (int i = 0; i < 4; i++) {
            ops.add(buttons[i]);
        }

        JPanel sim = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sim.add(new JLabel("Потоков:"));
        sim.add(threadsField);
        sim.add(new JLabel("Переводов:"));
        sim.add(transfersField);
        sim.add(simulate);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(ops);
        top.add(sim);

        JPanel center = new JPanel(new GridLayout(1, 2));
        center.add(new JScrollPane(accountsArea));
        center.add(new JScrollPane(journalArea));

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
        refresh();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankGui().setVisible(true));
    }

    private void createAccount() {
        try {
            bank.createAccount(ConsolePrinter.parseKopecks(amountField.getText()));
            setStatus("Создан счёт №" + (bank.getAccountCount() - 1));
        } catch (IllegalArgumentException e) {
            setStatus("Ошибка: " + e.getMessage());
        }
        refresh();
    }

    private void operate(String kind) {
        try {
            long amount = ConsolePrinter.parseKopecks(amountField.getText());
            int from = Integer.parseInt(fromField.getText().trim());
            int to = Integer.parseInt(toField.getText().trim());
            boolean ok;
            switch (kind) {
                case "deposit":
                    ok = bank.deposit(to, amount);
                    break;
                case "withdraw":
                    ok = bank.withdraw(from, amount);
                    break;
                default:
                    ok = bank.transfer(from, to, amount);
            }
            if (ok) {
                setStatus("Операция выполнена");
            } else {
                List<Transaction> all = bank.getLogger().getAllTransactions();
                setStatus("Отказ: " + all.get(all.size() - 1).getMessage());
            }
        } catch (NumberFormatException e) {
            setStatus("Ошибка: номер счёта должен быть целым числом");
        } catch (IllegalArgumentException e) {
            setStatus("Ошибка: " + e.getMessage());
        }
        refresh();
    }

    private void runSimulation() {
        int threads;
        int transfers;
        try {
            threads = Integer.parseInt(threadsField.getText().trim());
            transfers = Integer.parseInt(transfersField.getText().trim());
        } catch (NumberFormatException e) {
            setStatus("Ошибка: потоки и переводы — целые числа");
            return;
        }
        if (bank.getAccountCount() < 2) {
            setStatus("Для симуляции нужно минимум 2 счёта");
            return;
        }
        if (threads < 1 || threads > 64 || transfers < 1) {
            setStatus("Ошибка: потоков от 1 до 64, переводов не меньше 1");
            return;
        }

        for (JButton b : buttons) {
            b.setEnabled(false);
        }
        setStatus("Симуляция идёт...");
        long totalBefore = bank.getTotalBalance();
        new Thread(() -> {
            String result;
            try {
                long elapsed = Simulation.run(bank, threads, transfers, MAX_TRANSFER_AMOUNT_IN_KOPECKS);
                boolean same = totalBefore == bank.getTotalBalance();
                result = "Готово за " + elapsed + " мс. " + (same ? "Баланс системы сохранён" : "ОШИБКА: баланс нарушен!");
            } catch (InterruptedException e) {
                result = "Симуляция была прервана";
            }
            String text = result;
            SwingUtilities.invokeLater(() -> {
                for (JButton b : buttons) {
                    b.setEnabled(true);
                }
                setStatus(text);
                refresh();
            });
        }).start();
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    private void refresh() {
        StringBuilder sb = new StringBuilder();
        for (Account a : bank.getAccounts()) {
            sb.append("Счёт ").append(a.getId()).append(": ")
                    .append(ConsolePrinter.formatKopecks(a.getBalance())).append('\n');
        }
        sb.append("\nВсего: ").append(ConsolePrinter.formatKopecks(bank.getTotalBalance()));
        accountsArea.setText(sb.toString());

        List<Transaction> all = bank.getLogger().getAllTransactions();
        StringBuilder log = new StringBuilder("Записей: " + all.size()
                + " (успешных " + bank.getLogger().getSuccessfulCount()
                + ", отклонённых " + bank.getLogger().getRejectedCount() + ")\n");
        for (int i = Math.max(0, all.size() - 30); i < all.size(); i++) {
            log.append(ConsolePrinter.formatTransaction(all.get(i))).append('\n');
        }
        journalArea.setText(log.toString());
    }
}
