package com.application.gtahandlingeditor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VehicleDefinition(
        int modelId,
        String modelName,
        String displayName,
        String handlingId,
        String category,
        String subCategory
) {}