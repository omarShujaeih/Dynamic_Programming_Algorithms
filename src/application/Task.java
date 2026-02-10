package application;

public class Task {

    private String name;

 
    private double timeUnits;

    private int value; 
    public Task(String name, double timeUnits, int value) {
        this.name = name;
        this.timeUnits = timeUnits;  
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public double getTimeUnits() {
        return timeUnits;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        return name + " (time=" + timeUnits + "h, value=" + value + ")";
    }
}
