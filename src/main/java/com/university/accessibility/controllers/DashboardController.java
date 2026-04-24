package com.university.accessibility.controllers;

import com.university.accessibility.models.Request;
import com.university.accessibility.models.User;
import com.university.accessibility.services.ComplaintService;
import com.university.accessibility.services.RequestService;
import com.university.accessibility.services.UserService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * Contrôleur du tableau de bord — design pastel lavender.
 */
public class DashboardController {

    @FXML private Label    welcomeLabel;
    @FXML private Label    totalRequestsLabel;
    @FXML private Label    pendingLabel;
    @FXML private Label    approvedLabel;
    @FXML private Label    rejectedLabel;
    @FXML private Label    totalComplaintsLabel;
    @FXML private Label    approvalRateLabel;
    @FXML private BarChart<String, Number> statusBarChart;
    @FXML private VBox     adminStatsBox;

    // Tableau des demandes récentes
    @FXML private TableView<Request>           recentRequestsTable;
    @FXML private TableColumn<Request, String> colStudent;
    @FXML private TableColumn<Request, String> colType;
    @FXML private TableColumn<Request, String> colStatus;

    private final RequestService   requestService   = new RequestService();
    private final ComplaintService complaintService = new ComplaintService();

    @FXML
    public void initialize() {
        User currentUser = UserService.getCurrentUser();
        if (currentUser == null) return;

        welcomeLabel.setText("Bonjour, " + currentUser.getFullName() + " 👋");

        setupRecentRequestsTable();

        if (currentUser.isAdmin()) {
            loadAdminDashboard();
        } else {
            loadStudentDashboard(currentUser.getUserId());
            if (adminStatsBox != null) {
                adminStatsBox.setVisible(false);
                adminStatsBox.setManaged(false);
            }
        }
    }

    /** Configure les colonnes du tableau des demandes récentes. */
    private void setupRecentRequestsTable() {
        if (recentRequestsTable == null) return;

        colStudent.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getStudentName() != null
                    ? data.getValue().getStudentName() : "-"));

        colType.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getRequestTypeLabel()));

        colStatus.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getStatusLabel()));
    }

    /** Charge les statistiques globales pour l'admin. */
    private void loadAdminDashboard() {
        int total      = requestService.countTotal();
        int pending    = requestService.countPending();
        int approved   = requestService.countApproved();
        int rejected   = requestService.countRejected();
        int underReview= requestService.countUnderReview();
        int complaints = complaintService.countTotal();

        totalRequestsLabel.setText(String.valueOf(total));
        pendingLabel.setText(String.valueOf(pending));
        approvedLabel.setText(String.valueOf(approved));
        if (rejectedLabel != null) rejectedLabel.setText(String.valueOf(rejected));
        totalComplaintsLabel.setText(String.valueOf(complaints));

        // Taux d'approbation
        int rate = total > 0 ? (approved * 100 / total) : 0;
        if (approvalRateLabel != null) approvalRateLabel.setText(rate + "%");

        // Graphique
        populateBarChart(pending, approved, underReview, rejected);

        // Tableau récent
        List<Request> allRequests = requestService.getAllRequests(UserService.getCurrentUser());
        if (allRequests != null && recentRequestsTable != null) {
            List<Request> recent = allRequests.stream().limit(5).toList();
            recentRequestsTable.setItems(FXCollections.observableArrayList(recent));
        }
    }

    /** Charge les statistiques personnelles pour un étudiant. */
    private void loadStudentDashboard(int userId) {
        List<Request> myRequests = requestService.getRequestsForStudent(userId);

        long pending  = myRequests.stream().filter(r -> "PENDING".equals(r.getStatus())).count();
        long approved = myRequests.stream().filter(r -> "APPROVED".equals(r.getStatus())).count();
        long rejected = myRequests.stream().filter(r -> "REJECTED".equals(r.getStatus())).count();
        long review   = myRequests.stream().filter(r -> "UNDER_REVIEW".equals(r.getStatus())).count();

        totalRequestsLabel.setText(String.valueOf(myRequests.size()));
        pendingLabel.setText(String.valueOf(pending));
        approvedLabel.setText(String.valueOf(approved));
        totalComplaintsLabel.setText("-");

        int rate = myRequests.size() > 0 ? (int)(approved * 100 / myRequests.size()) : 0;
        if (approvalRateLabel != null) approvalRateLabel.setText(rate + "%");

        populateBarChart((int)pending, (int)approved, (int)review, (int)rejected);

        if (recentRequestsTable != null) {
            recentRequestsTable.setItems(FXCollections.observableArrayList(myRequests));
        }
    }

    /** Remplit le graphique en barres. */
    private void populateBarChart(int pending, int approved, int underReview, int rejected) {
        if (statusBarChart == null) return;
        statusBarChart.getData().clear();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Attente",  pending));
        series.getData().add(new XYChart.Data<>("Approuvé", approved));
        series.getData().add(new XYChart.Data<>("Examen",   underReview));
        series.getData().add(new XYChart.Data<>("Rejeté",   rejected));
        statusBarChart.getData().add(series);
    }

    // ─── Navigation ──────────────────────────────────────────────

    @FXML public void navigateToRequests()   { loadView("requests.fxml"); }
    @FXML public void navigateToComplaints() { loadView("complaints.fxml"); }
    @FXML public void navigateToSearch()     { loadView("search.fxml"); }

    @FXML
    public void handleLogout() {
        new UserService().logout();
        loadView("login.fxml");
    }

    private void loadView(String fxmlFileName) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/university/accessibility/" + fxmlFileName)
            );
            Parent view = loader.load();
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            Scene scene = new Scene(view);
            scene.getStylesheets().add(
                getClass().getResource("/com/university/accessibility/styles.css").toExternalForm()
            );
            stage.setScene(scene);
        } catch (Exception e) {
            System.err.println("Erreur navigation : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
