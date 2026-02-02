package br.edu.ifba.inf008.view;

import br.edu.ifba.inf008.interfaces.IReportPlugin;
import br.edu.ifba.inf008.model.RentalReportItem;
import br.edu.ifba.inf008.model.Vehicle;
import br.edu.ifba.inf008.model.VehicleView;
import br.edu.ifba.inf008.persistence.ClientDAO;
import br.edu.ifba.inf008.persistence.RentalDAO;
import br.edu.ifba.inf008.persistence.VehicleDAO;
import br.edu.ifba.inf008.plugins.PluginFactory;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Date;
import java.sql.SQLException;

public class MainController {

    @FXML private ComboBox<String> comboClient;
    @FXML private ComboBox<String> comboVehicleType;
    @FXML private TableView<VehicleView> tableVehicles;
    @FXML private TableColumn<VehicleView, String> colMake;
    @FXML private TableColumn<VehicleView, String> colModel;
    @FXML private TableColumn<VehicleView, Integer> colYear;
    @FXML private TableColumn<VehicleView, String> colFuel;
    @FXML private TableColumn<VehicleView, String> colTrans;
    @FXML private TableColumn<VehicleView, Double> colMileage;

    @FXML private DatePicker dpStart;
    @FXML private DatePicker dpEnd;
    @FXML private TextField txtLocation;
    @FXML private TextField txtBaseRate;
    @FXML private TextField txtInsurance;
    @FXML private Label lblAdditionalFees;
    @FXML private Label lblTotal;

    @FXML private PieChart pieChartFuel;
    @FXML private TableView<RentalReportItem> tableReport;
    @FXML private TableColumn<RentalReportItem, Integer> repId;
    @FXML private TableColumn<RentalReportItem, String> repClient;
    @FXML private TableColumn<RentalReportItem, String> repMake;
    @FXML private TableColumn<RentalReportItem, String> repModel;
    @FXML private TableColumn<RentalReportItem, Date> repDate;
    @FXML private TableColumn<RentalReportItem, Double> repTotal;

    @FXML private TableColumn<RentalReportItem, String> repStatus;
    @FXML private TableColumn<RentalReportItem, String> repLocation;

    private ClientDAO clientDAO = new ClientDAO();
    private VehicleDAO vehicleDAO = new VehicleDAO();
    private RentalDAO rentalDAO = new RentalDAO();

    @FXML
    public void initialize() {
        configurarTabelas();
        carregarClientes();
        carregarTiposVeiculos();

        comboVehicleType.setOnAction(event -> atualizarTabelaVeiculos());

        dpStart.valueProperty().addListener((obs, oldV, newV) -> calcularTotal());
        dpEnd.valueProperty().addListener((obs, oldV, newV) -> calcularTotal());
        txtBaseRate.textProperty().addListener((o, old, newV) -> calcularTotal());
        txtInsurance.textProperty().addListener((o, old, newV) -> calcularTotal());

        tableVehicles.getSelectionModel().selectedItemProperty().addListener((obs, oldV, novoCarro) -> {
            if (novoCarro != null) {
                txtBaseRate.setText(String.format("%.2f", novoCarro.getBaseRate()).replace(",", "."));
                txtInsurance.setText("20.00");

                String taxasStr = novoCarro.getFees().keySet().stream()
                        .filter(k -> k.endsWith("_fee"))
                        .collect(Collectors.joining(", "));
                lblAdditionalFees.setText(taxasStr.isEmpty() ? "Nenhuma taxa extra" : taxasStr);
            }
            calcularTotal();
        });
    }

    @FXML
    public void handleConfirmRental() {
        try {
            String emailCliente = comboClient.getValue();
            VehicleView veiculoSelecionado = tableVehicles.getSelectionModel().getSelectedItem();
            LocalDate inicio = dpStart.getValue();
            LocalDate fim = dpEnd.getValue();
            String local = txtLocation.getText();
            String txtDiaria = txtBaseRate.getText();
            String txtSeguro = txtInsurance.getText();

            if (emailCliente == null || veiculoSelecionado == null || inicio == null || fim == null || local.isEmpty() || txtDiaria.isEmpty() || txtSeguro.isEmpty()) {
                exibirErro("Preencha todos os campos.");
                return;
            }

            long dias = ChronoUnit.DAYS.between(inicio, fim);
            if (dias <= 0) { exibirErro("Datas inválidas."); return; }

            int idCliente = clientDAO.getClientIdByEmail(emailCliente);
            if (idCliente == -1) { exibirErro("Cliente não encontrado."); return; }

            double diariaManual = Double.parseDouble(txtDiaria.replace(",", "."));
            double seguroManual = Double.parseDouble(txtSeguro.replace(",", "."));

            Vehicle plugin = PluginFactory.createVehiclePlugin(comboVehicleType.getValue(), veiculoSelecionado);
            if (plugin == null) {
                exibirErro("Plugin não encontrado.");
                return;
            }

            double valorTotal = plugin.calculateTotal((int) dias, diariaManual, seguroManual, veiculoSelecionado.getFees());

            rentalDAO.saveRental(veiculoSelecionado.getId(), idCliente, inicio, fim, local, diariaManual, seguroManual, valorTotal);
            vehicleDAO.rentVehicle(veiculoSelecionado.getId());

            atualizarTabelaVeiculos();

            if (tableReport.isVisible()) carregarRelatorio2();

            Alert sucesso = new Alert(Alert.AlertType.INFORMATION);
            sucesso.setContentText("Locação confirmada! Valor Total: R$ " + String.format("%.2f", valorTotal));
            sucesso.showAndWait();

            txtLocation.clear(); dpStart.setValue(null); dpEnd.setValue(null); lblTotal.setText("0.00");

        } catch (Exception e) { exibirErro(e.getMessage()); }
    }

    @FXML
    public void carregarRelatorio1() {
        IReportPlugin plugin = PluginFactory.createReportPlugin("Relatorio1");

        if (plugin != null) {
            pieChartFuel.setVisible(true);
            tableReport.setVisible(false);
            plugin.updateReport(pieChartFuel);
        } else {
            exibirAlertaPlugin("Relatorio1");
        }
    }

    @FXML
    public void carregarRelatorio2() {
        IReportPlugin plugin = PluginFactory.createReportPlugin("Relatorio2");

        if (plugin != null) {
            pieChartFuel.setVisible(false);
            tableReport.setVisible(true);
            plugin.updateReport(tableReport);
        } else {
            exibirAlertaPlugin("Relatorio2");
        }
    }

    private void calcularTotal() {
        VehicleView selecionado = tableVehicles.getSelectionModel().getSelectedItem();
        LocalDate inicio = dpStart.getValue();
        LocalDate fim = dpEnd.getValue();
        String tipoVeiculo = comboVehicleType.getValue();
        String txtDiaria = txtBaseRate.getText();
        String txtSeguro = txtInsurance.getText();

        if (selecionado == null || inicio == null || fim == null || tipoVeiculo == null || txtDiaria.isEmpty() || txtSeguro.isEmpty()) {
            lblTotal.setText("0.00");
            return;
        }

        try {
            long dias = ChronoUnit.DAYS.between(inicio, fim);
            if (dias <= 0) { lblTotal.setText("Data inválida"); return; }

            double diariaManual = Double.parseDouble(txtDiaria.replace(",", "."));
            double seguroManual = Double.parseDouble(txtSeguro.replace(",", "."));

            Vehicle plugin = PluginFactory.createVehiclePlugin(tipoVeiculo, selecionado);
            if (plugin != null) {
                double total = plugin.calculateTotal((int) dias, diariaManual, seguroManual, selecionado.getFees());
                lblTotal.setText(String.format("R$ %.2f", total));
            } else {
                lblTotal.setText("Plugin Off");
            }
        } catch (Exception e) {
            lblTotal.setText("Erro");
        }
    }

    private void devolverVeiculo(RentalReportItem item) {
        if ("COMPLETED".equals(item.getStatus())) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Este veículo já foi devolvido.");
            alert.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Devolução");
        alert.setHeaderText("Devolver " + item.getMake() + " " + item.getModel());
        alert.setContentText("Isso finalizará a locação e tornará o carro disponível.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            try {
                rentalDAO.finalizeRental(item.getId());

                carregarRelatorio2();

                atualizarTabelaVeiculos();

                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setContentText("Veículo devolvido com sucesso!");
                info.showAndWait();
            } catch (SQLException e) { exibirErro(e.getMessage()); }
        }
    }

    private void atualizarTabelaVeiculos() {
        String tipoSelecionado = comboVehicleType.getValue();
        if (tipoSelecionado == null) return;
        try {
            List<Map<String, Object>> dadosBanco = vehicleDAO.getVehiclesByType(tipoSelecionado);
            List<VehicleView> listaParaExibir = dadosBanco.stream()
                    .map(map -> new VehicleView(
                            (int) map.get("id"),
                            (String) map.get("make"),
                            (String) map.get("model"),
                            (int) map.get("year"),
                            (String) map.get("fuelType"),
                            (String) map.get("transmission"),
                            (double) map.get("mileage"),
                            (double) map.get("baseRate"),
                            (Map<String, Double>) map.get("fees")
                    )).collect(Collectors.toList());
            tableVehicles.setItems(FXCollections.observableArrayList(listaParaExibir));
        } catch (Exception e) { exibirErro(e.getMessage()); }
    }

    private void configurarTabelas() {
        colMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colFuel.setCellValueFactory(new PropertyValueFactory<>("fuelType"));
        colTrans.setCellValueFactory(new PropertyValueFactory<>("transmission"));
        colMileage.setCellValueFactory(new PropertyValueFactory<>("mileage"));

        repId.setCellValueFactory(new PropertyValueFactory<>("id"));
        repClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        repMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        repModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        repDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        repTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        repStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        repLocation.setCellValueFactory(new PropertyValueFactory<>("location"));

        ContextMenu contextMenu = new ContextMenu();
        MenuItem itemDevolver = new MenuItem("Devolver Veículo");
        itemDevolver.setOnAction(event -> {
            RentalReportItem selecionado = tableReport.getSelectionModel().getSelectedItem();
            if (selecionado != null) devolverVeiculo(selecionado);
        });
        contextMenu.getItems().add(itemDevolver);
        tableReport.setContextMenu(contextMenu);
    }

    private void carregarClientes() {
        try {
            comboClient.setItems(FXCollections.observableArrayList(clientDAO.getAllClientEmails()));
        } catch (Exception e) {
        }
    }

    private void carregarTiposVeiculos() {
        try {
            List<String> tipos = vehicleDAO.getAllVehicleTypes();
            comboVehicleType.setItems(FXCollections.observableArrayList(tipos));
        } catch (SQLException e) {
            exibirErro("Erro ao carregar tipos: " + e.getMessage());
        }
    }

    private void exibirAlertaPlugin(String nomePlugin) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro de Plugin");
        alert.setHeaderText("Funcionalidade Indisponível");
        alert.setContentText("O arquivo do plugin '" + nomePlugin + ".jar' foi removido ou não foi encontrado na pasta 'plugins'.");
        alert.showAndWait();
    }

    private void exibirErro(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}