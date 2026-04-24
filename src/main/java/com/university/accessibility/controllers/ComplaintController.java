package com.university.accessibility.controllers;

import com.university.accessibility.models.Complaint;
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
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Contrôleur de l'écran de gestion des plaintes.
 */
public class ComplaintController {

    // ─── Tableau des plaintes ────────────────────────────────────────
    @FXML private TableView<Complaint>          complaintsTable;
    @FXML private TableColumn<Complaint, String> colId;
    @FXML private TableColumn<Complaint, String> colRequestId;
    @FXML private TableColumn<Complaint, String> colStatus;
    @FXML private TableColumn<Complaint, String> colDate;
    @FXML private TableColumn<Complaint, String> colStudent;
    @FXML private Label                          statusMessageLabel;

    // ─── Formulaire de soumission (étudiant) ────────────────────────
    @FXML private VBox             studentFormBox;
    @FXML private ComboBox<String> requestCombo;   // Sélectionner la demande concernée
    @FXML private TextArea         complaintDescriptionArea;

    // ─── Panneau de détails ─────────────────────────────────────────
    @FXML private VBox    detailsBox;
    @FXML private Label   detailIdLabel;
    @FXML private Label   detailRequestIdLabel;
    @FXML private Label   detailStatusLabel;
    @FXML private Label   detailStudentLabel;
    @FXML private TextArea detailDescriptionArea;
    @FXML private TextArea detailAdminResponseArea;

    // ─── Actions admin ──────────────────────────────────────────────
    @FXML private VBox             adminActionsBox;
    @FXML private ComboBox<String> statusCombo;
    @FXML private TextArea         adminResponseField;

    private final ComplaintService complaintService = new ComplaintService();
    private final RequestService   requestService   = new RequestService();
    private final DateTimeFormatter dateFormatter   = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Complaint selectedComplaint = null;
    private List<Request> studentRequests = null; // Pour remplir le combo

    /**
     * Initialise la vue selon le rôle de l'utilisateur connecté.
     */
    @FXML
    public void initialize() {
        User currentUser = UserService.getCurrentUser();
        if (currentUser == null) return;

        setupTableColumns();

        if (currentUser.isAdmin()) {
            configureForAdmin();
        } else {
            configureForStudent(currentUser);
        }

        loadComplaints();
        setupTableSelectionListener();
        hideStatusMessage();
    }

    /**
     * Configure les colonnes du tableau.
     */
    private void setupTableColumns() {
        colId.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                String.valueOf(data.getValue().getComplaintId())));

        colRequestId.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                "Demande #" + data.getValue().getRequestId()));

        colStatus.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getStatusLabel()));

        colDate.setCellValueFactory(data -> {
            String date = data.getValue().getCreatedDate() != null
                ? data.getValue().getCreatedDate().format(dateFormatter) : "-";
            return new javafx.beans.property.SimpleStringProperty(date);
        });

        if (colStudent != null) {
            colStudent.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getStudentName() != null
                        ? data.getValue().getStudentName() : "-"));
        }
    }

    /**
     * Prépare la vue pour un administrateur.
     */
    private void configureForAdmin() {
        if (studentFormBox != null) {
            studentFormBox.setVisible(false);
            studentFormBox.setManaged(false);
        }
        if (adminActionsBox != null) {
            adminActionsBox.setVisible(true);
        }
        if (colStudent != null) {
            colStudent.setVisible(true);
        }

        // Remplir le combo de statuts pour l'admin
        if (statusCombo != null) {
            statusCombo.setItems(FXCollections.observableArrayList(
                "SUBMITTED", "IN_INVESTIGATION", "RESOLVED"
            ));
        }
    }

    /**
     * Prépare la vue pour un étudiant et charge ses demandes pour le combo.
     */
    private void configureForStudent(User currentUser) {
        if (studentFormBox != null) {
            studentFormBox.setVisible(true);
        }
        if (adminActionsBox != null) {
            adminActionsBox.setVisible(false);
            adminActionsBox.setManaged(false);
        }
        if (colStudent != null) {
            colStudent.setVisible(false);
        }

        // Charger les demandes de l'étudiant pour le ComboBox
        studentRequests = requestService.getRequestsForStudent(currentUser.getUserId());
        if (requestCombo != null && studentRequests != null) {
            javafx.collections.ObservableList<String> requestLabels =
                FXCollections.observableArrayList();
            for (Request request : studentRequests) {
                requestLabels.add("Demande #" + request.getRequestId()
                    + " - " + request.getRequestTypeLabel());
            }
            requestCombo.setItems(requestLabels);
        }
    }

    /**
     * Charge les plaintes depuis la base de données.
     */
    private void loadComplaints() {
        User currentUser = UserService.getCurrentUser();
        List<Complaint> complaints;

        if (currentUser.isAdmin()) {
            complaints = complaintService.getAllComplaints(currentUser);
        } else {
            complaints = complaintService.getComplaintsForStudent(currentUser.getUserId());
        }

        if (complaints != null) {
            complaintsTable.setItems(FXCollections.observableArrayList(complaints));
        }
    }

    /**
     * Met à jour les détails affichés quand l'utilisateur sélectionne une plainte.
     */
    private void setupTableSelectionListener() {
        complaintsTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    selectedComplaint = newVal;
                    displayComplaintDetails(newVal);
                }
            }
        );
    }

    /**
     * Affiche les détails d'une plainte dans le panneau latéral.
     */
    private void displayComplaintDetails(Complaint complaint) {
        detailsBox.setVisible(true);
        detailIdLabel.setText("Plainte #" + complaint.getComplaintId());
        detailRequestIdLabel.setText("Demande #" + complaint.getRequestId());
        detailStatusLabel.setText(complaint.getStatusLabel());

        if (detailStudentLabel != null && complaint.getStudentName() != null) {
            detailStudentLabel.setText(complaint.getStudentName());
        }

        detailDescriptionArea.setText(complaint.getDescription());
        detailAdminResponseArea.setText(
            complaint.getAdminResponse() != null ? complaint.getAdminResponse() : "Aucune réponse.");
    }

    // ─── Actions étudiant ────────────────────────────────────────────

    /**
     * Soumet une nouvelle plainte sur une demande sélectionnée.
     */
    @FXML
    public void handleSubmitComplaint() {
        User currentUser = UserService.getCurrentUser();
        int selectedIndex = requestCombo.getSelectionModel().getSelectedIndex();

        if (selectedIndex < 0 || studentRequests == null) {
            showError("Veuillez sélectionner la demande concernée.");
            return;
        }

        Request concernedRequest = studentRequests.get(selectedIndex);
        String description = complaintDescriptionArea.getText();

        String errorMessage = complaintService.submitComplaint(
            currentUser.getUserId(), concernedRequest.getRequestId(), description
        );

        if (errorMessage == null) {
            showSuccess("Plainte soumise avec succès !");
            complaintDescriptionArea.clear();
            requestCombo.setValue(null);
            loadComplaints();
        } else {
            showError(errorMessage);
        }
    }

    // ─── Actions admin ───────────────────────────────────────────────

    /**
     * Met à jour le statut d'une plainte sélectionnée avec une réponse.
     */
    @FXML
    public void handleUpdateComplaintStatus() {
        if (selectedComplaint == null) {
            showError("Veuillez sélectionner une plainte.");
            return;
        }

        String newStatus     = statusCombo.getValue();
        String adminResponse = adminResponseField.getText();

        if (newStatus == null) {
            showError("Veuillez sélectionner un statut.");
            return;
        }

        User currentUser = UserService.getCurrentUser();
        String errorMessage = complaintService.updateComplaintStatus(
            currentUser, selectedComplaint.getComplaintId(), newStatus, adminResponse
        );

        if (errorMessage == null) {
            showSuccess("Statut de la plainte mis à jour !");
            loadComplaints();
        } else {
            showError(errorMessage);
        }
    }

    // ─── Navigation ──────────────────────────────────────────────────

    @FXML public void navigateToDashboard()  { loadView("dashboard.fxml"); }
    @FXML public void navigateToRequests()   { loadView("requests.fxml"); }
    @FXML public void navigateToSearch()     { loadView("search.fxml"); }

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
            Stage stage = (Stage) complaintsTable.getScene().getWindow();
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
