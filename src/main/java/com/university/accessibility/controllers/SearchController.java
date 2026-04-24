package com.university.accessibility.controllers;

import com.university.accessibility.models.Request;
import com.university.accessibility.services.RequestService;
import com.university.accessibility.services.UserService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Contrôleur de l'écran de recherche et d'archivage.
 * Permet de filtrer les demandes et d'exporter les résultats en CSV.
 */
public class SearchController {

    // ─── Filtres de recherche ────────────────────────────────────────
    @FXML private TextField        studentNameField;
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private ComboBox<String> typeFilterCombo;
    @FXML private DatePicker       dateFromPicker;
    @FXML private DatePicker       dateToPicker;

    // ─── Tableau des résultats ───────────────────────────────────────
    @FXML private TableView<Request>          resultsTable;
    @FXML private TableColumn<Request, String> colId;
    @FXML private TableColumn<Request, String> colStudent;
    @FXML private TableColumn<Request, String> colType;
    @FXML private TableColumn<Request, String> colStatus;
    @FXML private TableColumn<Request, String> colDate;
    @FXML private Label                        resultsCountLabel;
    @FXML private Label                        statusMessageLabel;

    private final RequestService   requestService = new RequestService();
    private final DateTimeFormatter dateFormatter  = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Initialise les filtres et charge tous les résultats par défaut.
     */
    @FXML
    public void initialize() {
        setupTableColumns();
        setupFilterCombos();
        handleSearch(); // Afficher tout par défaut
        hideStatusMessage();
    }

    /**
     * Configure les colonnes du tableau de résultats.
     */
    private void setupTableColumns() {
        colId.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                String.valueOf(data.getValue().getRequestId())));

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

        colDate.setCellValueFactory(data -> {
            String date = data.getValue().getCreatedDate() != null
                ? data.getValue().getCreatedDate().format(dateFormatter) : "-";
            return new javafx.beans.property.SimpleStringProperty(date);
        });
    }

    /**
     * Remplit les ComboBox de filtres avec les options disponibles.
     */
    private void setupFilterCombos() {
        statusFilterCombo.setItems(FXCollections.observableArrayList(
            "", "PENDING", "UNDER_REVIEW", "APPROVED", "REJECTED"
        ));
        statusFilterCombo.setValue("");

        typeFilterCombo.setItems(FXCollections.observableArrayList(
            "", "EXAM_ACCOMMODATION", "DEVICE_SUPPORT", "TUTORING", "OTHER"
        ));
        typeFilterCombo.setValue("");
    }

    /**
     * Lance la recherche avec les filtres actuellement sélectionnés.
     * Appelé par le bouton "Rechercher" et à l'initialisation.
     */
    @FXML
    public void handleSearch() {
        String    studentName = studentNameField.getText().trim();
        String    status      = statusFilterCombo.getValue();
        String    type        = typeFilterCombo.getValue();
        LocalDate dateFrom    = dateFromPicker.getValue();
        LocalDate dateTo      = dateToPicker.getValue();

        List<Request> results = requestService.searchRequests(
            studentName, status, type, dateFrom, dateTo
        );

        resultsTable.setItems(FXCollections.observableArrayList(results));
        resultsCountLabel.setText(results.size() + " résultat(s) trouvé(s)");
    }

    /**
     * Réinitialise tous les filtres et recharge tous les résultats.
     */
    @FXML
    public void handleResetFilters() {
        studentNameField.clear();
        statusFilterCombo.setValue("");
        typeFilterCombo.setValue("");
        dateFromPicker.setValue(null);
        dateToPicker.setValue(null);
        handleSearch();
    }

    /**
     * Exporte les résultats actuellement affichés dans un fichier CSV.
     * Ouvre un sélecteur de fichier pour choisir l'emplacement de sauvegarde.
     */
    @FXML
    public void handleExportCsv() {
        List<Request> currentResults = resultsTable.getItems();

        if (currentResults.isEmpty()) {
            showError("Aucun résultat à exporter.");
            return;
        }

        // Ouvrir un sélecteur de fichier
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter en CSV");
        fileChooser.setInitialFileName("demandes_export.csv");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv")
        );

        Stage currentStage = (Stage) resultsTable.getScene().getWindow();
        java.io.File selectedFile = fileChooser.showSaveDialog(currentStage);

        if (selectedFile != null) {
            exportToCsvFile(currentResults, selectedFile);
        }
    }

    /**
     * Écrit les données des demandes dans un fichier CSV.
     *
     * @param requests    La liste des demandes à exporter
     * @param destination Le fichier de destination
     */
    private void exportToCsvFile(List<Request> requests, java.io.File destination) {
        try (FileWriter writer = new FileWriter(destination)) {
            // Écrire l'en-tête CSV
            writer.write("ID,Étudiant,Type,Statut,Date de création,Commentaire admin\n");

            // Écrire chaque demande
            for (Request request : requests) {
                String line = String.join(",",
                    String.valueOf(request.getRequestId()),
                    escapeForCsv(request.getStudentName()),
                    escapeForCsv(request.getRequestTypeLabel()),
                    escapeForCsv(request.getStatusLabel()),
                    request.getCreatedDate() != null
                        ? request.getCreatedDate().format(dateFormatter) : "",
                    escapeForCsv(request.getAdminComment())
                );
                writer.write(line + "\n");
            }

            showSuccess("Export réussi : " + destination.getName());
        } catch (IOException e) {
            showError("Erreur lors de l'export : " + e.getMessage());
        }
    }

    /**
     * Échappe les valeurs contenant des virgules ou guillemets pour le format CSV.
     */
    private String escapeForCsv(String value) {
        if (value == null) return "";
        // Si la valeur contient une virgule ou un guillemet, l'entourer de guillemets
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // ─── Navigation ──────────────────────────────────────────────────

    @FXML public void navigateToDashboard()  { loadView("dashboard.fxml"); }
    @FXML public void navigateToRequests()   { loadView("requests.fxml"); }
    @FXML public void navigateToComplaints() { loadView("complaints.fxml"); }

    @FXML
    public void handleLogout() {
        new UserService().logout();
        loadView("login.fxml");
    }

    // ─── Utilitaires ─────────────────────────────────────────────────

    private void showSuccess(String message) {
        statusMessageLabel.setText(message);
        statusMessageLabel.getStyleClass().removeAll("error-label");
        statusMessageLabel.getStyleClass().add("success-label");
        statusMessageLabel.setVisible(true);
    }

    private void showError(String message) {
        statusMessageLabel.setText(message);
        statusMessageLabel.getStyleClass().removeAll("success-label");
        statusMessageLabel.getStyleClass().add("error-label");
        statusMessageLabel.setVisible(true);
    }

    private void hideStatusMessage() {
        statusMessageLabel.setVisible(false);
    }

    private void loadView(String fxmlFileName) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/university/accessibility/" + fxmlFileName)
            );
            Parent view = loader.load();
            Stage stage = (Stage) resultsTable.getScene().getWindow();
            Scene scene = new Scene(view);
            scene.getStylesheets().add(
                getClass().getResource("/com/university/accessibility/styles.css").toExternalForm()
            );
            stage.setScene(scene);
        } catch (Exception e) {
            System.err.println("Erreur de navigation : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
