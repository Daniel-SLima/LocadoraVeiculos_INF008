package br.edu.ifba.inf008.interfaces;

import java.util.Map;

public interface IPlugin {
    boolean init();
    double calculateTotal(int days, double manualBaseRate, double manualInsurance, Map<String, Double> additionalFees);
}