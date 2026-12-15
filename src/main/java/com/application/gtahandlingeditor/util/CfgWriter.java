package com.application.gtahandlingeditor.util;

import com.application.gtahandlingeditor.model.HandlingData;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CfgWriter {

    /** Classpath location of the bundled template. */
    private static final String TEMPLATE_RESOURCE = "/template/handling.cfg";

    /** Column legend line that ends the header zone (the last "; A   B   C ..." line). */
    private static final String COLUMN_LEGEND_PREFIX = "; A ";

    private final List<String> headerLines;
    private final List<String> boatBlock;
    private final List<String> bikeBlock;
    private final List<String> planeBlock;

    private CfgWriter(List<String> headerLines,
                      List<String> boatBlock,
                      List<String> bikeBlock,
                      List<String> planeBlock) {
        this.headerLines = headerLines;
        this.boatBlock = boatBlock;
        this.bikeBlock = bikeBlock;
        this.planeBlock = planeBlock;
    }

    /** Build from the bundled classpath template. Call once at startup. */
    public static CfgWriter fromTemplate() throws IOException {
        try (InputStream is = CfgWriter.class.getResourceAsStream(TEMPLATE_RESOURCE)) {
            if (is == null) {
                throw new IOException("Template not found on classpath: " + TEMPLATE_RESOURCE);
            }
            List<String> all = new ArrayList<>();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) {
                    all.add(line);
                }
            }
            return splitTemplate(all);
        }
    }

    /**
     * Splits the template into four zones:
     *  - headerLines : everything up to and including the final "; A ..." legend line
     *  - boatBlock   : lines whose first non-space char is '%'
     *  - bikeBlock   : lines whose first non-space char is '!'
     *  - planeBlock  : lines whose first non-space char is '$'
     *
     * Comment lines immediately preceding a block marker are attached to that block
     * so their explanatory headers travel with the data.
     */
    private static CfgWriter splitTemplate(List<String> all) {
        List<String> header = new ArrayList<>();
        List<String> boat = new ArrayList<>();
        List<String> bike = new ArrayList<>();
        List<String> plane = new ArrayList<>();

        // --- Find the header boundary: last line that starts with the column legend prefix.
        int headerEnd = -1;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).startsWith(COLUMN_LEGEND_PREFIX)) {
                headerEnd = i;
            }
        }
        if (headerEnd < 0) {
            // Fallback: header is everything before the first data-looking line
            headerEnd = 0;
            while (headerEnd < all.size()
                    && (all.get(headerEnd).isBlank()
                    || all.get(headerEnd).startsWith(";"))) {
                headerEnd++;
            }
            headerEnd--; // last comment line
        }
        header.addAll(all.subList(0, headerEnd + 1));

        // --- Walk remaining lines, collecting blocks by marker.
        // A small buffer of comment lines attaches to whichever block follows.
        List<String> pendingComments = new ArrayList<>();
        for (int i = headerEnd + 1; i < all.size(); i++) {
            String line = all.get(i);
            String trimmed = line.stripLeading();
            char first = trimmed.isEmpty() ? ' ' : trimmed.charAt(0);

            if (first == '%') {
                boat.addAll(pendingComments); pendingComments.clear();
                boat.add(line);
            } else if (first == '!') {
                bike.addAll(pendingComments); pendingComments.clear();
                bike.add(line);
            } else if (first == '$') {
                plane.addAll(pendingComments); pendingComments.clear();
                plane.add(line);
            } else if (trimmed.startsWith(";") || trimmed.isEmpty()) {
                pendingComments.add(line);
            } else {
                // Unexpected data line outside car block — ignore; shouldn't happen
                // once the template is parsed correctly.
                pendingComments.clear();
            }
        }

        return new CfgWriter(header, boat, bike, plane);
    }

    /** Write a fresh cfg to target using current HandlingData list. */
    public void write(Path target, List<HandlingData> cars) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            final String NL = "\r\n";

            // 1. Header with provenance spliced after "; Created"
            boolean provenanceInjected = false;
            for (String line : headerLines) {
                w.write(line); w.write(NL);
                if (!provenanceInjected && line.startsWith("; Created")) {
                    w.write("; Updated At: " + LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    w.write(NL);
                    w.write("; Modified by: GTASA Handling Editor Tool");
                    w.write(NL);
                    provenanceInjected = true;
                }
            }

            // 2. Regenerated car block
            for (HandlingData car : cars) {
                w.write(formatCarLine(car));
                w.write(NL);
            }

            // 3. Verbatim non-car blocks (with their attached comment headers)
            for (String line : boatBlock)  { w.write(line); w.write(NL); }
            for (String line : bikeBlock)  { w.write(line); w.write(NL); }
            for (String line : planeBlock) { w.write(line); w.write(NL); }
        }
    }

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

    private static String padHex(String hex, int width) {
        if (hex == null || hex.isBlank()) return "0";
        String h = hex.toUpperCase(Locale.ROOT);
        // Strip only genuine leading zeros, keep at least one digit
        h = h.replaceFirst("^0+(?=.)", "");
        if (h.length() >= width) return h;
        return "0".repeat(width - h.length()) + h;
    }
}