package com.application.gtahandlingeditor.data;

import com.application.gtahandlingeditor.model.VehicleDatabase;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class VehicleDatabaseLoader {

    private final ObjectMapper objectMapper = new ObjectMapper();
    String DEFAULT_DB_FILE_PATH = "/metadata/vehicles-data.json";

    public VehicleDatabase loadFromDefault() throws IOException {
        try (InputStream input = getClass().getResourceAsStream(DEFAULT_DB_FILE_PATH)) {
            if (input == null) {
                throw new IOException("Resource not found on classpath: " + DEFAULT_DB_FILE_PATH);
            }
            return objectMapper.readValue(input, VehicleDatabase.class);
        }
    }

    // Load bundled JSON from src/main/resources/metadata/vehicles-data.json
    public VehicleDatabase loadFromClasspath(String resourcePath) throws IOException {
        try (InputStream input = getClass().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IOException("Resource not found on classpath: " + resourcePath);
            }
            return objectMapper.readValue(input, VehicleDatabase.class);
        }
    }

    // Or load an external JSON file from disk
    public VehicleDatabase loadFromFile(Path filePath) throws IOException {
        try (InputStream input = Files.newInputStream(filePath)) {
            return objectMapper.readValue(input, VehicleDatabase.class);
        }
    }
}
