package com.application.gtahandlingeditor.model;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
 
public class VehicleData {
    private final SimpleIntegerProperty modelId;
    private final SimpleStringProperty handlingId;
    private final SimpleStringProperty vehicle;
    private final SimpleStringProperty category;
    private final SimpleDoubleProperty mass;
    private final SimpleDoubleProperty turnMass;
    private final SimpleDoubleProperty dragMult;
    private final SimpleDoubleProperty tractionMult;
    private final SimpleDoubleProperty maxVelocity;

    public VehicleData(
            int modelId,
            String handlingId,
            String vehicle,
            String category,
            double mass,
            double turnMass,
            double dragMult,
            double tractionMult,
            double maxVelocity
    ) {
        this.modelId = new SimpleIntegerProperty(modelId);
        this.handlingId = new SimpleStringProperty(handlingId);
        this.vehicle = new SimpleStringProperty(vehicle);
        this.category = new SimpleStringProperty(category);
        this.mass = new SimpleDoubleProperty(mass);
        this.turnMass = new SimpleDoubleProperty(turnMass);
        this.dragMult = new SimpleDoubleProperty(dragMult);
        this.tractionMult = new SimpleDoubleProperty(tractionMult);
        this.maxVelocity = new SimpleDoubleProperty(maxVelocity);
    }

    public SimpleIntegerProperty modelIdProperty() { return modelId; }
    public SimpleStringProperty handlingIdProperty() { return handlingId; }
    public SimpleStringProperty vehicleProperty() { return vehicle; }
    public SimpleStringProperty categoryProperty() { return category; }
    public SimpleDoubleProperty massProperty() { return mass; }
    public SimpleDoubleProperty turnMassProperty() { return turnMass; }
    public SimpleDoubleProperty dragMultProperty() { return dragMult; }
    public SimpleDoubleProperty tractionMultProperty() { return tractionMult; }
    public SimpleDoubleProperty maxVelocityProperty() { return maxVelocity; }
}