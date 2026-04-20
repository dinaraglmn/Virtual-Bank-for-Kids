package bank.model;

import java.util.ArrayList;
import java.util.List;


public class AppState {

    private Account account;
    private Goal goal;
    private List<Transaction> transactions = new ArrayList<>();
    private List<Task> tasks = new ArrayList<>();
    public AppState() {}

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public Goal getGoal() {
        return goal;
    }

    public void setGoal(Goal goal) {
        this.goal = goal;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }
}