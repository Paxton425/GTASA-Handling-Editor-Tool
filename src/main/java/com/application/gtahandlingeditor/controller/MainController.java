package com.application.gtahandlingeditor.controller;

import com.application.gtahandlingeditor.data.VehicleDatabaseLoader;
import com.application.gtahandlingeditor.model.HandlingData;
import com.application.gtahandlingeditor.model.VehicleData;
import com.application.gtahandlingeditor.model.VehicleDatabase;
import com.application.gtahandlingeditor.model.VehicleDefinition;
import com.application.gtahandlingeditor.service.FileService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    private static final Logger logger = LogManager.getLogger(MainController.class);
    private VehicleDatabaseLoader databaseLoader = new VehicleDatabaseLoader();
    private VehicleDatabase vehicleMetadata;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilterBox;
    @FXML private TableView<VehicleData> handlingTableView;
    @FXML private Label fileStatusLabel;
    @FXML private Label vehicleCountLabel;
    @FXML private Label modifiedCountLabel;
    @FXML private Label validationStatusLabel;

    // --- Table columns ---
    @FXML private TableColumn<HandlingData, Number>  colModelId;
    @FXML private TableColumn<HandlingData, String>  colHandlingId;
    @FXML private TableColumn<HandlingData, String>  colVehicle;
    @FXML private TableColumn<HandlingData, String>  colCategory;
    @FXML private TableColumn<HandlingData, Number>  colMass;
    @FXML private TableColumn<HandlingData, Number>  colTurnMass;
    @FXML private TableColumn<HandlingData, Number>  colDragMult;
    @FXML private TableColumn<HandlingData, Number>  colTractionMult;
    @FXML private TableColumn<HandlingData, Number>  colMaxVelocity;
    @FXML private TableColumn<HandlingData, Void> colAction;

    private ObservableList<HandlingData> fileHandlingDataEntries = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        loadMetadata();
        bindColumns();

        fileStatusLabel.setText("No file loaded");
        vehicleCountLabel.setText("0");
        modifiedCountLabel.setText("0");
        validationStatusLabel.setText("");

        if(vehicleMetadata != null) {
            List<String> categories = vehicleMetadata.categories().stream()
                            .map(c -> c.category()).collect(Collectors.toUnmodifiableList());
            categoryFilterBox.getItems().add("All Categories");
            categoryFilterBox.getItems().addAll(categories);
            categoryFilterBox.getSelectionModel().selectFirst();
        }

        categoryFilterBox.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, newValue) -> handleCategoryChanged(newValue)
        );
    }

    /**
     * Binds each TableColumn to the corresponding property of HandlingData.
     * Called once from initialize(); no need to rebind on every file load.
     */
    private void bindColumns() {
        colModelId.setCellValueFactory(c -> c.getValue().modelIdProperty());
        colHandlingId.setCellValueFactory(c -> c.getValue().handlingIdProperty());
        colVehicle.setCellValueFactory(c -> c.getValue().vehicleProperty());
        colCategory.setCellValueFactory(c -> c.getValue().categoryProperty());
        colMass.setCellValueFactory(c -> c.getValue().massProperty());
        colTurnMass.setCellValueFactory(c -> c.getValue().turnMassProperty());
        colDragMult.setCellValueFactory(c -> c.getValue().dragMultProperty());
        colTractionMult.setCellValueFactory(c -> c.getValue().tractionMultProperty());
        colMaxVelocity.setCellValueFactory(c -> c.getValue().maxVelocityProperty());

        colAction.setCellFactory(c -> new TableCell<HandlingData, Void>(){
            private final Button view = new Button("view");
            private final Button edit = new Button("Edit");
            private final HBox box = new HBox(5, view, edit);

            {
                view.setOnAction(e -> {
                    HandlingData row = getTableRow() == null ? null : getTableRow().getItem();
                    if (row != null) handleViewCarData(row.modelIdProperty().get());
                });
                edit.setOnAction(e -> {
                    HandlingData row = getTableRow() == null ? null : getTableRow().getItem();
                    if (row != null) handleEditCarData(row.modelIdProperty().get());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                HandlingData row = getTableRow().getItem();
                boolean valid = row.modelIdProperty().get() != 0;
                edit.setVisible(valid);
                edit.setManaged(valid);
                setGraphic(box);
            }
        });
    }

    private VehicleDatabase loadMetadata(){
        try {
            return vehicleMetadata = databaseLoader.loadFromDefault();
        } catch (IOException e) {
            logger.error("Error Getting Metadata", e);
        }
        return null;
    }

    @FXML
    private void handleExport(ActionEvent event) {
        if (fileHandlingDataEntries == null || fileHandlingDataEntries.isEmpty()) {
            validationStatusLabel.setText("Nothing to export — open a handling.cfg first.");
            return;
        }

        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Export handling.cfg");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Config Files (*.cfg)", "*.cfg"));
            fileChooser.setInitialFileName("handling.cfg");

            File startDir = FileService.getStartDirectory();
            if (startDir != null) {
                fileChooser.setInitialDirectory(startDir);
            }

            Window window = ((Node) event.getSource()).getScene().getWindow();
            File target = fileChooser.showSaveDialog(window);
            if (target == null) return;

            target = FileService.ensureCfgExtension(target);

            if (target.exists() && !confirmOverwrite(window, target)) {
                return;
            }

            FileService.export(target, fileHandlingDataEntries);

            logger.info("Exported {} entries to {}", fileHandlingDataEntries.size(), target.getAbsolutePath());
            fileStatusLabel.setText("Exported: " + target.getName());
            validationStatusLabel.setText("Status: Export successful");

        } catch (IOException e) {
            logger.error("Error exporting handling.cfg", e);
            validationStatusLabel.setText("Export failed: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error during export", e);
            validationStatusLabel.setText("Export failed: " + e.getMessage());
        }
    }

    /** Returns true if user confirmed overwrite, false otherwise. */
    private boolean confirmOverwrite(Window owner, File target) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.initOwner(owner);
        confirm.setTitle("Overwrite file?");
        confirm.setHeaderText(null);
        confirm.setContentText("\"" + target.getName() + "\" already exists. Overwrite?");
        return confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    @FXML
    private void handleOpenFile(ActionEvent event) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select handling.cfg");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Config Files (*.cfg)", "*.cfg"));

            File startDir = FileService.getLastHandlingFilePath().toFile();
            if(startDir.isDirectory()) fileChooser.setInitialDirectory(startDir);

            Window window = ((Node) event.getSource()).getScene().getWindow();
            File selectedFile = fileChooser.showOpenDialog(window);

            if (selectedFile == null) return;

            logger.info("File Name: {}", selectedFile.getName());

            fileHandlingDataEntries =
                    FileService.parseEntriesFromFile(selectedFile, vehicleMetadata);

            populateTable(fileHandlingDataEntries);

            logger.info("Parsed {} handling entries", fileHandlingDataEntries.size());
            fileStatusLabel.setText("File: "+selectedFile.getName());
        } catch (Exception e) {
            logger.error("Error Opening File", e);
            fileStatusLabel.setText("Error: " + e.getMessage());
        }
    }

    private void handleCategoryChanged(String category){
        if(fileHandlingDataEntries.size() == 0) return; //No file selected yet

        if (category == null || "All Categories".equals(category)) {
            populateTable(fileHandlingDataEntries);
            return;
        }
        populateTable(filterOnCategory(category, fileHandlingDataEntries));
    }

    private void handleEditCarData(int modelID) {
        // 1. Find the metadata definition for this model ID
        VehicleDefinition definition = vehicleMetadata.vehicles().stream()
                .filter(v -> v.modelId() == modelID)
                .findFirst()
                .orElse(null);

        if (definition == null) {
            logger.warn("No metadata found for modelId {}", modelID);
            return;
        }

        // 2. Find the parsed HandlingData entry that matches this definition's handlingId
        HandlingData data = fileHandlingDataEntries.stream()
                .filter(h -> h.handlingIdProperty().get().equalsIgnoreCase(definition.handlingId()))
                .findFirst()
                .orElse(null);

        if (data == null) {
            logger.warn("No handling entry loaded for handlingId '{}' (modelId {})",
                    definition.handlingId(), modelID);
            return;
        }

        // 3. Open the edit dialog
        openEditor(data);
    }

    private void handleViewCarData(int modelID){}

    /**
     * Replaces the table contents with the newly parsed data.
     * Columns are already bound in initialize(); we just swap the backing list.
     */
    private void populateTable(ObservableList<HandlingData> handlingData) {
        ObservableList<VehicleData> data = FXCollections.observableArrayList(
                handlingData.stream()
                .map(VehicleData.class::cast).toList()
        );

        handlingTableView.getItems().clear();
        handlingTableView.setItems(data);
        vehicleCountLabel.setText("Vehicles: "+handlingData.size());
        modifiedCountLabel.setText("Modified: 0");
        validationStatusLabel.setText("Status: Ready");
    }

    private void openEditor(HandlingData data) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/application/gtahandlingeditor/view-vehicle-details.fxml"));
            Parent root = loader.load();

            VehicleEditController controller = loader.getController();
            controller.setData(data);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(((Node) handlingTableView).getScene().getWindow());
            stage.setTitle("Vehicle Details — " + data.handlingIdProperty().get());
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            logger.error("Failed to open vehicle detail view", e);
        }
    }

    private ObservableList<HandlingData> filterOnCategory(String category, ObservableList<HandlingData> fullList){
        return FXCollections.observableArrayList(
                fullList.stream()
                        .filter(d -> category.equals(d.categoryProperty().get())).toList()
        );
    }
}