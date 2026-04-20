package bank.service;

import bank.model.Account;
import bank.model.Task;
import bank.model.Transaction;

import java.util.ArrayList;
import java.util.List;

public class BankService {
    private Account account;
    private List<Transaction> transactions = new ArrayList<>();
    private List<Task> tasks = new ArrayList<>();

    public void createAccount(String name) {
        this.account = new Account(name, 0);
        this.transactions.clear();
        this.tasks.clear();
    }

    // ✅ NEW: 3-argument loadState
    public void loadState(Account account, List<Transaction> transactions, List<Task> tasks) {
        this.account = (account != null) ? account : new Account("Kid", 0);
        this.transactions = (transactions != null) ? transactions : new ArrayList<>();
        this.tasks = (tasks != null) ? tasks : new ArrayList<>();
    }

    public Account getAccount() {
        return account;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive");
        account.setBalance(account.getBalance() + amount);
        transactions.add(new Transaction("DEPOSIT", amount));
    }

    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdraw must be positive");
        if (amount > account.getBalance()) throw new IllegalArgumentException("Not enough balance");
        account.setBalance(account.getBalance() - amount);
        transactions.add(new Transaction("WITHDRAW", amount));
    }

    public void addTask(String title, double reward) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Task title can't be empty");
        if (reward <= 0) throw new IllegalArgumentException("Reward must be positive");
        tasks.add(new Task(title.trim(), reward));
    }

    public void completeTask(int index) {
        if (index < 0 || index >= tasks.size()) throw new IllegalArgumentException("Select a task first");
        Task t = tasks.get(index);
        if (t.isCompleted()) throw new IllegalArgumentException("Task already completed");
        t.markCompleted();
        deposit(t.getReward()); // reward is deposited and logged as transaction
    }
}