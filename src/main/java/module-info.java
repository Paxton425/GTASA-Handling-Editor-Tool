module com.application.gtahandlingeditor {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.apache.logging.log4j;
    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.databind;
    requires java.prefs;

    // Key: open the model package to Jackson (for reflective deserialization)
    opens com.application.gtahandlingeditor.model to com.fasterxml.jackson.databind;

    opens com.application.gtahandlingeditor to javafx.fxml;
    exports com.application.gtahandlingeditor;
    exports com.application.gtahandlingeditor.controller;
    opens com.application.gtahandlingeditor.controller to javafx.fxml;
}