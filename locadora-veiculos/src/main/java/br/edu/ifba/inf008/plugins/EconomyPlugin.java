package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.model.Vehicle;
import br.edu.ifba.inf008.interfaces.IPlugin;
import java.util.Map;

public class EconomyPlugin extends Vehicle implements IPlugin {

    public EconomyPlugin(int id, String make, String model, double baseRate) {
        super(id, make, model, baseRate);
    }

    @Override
    public boolean init() {
        return true;
    }

    @Override
    public double calculateTotal(int days, double manualBaseRate, double manualInsurance, Map<String, Double> additionalFees) {
        return (manualBaseRate * days) + manualInsurance + sumOnlyFees(additionalFees);
    }
}