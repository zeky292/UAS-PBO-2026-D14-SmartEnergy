package smartenergyd14;

public interface SavingPolicy {
    double simulateMonthlySaving(double currentMonthlyCost, double reductionPercent);
}