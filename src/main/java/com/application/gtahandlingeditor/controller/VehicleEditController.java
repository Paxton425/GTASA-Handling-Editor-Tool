package com.application.gtahandlingeditor.controller;

import com.application.gtahandlingeditor.model.HandlingData;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class VehicleEditController {

    // Header
    @FXML private Label  titleLabel;
    @FXML private Label  modelIdLabel;
    @FXML private Label  statusLabel;

    // Identity
    @FXML private TextField handlingIdField;
    @FXML private TextField vehicleField;
    @FXML private TextField categoryField;
    @FXML private TextField modelIdField;

    // Performance
    @FXML private TextField massField;
    @FXML private TextField turnMassField;
    @FXML private TextField dragMultField;
    @FXML private TextField tractionMultField;
    @FXML private TextField maxVelocityField;
    @FXML private TextField tractionLossField;
    @FXML private TextField tractionBiasField;
    @FXML private TextField percentSubmergedField;

    // Centre of mass
    @FXML private TextField comXField;
    @FXML private TextField comYField;
    @FXML private TextField comZField;

    // Transmission
    @FXML private TextField numberOfGearsField;
    @FXML private TextField engineAccelerationField;
    @FXML private TextField engineInertiaField;
    @FXML private ComboBox<String> driveTypeCombo;
    @FXML private ComboBox<String> engineTypeCombo;

    // Brakes & steering
    @FXML private TextField brakeDecelerationField;
    @FXML private TextField brakeBiasField;
    @FXML private CheckBox  absCheck;
    @FXML private TextField steeringLockField;

    // Suspension
    @FXML private TextField suspForceField;
    @FXML private TextField suspDampField;
    @FXML private TextField suspHighSpdField;
    @FXML private TextField suspUpperField;
    @FXML private TextField suspLowerField;
    @FXML private TextField suspBiasField;
    @FXML private TextField suspAntiDiveField;

    // Misc
    @FXML private TextField seatOffsetField;
    @FXML private TextField collisionDmgField;
    @FXML private TextField monetaryValueField;

    // Flags & lights
    @FXML private TextField modelFlagsField;
    @FXML private TextField handlingFlagsField;
    @FXML private TextField frontLightsField;
    @FXML private TextField rearLightsField;
    @FXML private TextField animGroupField;

    private HandlingData current;

    @FXML
    private void initialize() {
        driveTypeCombo.getItems().addAll("F", "R", "4");
        engineTypeCombo.getItems().addAll("P", "D", "E");
    }

    /** Call this from MainController before showing the dialog. */
    public void setData(HandlingData data) {
        this.current = data;
        if (data == null) return;

        titleLabel.setText(data.vehicleProperty().get());
        modelIdLabel.setText("Model ID " + data.modelIdProperty().get());
        statusLabel.setText("");

        // Identity
        handlingIdField.setText(data.handlingIdProperty().get());
        vehicleField.setText(data.vehicleProperty().get());
        categoryField.setText(data.categoryProperty().get());
        modelIdField.setText(String.valueOf(data.modelIdProperty().get()));
        // make identity fields read-only — they come from metadata, not editing
        handlingIdField.setEditable(false);
        vehicleField.setEditable(false);
        categoryField.setEditable(false);
        modelIdField.setEditable(false);

        // Performance
        massField.setText(fmt(data.massProperty().get()));
        turnMassField.setText(fmt(data.turnMassProperty().get()));
        dragMultField.setText(fmt(data.dragMultProperty().get()));
        tractionMultField.setText(fmt(data.tractionMultProperty().get()));
        maxVelocityField.setText(fmt(data.maxVelocityProperty().get()));
        tractionLossField.setText(fmt(data.tractionLossProperty().get()));
        tractionBiasField.setText(fmt(data.tractionBiasProperty().get()));
        percentSubmergedField.setText(String.valueOf(data.percentSubmergedProperty().get()));

        // Centre of mass
        comXField.setText(fmt(data.centreOfMassXProperty().get()));
        comYField.setText(fmt(data.centreOfMassYProperty().get()));
        comZField.setText(fmt(data.centreOfMassZProperty().get()));

        // Transmission
        numberOfGearsField.setText(String.valueOf(data.numberOfGearsProperty().get()));
        engineAccelerationField.setText(fmt(data.engineAccelerationProperty().get()));
        engineInertiaField.setText(fmt(data.engineInertiaProperty().get()));
        driveTypeCombo.setValue(data.driveTypeProperty().get());
        engineTypeCombo.setValue(data.engineTypeProperty().get());

        // Brakes & steering
        brakeDecelerationField.setText(fmt(data.brakeDecelerationProperty().get()));
        brakeBiasField.setText(fmt(data.brakeBiasProperty().get()));
        absCheck.setSelected(data.absProperty().get());
        steeringLockField.setText(fmt(data.steeringLockProperty().get()));

        // Suspension
        suspForceField.setText(fmt(data.suspensionForceLevelProperty().get()));
        suspDampField.setText(fmt(data.suspensionDampingLevelProperty().get()));
        suspHighSpdField.setText(fmt(data.suspensionHighSpdComDampProperty().get()));
        suspUpperField.setText(fmt(data.suspensionUpperLimitProperty().get()));
        suspLowerField.setText(fmt(data.suspensionLowerLimitProperty().get()));
        suspBiasField.setText(fmt(data.suspensionBiasProperty().get()));
        suspAntiDiveField.setText(fmt(data.suspensionAntiDiveProperty().get()));

        // Misc
        seatOffsetField.setText(fmt(data.seatOffsetDistanceProperty().get()));
        collisionDmgField.setText(fmt(data.collisionDamageMultiplierProperty().get()));
        monetaryValueField.setText(String.valueOf(data.monetaryValueProperty().get()));

        // Flags & lights
        modelFlagsField.setText(data.modelFlagsProperty().get());
        handlingFlagsField.setText(data.handlingFlagsProperty().get());
        frontLightsField.setText(String.valueOf(data.frontLightsProperty().get()));
        rearLightsField.setText(String.valueOf(data.rearLightsProperty().get()));
        animGroupField.setText(String.valueOf(data.animGroupProperty().get()));
    }

    @FXML
    private void handleApply() {
        if (current == null) return;
        try {
            current.massProperty().set(parseD(massField));
            current.turnMassProperty().set(parseD(turnMassField));
            current.dragMultProperty().set(parseD(dragMultField));
            current.tractionMultProperty().set(parseD(tractionMultField));
            current.maxVelocityProperty().set(parseD(maxVelocityField));
            current.tractionLossProperty().set(parseD(tractionLossField));
            current.tractionBiasProperty().set(parseD(tractionBiasField));
            current.percentSubmergedProperty().set(parseI(percentSubmergedField));

            current.centreOfMassXProperty().set(parseD(comXField));
            current.centreOfMassYProperty().set(parseD(comYField));
            current.centreOfMassZProperty().set(parseD(comZField));

            current.numberOfGearsProperty().set(parseI(numberOfGearsField));
            current.engineAccelerationProperty().set(parseD(engineAccelerationField));
            current.engineInertiaProperty().set(parseD(engineInertiaField));
            current.driveTypeProperty().set(driveTypeCombo.getValue());
            current.engineTypeProperty().set(engineTypeCombo.getValue());

            current.brakeDecelerationProperty().set(parseD(brakeDecelerationField));
            current.brakeBiasProperty().set(parseD(brakeBiasField));
            current.absProperty().set(absCheck.isSelected());
            current.steeringLockProperty().set(parseD(steeringLockField));

            current.suspensionForceLevelProperty().set(parseD(suspForceField));
            current.suspensionDampingLevelProperty().set(parseD(suspDampField));
            current.suspensionHighSpdComDampProperty().set(parseD(suspHighSpdField));
            current.suspensionUpperLimitProperty().set(parseD(suspUpperField));
            current.suspensionLowerLimitProperty().set(parseD(suspLowerField));
            current.suspensionBiasProperty().set(parseD(suspBiasField));
            current.suspensionAntiDiveProperty().set(parseD(suspAntiDiveField));

            current.seatOffsetDistanceProperty().set(parseD(seatOffsetField));
            current.collisionDamageMultiplierProperty().set(parseD(collisionDmgField));
            current.monetaryValueProperty().set(parseI(monetaryValueField));

            current.modelFlagsProperty().set(modelFlagsField.getText());
            current.handlingFlagsProperty().set(handlingFlagsField.getText());
            current.frontLightsProperty().set(parseI(frontLightsField));
            current.rearLightsProperty().set(parseI(rearLightsField));
            current.animGroupProperty().set(parseI(animGroupField));

            statusLabel.setText("Applied ✓");
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid number: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #c33;");
        }
    }

    @FXML
    private void handleRevert() {
        setData(current);
        statusLabel.setText("Reverted");
        statusLabel.setStyle("-fx-text-fill: #666;");
    }

    @FXML
    private void handleClose() {
        ((Stage) titleLabel.getScene().getWindow()).close();
    }

    private static String fmt(double d) { return String.valueOf(d); }

    private static double parseD(TextField tf) {
        return Double.parseDouble(tf.getText().trim());
    }

    private static int parseI(TextField tf) {
        return Integer.parseInt(tf.getText().trim());
    }
}
