package smartenergyd14;

public class TariffPlan {
    private String categoryName;
    private double ratePerKwh;

    public TariffPlan(String categoryName, double ratePerKwh) {
        this.categoryName = categoryName;
        this.ratePerKwh = ratePerKwh;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public double getRatePerKwh() {
        return ratePerKwh;
    }
}