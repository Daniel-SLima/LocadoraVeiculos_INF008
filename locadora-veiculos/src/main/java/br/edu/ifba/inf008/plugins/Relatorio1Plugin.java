package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.interfaces.IReportPlugin;
import br.edu.ifba.inf008.persistence.ReportDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;
import java.util.Map;

public class Relatorio1Plugin implements IReportPlugin {

    @Override
    public void updateReport(Object component) {
        if (component instanceof PieChart) {
            PieChart chart = (PieChart) component;
            ReportDAO dao = new ReportDAO();
            try {
                Map<String, Integer> stats = dao.getVehiclesByFuelType();
                ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();

                for (Map.Entry<String, Integer> entry : stats.entrySet()) {
                    chartData.add(new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()));
                }
                chart.setData(chartData);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}