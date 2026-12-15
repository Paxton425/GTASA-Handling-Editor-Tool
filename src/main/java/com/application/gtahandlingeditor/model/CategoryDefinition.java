package com.application.gtahandlingeditor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CategoryDefinition(
        String id,
        String category
){}
