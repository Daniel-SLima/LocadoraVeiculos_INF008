package br.edu.ifba.inf008.model;

import java.util.Map;

public abstract class Vehicle {

    protected int id;
    protected String make;
    protected String model;
    protected double baseRate;

    public Vehicle(int id, String make, String model, double baseRate) {
        this.id = id;
        this.make = make;
        this.model = model;
        this.baseRate = baseRate;
    }

    public abstract double calculateTotal(int days, double manualBaseRate, double manualInsurance, Map<String, Double> additionalFees);

    protected double sumOnlyFees(Map<String, Double> fees) {
        if (fees == null) return 0.0;
        return fees.entrySet().stream()
                .filter(entry -> entry.getKey().endsWith("_fee"))
                .mapToDouble(Map.Entry::getValue)
                .sum();
    }

    public int getId() {
        return id;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public double getBaseRate() {
        return baseRate;
    }
}