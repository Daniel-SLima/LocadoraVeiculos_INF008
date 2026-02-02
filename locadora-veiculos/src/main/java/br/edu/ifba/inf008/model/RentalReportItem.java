package br.edu.ifba.inf008.model;

import java.util.Date;

public class RentalReportItem {

    private int id;
    private String clientName;
    private String make;
    private String model;
    private Date date;
    private double total;
    private String status;
    private String location;

    public RentalReportItem(int id, String clientName, String make, String model, Date date, double total, String status, String location) {
        this.id = id;
        this.clientName = clientName;
        this.make = make;
        this.model = model;
        this.date = date;
        this.total = total;
        this.status = status;
        this.location = location;
    }

    public int getId() {
        return id;
    }

    public String getClientName() {
        return clientName;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public Date getDate() {
        return date;
    }

    public double getTotal() {
        return total;
    }

    public String getStatus() {
        return status;
    }

    public String getLocation() {
        return location;
    }
}