package com.university.accessibility.controllers;

import com.university.accessibility.models.Request;
import com.university.accessibility.models.User;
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
 * Contrôleur de l'écran de gestion des demandes.
 * Affiche les formulaires et tableaux adaptés au rôle (admin ou étudiant).
 */
public class RequestController {

    // ─── Éléments communs ───────────────────────────────────────────
    @FXML private TableView<Request>          requestsTable;
    @FXML private TableColumn<Request, String> colId;
    @FXML private TableColumn<Request, String> colType;
    @FXML private TableColumn<Request, String> colStatus;
    @FXML private TableColumn<Request, String> colDate;
    @FXML private TableColumn<Request, String> colStudent;   // Visible admin seulement
    @FXML private Label                        statusMessageLabel;

    // ─── Formulaire étudiant (soumission) ───────────────────────────
    @FXML private VBox         studentFormBox;
    @FXML private ComboBox<String> requestTypeCombo;
    @FXML private TextArea     descriptionArea;

    // ─── Panneau de détails ─────────────────────────────────────────
    @FXML private VBox         detailsBox;
    @FXML private Label        detailIdLabel;
    @FXML private Label        detailTypeLabel;
    @FXML private Label        detailStatusLabel;
    @FXML private Label        detailDateLabel;
    @FXML private Label        detailStudentLabel;
    @FXML private TextArea     detailDescriptionArea;
    @FXML private TextArea     detailAdminCommentArea;

    // ─── Actions admin ──────────────────────────────────────────────
    @FXML private HBox         adminActionsBox;
    @FXML private TextArea     adminCommentField;

    // ─── Actions étudiant ───────────────────────────────────────────
    @FXML private HBox         studentActionsBox;

    private final RequestService requestService = new RequestService();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Request selectedRequest = null;

    /**
     * Initialise la vue selon le rôle de l'utilisateur connecté.
     */
    @FXML
    public void initialize() {
        User currentUser = UserService.getCurrentUser();
        if (currentUser == null) return;

        setupTableColumns();
        configureComboBox();

        if (currentUser.isAdmin()) {
            configureForAdmin();
        } else {
            configureForStudent();
        }

        loadRequests();
        setupTableSelectionListener();
        hideStatusMessage();
    }

    /**
     * Configure les colonnes du tableau avec les données des demandes.
     */
    private void setupTableColumns() {
        colId.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                String.valueOf(data.getValue().getRequestId())));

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

        // Colonne étudiant (seulement visible pour admin)
        if (colStudent != null) {
            colStudent.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getStudentName() != null
                        ? data.getValue().getStudentName() : "-"));
        }
    }

    /**
     * Remplit le ComboBox avec les types de demandes disponibles.
     */
    private void configureComboBox() {
        if (requestTypeCombo != null) {
            requestTypeCombo.setItems(FXCollections.observableArrayList(
                "Aménagement d'examen",
                "Support appareil",
                "Tutorat",
                "Autre"
            ));
        }
    }

    /**
     * Adapte l'interface pour un administrateur.
     */
    private void configureForAdmin() {
        if (studentFormBox != null) {
            studentFormBox.setVisible(false);
            studentFormBox.setManaged(false);
        }
        if (adminActionsBox != null) {
            adminActionsBox.setVisible(true);
        }
        if (studentActionsBox != null) {
            studentActionsBox.setVisible(false);
            studentActionsBox.setManaged(false);
        }
        if (colStudent != null) {
            colStudent.setVisible(true);
        }
    }

    /**
     * Adapte l'interface pour un étudiant.
     */
    private void configureForStudent() {
        if (studentFormBox != null) {
            studentFormBox.setVisible(true);
        }
        if (adminActionsBox != null) {
            adminActionsBox.setVisible(false);
            adminActionsBox.setManaged(false);
        }
        if (studentActionsBox != null) {
            studentActionsBox.setVisible(true);
        }
        if (colStudent != null) {
            colStudent.setVisible(false);
        }
    }

    /**
     * Charge les demandes depuis la base de données selon le rôle.
     */
    private void loadRequests() {
        User currentUser = UserService.getCurrentUser();
        List<Request> requests;

        if (currentUser.isAdmin()) {
            requests = requestService.getAllRequests(currentUser);
        } else {
            requests = requestService.getRequestsForStudent(currentUser.getUserId());
        }

        if (requests != null) {
            requestsTable.setItems(FXCollections.observableArrayList(requests));
        }
    }

    /**
     * Met à jour le panneau de détails quand l'utilisateur sélectionne une demande.
     */
    private void setupTableSelectionListener() {
        requestsTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue != null) {
                    selectedRequest = newValue;
                    displayRequestDetails(newValue);
                }
            }
        );
    }

    /**
     * Affiche les détails d'une demande dans le panneau latéral.
     */
    private void displayRequestDetails(Request request) {
        detailsBox.setVisible(true);
        detailIdLabel.setText("Demande #" + request.getRequestId());
        detailTypeLabel.setText(request.getRequestTypeLabel());
        detailStatusLabel.setText(request.getStatusLabel());
        detailDateLabel.setText(request.getCreatedDate() != null
            ? request.getCreatedDate().format(dateFormatter) : "-");

        if (detailStudentLabel != null && request.getStudentName() != null) {
            detailStudentLabel.setText(request.getStudentName());
        }

        detailDescriptionArea.setText(request.getDescription());
        detailAdminCommentArea.setText(
            request.getAdminComment() != null ? request.getAdminComment() : "Aucun commentaire.");
    }

    // ─── Actions étudiant ────────────────────────────────────────────

    /**
     * Soumet une nouvelle demande d'accessibilité.
     */
    @FXML
    public void handleSubmitRequest() {
        User currentUser = UserService.getCurrentUser();

        String selectedType = requestTypeCombo.getValue();
        String description  = descriptionArea.getText();

        // Convertir le libellé français en valeur de base de données
        String requestTypeCode = convertLabelToCode(selectedType);

        String errorMessage = requestService.submitRequest(
            currentUser.getUserId(), requestTypeCode, description
        );

        if (errorMessage == null) {
            showSuccess("Demande soumise avec succès !");
            descriptionArea.clear();
            requestTypeCombo.setValue(null);
            loadRequests(); // Rafraîchir le tableau
        } else {
            showError(errorMessage);
        }
    }

    /**
     * Annule la demande sélectionnée (si elle est en attente).
     */
    @FXML
    public void handleCancelRequest() {
        if (selectedRequest == null) {
            showError("Veuillez sélectionner une demande à annuler.");
            return;
        }

        User currentUser = UserService.getCurrentUser();
        String errorMessage = requestService.cancelRequest(currentUser, selectedRequest);

        if (errorMessage == null) {
            showSuccess("Demande annulée avec succès.");
            selectedRequest = null;
            detailsBox.setVisible(false);
            loadRequests();
        } else {
            showError(errorMessage);
        }
    }

    // ─── Actions admin ───────────────────────────────────────────────

    /**
     * Approuve la demande sélectionnée.
     */
    @FXML
    public void handleApproveRequest() {
        if (selectedRequest == null) {
            showError("Veuillez sélectionner une demande.");
            return;
        }

        User currentUser = UserService.getCurrentUser();
        String comment = adminCommentField != null ? adminCommentField.getText() : "";

        String errorMessage = requestService.approveRequest(
            currentUser, selectedRequest.getRequestId(), comment
        );

        if (errorMessage == null) {
            showSuccess("Demande approuvée avec succès !");
            loadRequests();
        } else {
            showError(errorMessage);
        }
    }

    /**
     * Rejette la demande sélectionnée (commentaire obligatoire).
     */
    @FXML
    public void handleRejectRequest() {
        if (selectedRequest == null) {
            showError("Veuillez sélectionner une demande.");
            return;
        }

        User currentUser = UserService.getCurrentUser();
        String comment = adminCommentField != null ? adminCommentField.getText() : "";

        String errorMessage = requestService.rejectRequest(
            currentUser, selectedRequest.getRequestId(), comment
        );

        if (errorMessage == null) {
            showSuccess("Demande rejetée.");
            loadRequests();
        } else {
            showError(errorMessage);
        }
    }

    // ─── Navigation ──────────────────────────────────────────────────

    @FXML
    public void navigateToDashboard() {
        loadView("dashboard.fxml");
    }

    @FXML
    public void navigateToComplaints() {
        loadView("complaints.fxml");
    }

    @FXML
    public void navigateToSearch() {
        loadView("search.fxml");
    }

    @FXML
    public void handleLogout() {
        new com.university.accessibility.services.UserService().logout();
        loadView("login.fxml");
    }

    // ─── Méthodes utilitaires ────────────────────────────────────────

    /**
     * Convertit le libellé français en code base de données.
     */
    private String convertLabelToCode(String label) {
        if (label == null) return "OTHER";
        switch (label) {
            case "Aménagement d'examen": return "EXAM_ACCOMMODATION";
            case "Support appareil":     return "DEVICE_SUPPORT";
            case "Tutorat":              return "TUTORING";
            default:                     return "OTHER";
        }
    }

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
            Stage stage = (Stage) requestsTable.getScene().getWindow();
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
