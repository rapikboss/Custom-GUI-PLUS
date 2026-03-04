package rapik.customgui.hud.setting;

public class DoubleSetting extends Setting {
    private double value;
    private final double defaultValue;
    private final double min;
    private final double max;
    private final double increment;

    public DoubleSetting(String name, double defaultValue, double min, double max, double increment) {
        super(name);
        this.value = defaultValue;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.increment = increment;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        double newValue = Math.round(value / increment) * increment;
        this.value = Math.max(min, Math.min(max, newValue));
    }

    public void reset() {
        this.value = defaultValue;
    }

    public double getDefaultValue() {
        return defaultValue;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }
}
