package com.application.gtahandlingeditor.model;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class HandlingData extends VehicleData {

    // Centre of Mass
    private final SimpleDoubleProperty centreOfMassX;
    private final SimpleDoubleProperty centreOfMassY;
    private final SimpleDoubleProperty centreOfMassZ;

    // Submersion
    private final SimpleIntegerProperty percentSubmerged;

    // Traction
    private final SimpleDoubleProperty tractionLoss;
    private final SimpleDoubleProperty tractionBias;

    // Transmission
    private final SimpleIntegerProperty numberOfGears;
    private final SimpleDoubleProperty engineAcceleration;
    private final SimpleDoubleProperty engineInertia;
    private final SimpleStringProperty driveType;     // "F", "R", "4"
    private final SimpleStringProperty engineType;   // "P", "D", "E"

    // Brakes
    private final SimpleDoubleProperty brakeDeceleration;
    private final SimpleDoubleProperty brakeBias;
    private final SimpleBooleanProperty abs;

    // Steering
    private final SimpleDoubleProperty steeringLock;

    // Suspension
    private final SimpleDoubleProperty suspensionForceLevel;
    private final SimpleDoubleProperty suspensionDampingLevel;
    private final SimpleDoubleProperty suspensionHighSpdComDamp;
    private final SimpleDoubleProperty suspensionUpperLimit;
    private final SimpleDoubleProperty suspensionLowerLimit;
    private final SimpleDoubleProperty suspensionBias;
    private final SimpleDoubleProperty suspensionAntiDive;

    // Miscellaneous
    private final SimpleDoubleProperty seatOffsetDistance;
    private final SimpleDoubleProperty collisionDamageMultiplier;
    private final SimpleIntegerProperty monetaryValue;

    // Flags (hex stored as string for fidelity)
    private final SimpleStringProperty modelFlags;
    private final SimpleStringProperty handlingFlags;

    // Lights
    private final SimpleIntegerProperty frontLights;
    private final SimpleIntegerProperty rearLights;

    // Animation (SA only)
    private final SimpleIntegerProperty animGroup;

    public HandlingData(
            int modelId, String handlingId, String vehicle, String category,
            double mass, double turnMass, double dragMult,
            double tractionMult, double maxVelocity,
            double centreOfMassX, double centreOfMassY, double centreOfMassZ,
            int percentSubmerged,
            double tractionLoss, double tractionBias,
            int numberOfGears, double engineAcceleration, double engineInertia,
            String driveType, String engineType,
            double brakeDeceleration, double brakeBias, boolean abs,
            double steeringLock,
            double suspensionForceLevel, double suspensionDampingLevel,
            double suspensionHighSpdComDamp,
            double suspensionUpperLimit, double suspensionLowerLimit,
            double suspensionBias, double suspensionAntiDive,
            double seatOffsetDistance, double collisionDamageMultiplier,
            int monetaryValue,
            String modelFlags, String handlingFlags,
            int frontLights, int rearLights, int animGroup
    ) {
        super(modelId, handlingId, vehicle, category, mass, turnMass, dragMult, tractionMult, maxVelocity);

        this.centreOfMassX = new SimpleDoubleProperty(centreOfMassX);
        this.centreOfMassY = new SimpleDoubleProperty(centreOfMassY);
        this.centreOfMassZ = new SimpleDoubleProperty(centreOfMassZ);
        this.percentSubmerged = new SimpleIntegerProperty(percentSubmerged);
        this.tractionLoss = new SimpleDoubleProperty(tractionLoss);
        this.tractionBias = new SimpleDoubleProperty(tractionBias);
        this.numberOfGears = new SimpleIntegerProperty(numberOfGears);
        this.engineAcceleration = new SimpleDoubleProperty(engineAcceleration);
        this.engineInertia = new SimpleDoubleProperty(engineInertia);
        this.driveType = new SimpleStringProperty(driveType);
        this.engineType = new SimpleStringProperty(engineType);
        this.brakeDeceleration = new SimpleDoubleProperty(brakeDeceleration);
        this.brakeBias = new SimpleDoubleProperty(brakeBias);
        this.abs = new SimpleBooleanProperty(abs);
        this.steeringLock = new SimpleDoubleProperty(steeringLock);
        this.suspensionForceLevel = new SimpleDoubleProperty(suspensionForceLevel);
        this.suspensionDampingLevel = new SimpleDoubleProperty(suspensionDampingLevel);
        this.suspensionHighSpdComDamp = new SimpleDoubleProperty(suspensionHighSpdComDamp);
        this.suspensionUpperLimit = new SimpleDoubleProperty(suspensionUpperLimit);
        this.suspensionLowerLimit = new SimpleDoubleProperty(suspensionLowerLimit);
        this.suspensionBias = new SimpleDoubleProperty(suspensionBias);
        this.suspensionAntiDive = new SimpleDoubleProperty(suspensionAntiDive);
        this.seatOffsetDistance = new SimpleDoubleProperty(seatOffsetDistance);
        this.collisionDamageMultiplier = new SimpleDoubleProperty(collisionDamageMultiplier);
        this.monetaryValue = new SimpleIntegerProperty(monetaryValue);
        this.modelFlags = new SimpleStringProperty(modelFlags);
        this.handlingFlags = new SimpleStringProperty(handlingFlags);
        this.frontLights = new SimpleIntegerProperty(frontLights);
        this.rearLights = new SimpleIntegerProperty(rearLights);
        this.animGroup = new SimpleIntegerProperty(animGroup);
    }

    // --- Property Accessors ---

    public SimpleDoubleProperty centreOfMassXProperty() { return centreOfMassX; }
    public SimpleDoubleProperty centreOfMassYProperty() { return centreOfMassY; }
    public SimpleDoubleProperty centreOfMassZProperty() { return centreOfMassZ; }
    public SimpleIntegerProperty percentSubmergedProperty() { return percentSubmerged; }
    public SimpleDoubleProperty tractionLossProperty() { return tractionLoss; }
    public SimpleDoubleProperty tractionBiasProperty() { return tractionBias; }
    public SimpleIntegerProperty numberOfGearsProperty() { return numberOfGears; }
    public SimpleDoubleProperty engineAccelerationProperty() { return engineAcceleration; }
    public SimpleDoubleProperty engineInertiaProperty() { return engineInertia; }
    public SimpleStringProperty driveTypeProperty() { return driveType; }
    public SimpleStringProperty engineTypeProperty() { return engineType; }
    public SimpleDoubleProperty brakeDecelerationProperty() { return brakeDeceleration; }
    public SimpleDoubleProperty brakeBiasProperty() { return brakeBias; }
    public SimpleBooleanProperty absProperty() { return abs; }
    public SimpleDoubleProperty steeringLockProperty() { return steeringLock; }
    public SimpleDoubleProperty suspensionForceLevelProperty() { return suspensionForceLevel; }
    public SimpleDoubleProperty suspensionDampingLevelProperty() { return suspensionDampingLevel; }
    public SimpleDoubleProperty suspensionHighSpdComDampProperty() { return suspensionHighSpdComDamp; }
    public SimpleDoubleProperty suspensionUpperLimitProperty() { return suspensionUpperLimit; }
    public SimpleDoubleProperty suspensionLowerLimitProperty() { return suspensionLowerLimit; }
    public SimpleDoubleProperty suspensionBiasProperty() { return suspensionBias; }
    public SimpleDoubleProperty suspensionAntiDiveProperty() { return suspensionAntiDive; }
    public SimpleDoubleProperty seatOffsetDistanceProperty() { return seatOffsetDistance; }
    public SimpleDoubleProperty collisionDamageMultiplierProperty() { return collisionDamageMultiplier; }
    public SimpleIntegerProperty monetaryValueProperty() { return monetaryValue; }
    public SimpleStringProperty modelFlagsProperty() { return modelFlags; }
    public SimpleStringProperty handlingFlagsProperty() { return handlingFlags; }
    public SimpleIntegerProperty frontLightsProperty() { return frontLights; }
    public SimpleIntegerProperty rearLightsProperty() { return rearLights; }
    public SimpleIntegerProperty animGroupProperty() { return animGroup; }
}
