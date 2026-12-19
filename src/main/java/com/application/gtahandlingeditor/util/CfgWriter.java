package com.application.gtahandlingeditor.util;

import com.application.gtahandlingeditor.model.HandlingData;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CfgWriter {

    /** Classpath location of the bundled template. */
    private static final String TEMPLATE_RESOURCE = "/template/handling.cfg";

    private static final String PH_TIMESTAMP      = "{{TIMESTAMP}}";
    private static final String PH_CARS           = "{{CARS}}";
    private static final String PH_BIKES          = "{{BIKES}}";
    private static final String PH_BOATS          = "{{BOATS}}";
    private static final String PH_PLANES         = "{{PLANES}}";
    private static final String PH_HELICOPTERS    = "{{HELICOPTERS}}";
    private static final String PH_BOAT_HANDLING  = "{{BOAT_HANDLING}}";
    private static final String PH_BIKE_HANDLING  = "{{BIKE_HANDLING}}";
    private static final String PH_PLANE_HANDLING = "{{PLANE_HANDLING}}";

    private final String template;

    private CfgWriter(String template) {
        this.template = template;
    }

    /** Build from the bundled classpath template. Call once at startup. */
    public static CfgWriter fromTemplate() throws IOException {
        try (InputStream is = CfgWriter.class.getResourceAsStream(TEMPLATE_RESOURCE)) {
            if (is == null) {
                throw new IOException("Template not found on classpath: " + TEMPLATE_RESOURCE);
            }
            return new CfgWriter(new String(is.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    /**
     * Writes a fresh cfg to target.
     *
     * @param cars          every HandlingData row to emit (already bucketed or not — see
     *                      {@link #sectionOf(HandlingData)}).
     * @param specialLines  the verbatim '%', '!' and '$' rows for boats/bikes/planes,
     *                      keyed by their leading marker char. Each list may be empty.
     */
    public void write(Path target,
                      List<HandlingData> cars,
                      List<String> boatHandling,
                      List<String> bikeHandling,
                      List<String> planeHandling) throws IOException {

        // Bucket every row by section. Unknown rows go to CARS.
        Map<String, List<HandlingData>> buckets = new LinkedHashMap<>();
        buckets.put(PH_CARS,        new ArrayList<>());
        buckets.put(PH_BIKES,       new ArrayList<>());
        buckets.put(PH_BOATS,       new ArrayList<>());
        buckets.put(PH_PLANES,      new ArrayList<>());
        buckets.put(PH_HELICOPTERS, new ArrayList<>());

        for (HandlingData h : cars) {
            buckets.get(sectionOf(h)).add(h);
        }

        String out = template;

        out = out.replace(PH_TIMESTAMP, LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        for (Map.Entry<String, List<HandlingData>> e : buckets.entrySet()) {
            String block = e.getValue().stream()
                    .map(this::formatCarLine)
                    .collect(Collectors.joining("\r\n"));
            out = out.replace(e.getKey(), block);
        }

        out = out.replace(PH_BOAT_HANDLING,  joinLines(boatHandling));
        out = out.replace(PH_BIKE_HANDLING,  joinLines(bikeHandling));
        out = out.replace(PH_PLANE_HANDLING, joinLines(planeHandling));

        // Fail loudly if the template still has any unresolved placeholder.
        if (out.contains("{{") || out.contains("}}")) {
            int at = out.indexOf("{{");
            String snippet = out.substring(at, Math.min(out.length(), at + 40));
            throw new IOException("Unresolved template placeholder near: " + snippet);
        }

        Files.writeString(target, out, StandardCharsets.UTF_8);
    }

    /** Convenience overload for callers that only have the car rows. */
    public void write(Path target, List<HandlingData> cars) throws IOException {
        write(target, cars, List.of(), List.of(), List.of());
    }

    // ------------------------------------------------------------------
    // Section bucketing
    // ------------------------------------------------------------------

    /**
     * Maps a HandlingData row to one of the section placeholders.
     *
     * NOTE: this uses the HandlingData's own category/type info if available.
     * If your HandlingData does not carry the vehicleType, adjust the predicate
     * to match whatever field you do carry (e.g. categoryProperty()).
     */
    private String sectionOf(HandlingData h) {
        String type = vehicleType(h);
        if (type == null) type = "";

        switch (type.toLowerCase(Locale.ROOT)) {
            case "motorcycle":
            case "bicycle":
                return PH_BIKES;
            case "boat":
                return PH_BOATS;
            case "plane":
                return PH_PLANES;
            case "helicopter":
                return PH_HELICOPTERS;
            default:
                return PH_CARS; // automobile, trailer, train, rc, unknown
        }
    }

    /**
     * Override this or change the implementation to match whatever field your
     * HandlingData exposes for the vehicle type.
     *
     * Example (if HandlingData has a vehicleTypeProperty()):
     *   return h.vehicleTypeProperty().get();
     *
     * If it does NOT, return null and sectionOf() will default to CARS.
     */
    private String vehicleType(HandlingData h) {
        // TODO: replace with the actual accessor on your HandlingData model,
        // e.g. h.vehicleTypeProperty().get() or h.getVehicleType().
        return null;
    }

    // ------------------------------------------------------------------
    // Line formatting
    // ------------------------------------------------------------------

    private String formatCarLine(HandlingData c) {
        return String.format(Locale.ROOT,
                "%-14s %8.1f %9.1f %5.2f %5.1f %5.2f %5.2f %3d %4.2f %4.2f %4.2f  %d %5.1f %4.1f %5.1f %s %s  %5.2f %4.2f %d %5.2f  %4.2f %4.2f %5.2f %5.2f %5.2f %4.2f %4.2f       %4.2f %4.2f %6d    %s    %s    %d  %d    %d",
                c.handlingIdProperty().get(),
                c.massProperty().get(), c.turnMassProperty().get(), c.dragMultProperty().get(),
                c.centreOfMassXProperty().get(), c.centreOfMassYProperty().get(), c.centreOfMassZProperty().get(),
                c.percentSubmergedProperty().get(),
                c.tractionMultProperty().get(), c.tractionLossProperty().get(), c.tractionBiasProperty().get(),
                c.numberOfGearsProperty().get(), c.maxVelocityProperty().get(),
                c.engineAccelerationProperty().get(), c.engineInertiaProperty().get(),
                c.driveTypeProperty().get(), c.engineTypeProperty().get(),
                c.brakeDecelerationProperty().get(), c.brakeBiasProperty().get(), c.absProperty().get() ? 1 : 0,
                c.steeringLockProperty().get(),
                c.suspensionForceLevelProperty().get(), c.suspensionDampingLevelProperty().get(),
                c.suspensionHighSpdComDampProperty().get(),
                c.suspensionUpperLimitProperty().get(), c.suspensionLowerLimitProperty().get(),
                c.suspensionBiasProperty().get(), c.suspensionAntiDiveProperty().get(),
                c.seatOffsetDistanceProperty().get(), c.collisionDamageMultiplierProperty().get(),
                c.monetaryValueProperty().get(),
                padHex(c.modelFlagsProperty().get(), 8),
                padHex(c.handlingFlagsProperty().get(), 8),
                c.frontLightsProperty().get(), c.rearLightsProperty().get(),
                c.animGroupProperty().get()
        );
    }

    private static String joinLines(List<String> lines) {
        if (lines == null || lines.isEmpty()) return "";
        return String.join("\r\n", lines);
    }

    private static String padHex(String hex, int width) {
        if (hex == null || hex.isBlank()) return "0";
        String h = hex.toUpperCase(Locale.ROOT);
        h = h.replaceFirst("^0+(?=.)", "");
        if (h.length() >= width) return h;
        return "0".repeat(width - h.length()) + h;
    }
}