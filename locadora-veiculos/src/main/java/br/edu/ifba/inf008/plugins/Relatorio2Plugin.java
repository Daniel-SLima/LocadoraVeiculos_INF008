package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.interfaces.IReportPlugin;
import br.edu.ifba.inf008.model.RentalReportItem;
import br.edu.ifba.inf008.persistence.ReportDAO;
import javafx.collections.FXCollections;
import javafx.scene.control.TableView;
import java.util.List;

public class Relatorio2Plugin implements IReportPlugin {

    @Override
    public void updateReport(Object component) {
        if (component instanceof TableView) {
            TableView<RentalReportItem> table = (TableView<RentalReportItem>) component;
            ReportDAO dao = new ReportDAO();
            try {
                List<RentalReportItem> history = dao.getRentalHistory();
                table.setItems(FXCollections.observableArrayList(history));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}