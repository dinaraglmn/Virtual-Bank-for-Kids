package bank.model;

public class Goal {
    private String title;
    private double targetAmount;

    // Needed for Gson
    public Goal() {}

    public Goal(String title, double targetAmount) {
        this.title = title;
        this.targetAmount = targetAmount;
    }

    public String getTitle() {
        return title;
    }

    public double getTargetAmount() {
        return targetAmount;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setTargetAmount(double targetAmount) {
        this.targetAmount = targetAmount;
    }
}