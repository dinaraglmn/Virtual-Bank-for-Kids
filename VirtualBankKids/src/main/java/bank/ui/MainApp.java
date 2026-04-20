package bank.ui;

import bank.model.*;
import bank.service.BankService;
import bank.service.StorageService;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/*
 * MainApp is the JavaFX entry point.
 * It connects:
 * - UI (JavaFX)
 * - Business logic (BankService)
 * - Persistence (StorageService + AppState)
 *
 * Architecture:
 * AppState = full application snapshot
 * BankService = business logic
 * StorageService = JSON save/load
 */
public class MainApp extends Application {

    // Currency formatter
    private final DecimalFormat moneyFormat = new DecimalFormat("#0.00");

    // Time formatter for transactions
    private final DateTimeFormatter timeFormat =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void start(Stage stage) {

        // Handles saving/loading JSON
        StorageService storage = new StorageService();

        // Handles logic like deposit, withdraw, tasks
        BankService bank = new BankService();

        // Temporary variable for safe initialization
        AppState temp;

        // Message label (system feedback)
        Label message = new Label();

        // ---------------- LOAD STATE ----------------
        try {
            temp = storage.load();
            if (temp == null) throw new RuntimeException();
            message.setText("Loaded state.json ✅");
        } catch (Exception e) {
            temp = new AppState();
            temp.setAccount(new Account("Kid", 0));
            temp.setTransactions(new ArrayList<>());
            temp.setTasks(new ArrayList<>());
            temp.setGoal(null);
            message.setText("Created new state.");
        }

        final AppState state = temp;

        bank.loadState(
                state.getAccount(),
                state.getTransactions(),
                state.getTasks()
        );

        // ---------------- UI CONTROLS ----------------

        Label ownerLabel = new Label();
        Label balanceLabel = new Label();

        TextField nameField = new TextField();
        nameField.setPromptText("Owner name");

        Button newAccountBtn = new Button("New Account");
        Button saveBtn = new Button("Save");
        Button loadBtn = new Button("Load");

        // Parent / Kid mode
        ToggleGroup modeGroup = new ToggleGroup();
        RadioButton parentMode = new RadioButton("Parent");
        RadioButton kidMode = new RadioButton("Kid");
        parentMode.setToggleGroup(modeGroup);
        kidMode.setToggleGroup(modeGroup);
        parentMode.setSelected(true);

        // Deposit controls
        TextField depositField = new TextField();
        depositField.setPromptText("Deposit amount");
        Button depositBtn = new Button("Deposit");

        // Withdraw controls
        TextField withdrawField = new TextField();
        withdrawField.setPromptText("Withdraw amount");
        Button withdrawBtn = new Button("Withdraw");

        // Goal controls
        TextField goalTitle = new TextField();
        goalTitle.setPromptText("Goal title");

        TextField goalTarget = new TextField();
        goalTarget.setPromptText("Target amount");

        Button setGoalBtn = new Button("Set Goal");
        ProgressBar goalProgress = new ProgressBar(0);
        Label goalStatus = new Label();

        // Task controls
        TextField taskTitle = new TextField();
        taskTitle.setPromptText("Task name");

        TextField taskReward = new TextField();
        taskReward.setPromptText("Reward");

        Button addTaskBtn = new Button("Add Task");
        Button completeTaskBtn = new Button("Complete Selected");

        ListView<String> taskList = new ListView<>();
        ListView<String> txList = new ListView<>();

        // ---------------- REFRESH UI ----------------
        Runnable refresh = () -> {

            ownerLabel.setText("Owner: " + bank.getAccount().getOwnerName());
            balanceLabel.setText("Balance: $" +
                    moneyFormat.format(bank.getAccount().getBalance()));

            // Update transactions with timestamp
            txList.getItems().clear();
            bank.getTransactions().forEach(t ->
                    txList.getItems().add(
                            t.getType() + " $"
                                    + moneyFormat.format(t.getAmount())
                                    + " (" + t.getTimestamp().format(timeFormat) + ")"
                    )
            );

            // Update tasks
            taskList.getItems().clear();
            bank.getTasks().forEach(t ->
                    taskList.getItems().add(
                            (t.isCompleted() ? "✅ " : "⏳ ")
                                    + t.getTitle()
                                    + " (+$" + moneyFormat.format(t.getReward()) + ")"
                    )
            );

            // Goal progress
            Goal g = state.getGoal();
            if (g != null) {
                double balance = bank.getAccount().getBalance();
                double progress = Math.min(balance / g.getTargetAmount(), 1.0);
                goalProgress.setProgress(progress);

                goalStatus.setText(
                        g.getTitle() + " | $" +
                                moneyFormat.format(balance) + " / $" +
                                moneyFormat.format(g.getTargetAmount())
                );
            } else {
                goalProgress.setProgress(0);
                goalStatus.setText("No goal set.");
            }
        };

        // ---------------- SAVE STATE ----------------
        Runnable save = () -> {
            try {
                state.setAccount(bank.getAccount());
                state.setTransactions(bank.getTransactions());
                state.setTasks(bank.getTasks());
                storage.save(state);
                message.setText("Saved ✅");
            } catch (Exception e) {
                message.setText("Save failed.");
            }
        };

        // ---------------- LOAD STATE ----------------
        Runnable load = () -> {
            try {
                AppState loaded = storage.load();
                bank.loadState(
                        loaded.getAccount(),
                        loaded.getTransactions(),
                        loaded.getTasks()
                );
                state.setAccount(loaded.getAccount());
                state.setTransactions(loaded.getTransactions());
                state.setTasks(loaded.getTasks());
                state.setGoal(loaded.getGoal());

                refresh.run();
                message.setText("Loaded ✅");
            } catch (Exception ex) {
                message.setText("Load failed.");
            }
        };

        // ---------------- MODE LOGIC ----------------
        Runnable applyMode = () -> {
            boolean isParent = parentMode.isSelected();

            setGoalBtn.setDisable(!isParent);
            goalTitle.setDisable(!isParent);
            goalTarget.setDisable(!isParent);
            addTaskBtn.setDisable(!isParent);
            taskTitle.setDisable(!isParent);
            taskReward.setDisable(!isParent);

            completeTaskBtn.setDisable(isParent);
        };

        parentMode.setOnAction(e -> applyMode.run());
        kidMode.setOnAction(e -> applyMode.run());
        applyMode.run();

        // ---------------- BUTTON ACTIONS ----------------

        depositBtn.setOnAction(e -> {
            try {
                double amount = Double.parseDouble(depositField.getText());
                if (amount <= 0) throw new RuntimeException();
                bank.deposit(amount);
                depositField.clear();
                save.run();
                refresh.run();
            } catch (Exception ex) {
                message.setText("Invalid deposit amount.");
            }
        });

        withdrawBtn.setOnAction(e -> {
            try {
                double amount = Double.parseDouble(withdrawField.getText());
                if (amount <= 0) throw new RuntimeException();
                bank.withdraw(amount);
                withdrawField.clear();
                save.run();
                refresh.run();
            } catch (Exception ex) {
                message.setText("Invalid withdraw amount.");
            }
        });

        addTaskBtn.setOnAction(e -> {
            try {
                double reward = Double.parseDouble(taskReward.getText());
                if (reward <= 0) throw new RuntimeException();
                bank.addTask(taskTitle.getText(), reward);
                taskTitle.clear();
                taskReward.clear();
                save.run();
                refresh.run();
            } catch (Exception ex) {
                message.setText("Invalid task.");
            }
        });

        completeTaskBtn.setOnAction(e -> {
            int idx = taskList.getSelectionModel().getSelectedIndex();
            if (idx >= 0) {
                bank.completeTask(idx);
                save.run();
                refresh.run();
            }
        });

        newAccountBtn.setOnAction(e -> {
            if (!nameField.getText().isBlank()) {
                bank.createAccount(nameField.getText());
                state.setGoal(null);
                save.run();
                refresh.run();
            }
        });

        setGoalBtn.setOnAction(e -> {
            try {
                double target = Double.parseDouble(goalTarget.getText());
                if (target <= 0) throw new RuntimeException();
                state.setGoal(new Goal(goalTitle.getText(), target));
                save.run();
                refresh.run();
            } catch (Exception ex) {
                message.setText("Invalid goal.");
            }
        });

        saveBtn.setOnAction(e -> save.run());
        loadBtn.setOnAction(e -> load.run());

        refresh.run();

        HBox topRow = new HBox(10, nameField, newAccountBtn, saveBtn, loadBtn);
        HBox modeRow = new HBox(10, new Label("Mode:"), parentMode, kidMode);

        VBox root = new VBox(10,
                topRow,
                modeRow,
                ownerLabel,
                balanceLabel,
                new HBox(10, depositField, depositBtn),
                new HBox(10, withdrawField, withdrawBtn),
                new Label("Goal"),
                new HBox(10, goalTitle, goalTarget, setGoalBtn),
                goalProgress,
                goalStatus,
                new Label("Tasks"),
                new HBox(10, taskTitle, taskReward, addTaskBtn, completeTaskBtn),
                taskList,
                new Label("Transactions"),
                txList,
                message
        );

        root.setPadding(new Insets(15));

        stage.setScene(new Scene(root, 760, 680));
        stage.setTitle("Virtual Bank");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}