package br.edu.ifba.inf008.model;

import java.util.Map;

public class VehicleView {

    private int id;
    private String make;
    private String model;
    private int year;
    private String fuelType;
    private String transmission;
    private double mileage;
    private double baseRate;
    private Map<String, Double> fees;

    public VehicleView(int id, String make, String model, int year, String fuelType,
                       String transmission, double mileage, double baseRate, Map<String, Double> fees) {
        this.id = id;
        this.make = make;
        this.model = model;
        this.year = year;
        this.fuelType = fuelType;
        this.transmission = transmission;
        this.mileage = mileage;
        this.baseRate = baseRate;
        this.fees = fees;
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

    public int getYear() {
        return year;
    }

    public String getFuelType() {
        return fuelType;
    }

    public String getTransmission() {
        return transmission;
    }

    public double getMileage() {
        return mileage;
    }

    public double getBaseRate() {
        return baseRate;
    }

    public Map<String, Double> getFees() {
        return fees;
    }

    @Override
    public String toString() {
        return make + " " + model;
    }
}