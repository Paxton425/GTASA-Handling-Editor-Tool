package com.application.gtahandlingeditor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VehicleDatabase(
        String game,
        String version,
        String schemaVersion,
        List<CategoryDefinition> categories,
        List<VehicleDefinition> vehicles
) {}
