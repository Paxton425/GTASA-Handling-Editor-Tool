package com.application.gtahandlingeditor.service;

import com.application.gtahandlingeditor.controller.MainController;
import com.application.gtahandlingeditor.model.HandlingData;
import com.application.gtahandlingeditor.model.VehicleDatabase;
import com.application.gtahandlingeditor.model.VehicleDefinition;
import com.application.gtahandlingeditor.util.CfgWriter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileService {
    static Preferences prefs = Preferences.userNodeForPackage(MainController.class);
    private static final String KEY_LAST_OPEN_DIR   = "lastCfgDir";
    private static final String KEY_LAST_EXPORT_DIR = "lastExportDir";

    private static final Pattern DATA_LINE = Pattern.compile("^\\s*([A-Z0-9_]+)\\s+(.+)$");

    public static void setLastFilePath(File file){
        if(file.getParent() != null)
            prefs.put(KEY_LAST_OPEN_DIR, file.getParent());
    }

    public static Path getLastHandlingFilePath(){
        String lastDir = prefs.get("lastCfgDir", null);
        if(lastDir != null) return Path.of(lastDir);

        return new File(System.getProperty("user.home")).toPath();
    }

    /** Directory to seed the save dialog with. Never null (falls back to user.home). */
    public static File getStartDirectory() {
        for (String key : new String[]{KEY_LAST_EXPORT_DIR, KEY_LAST_OPEN_DIR}) {
            String path = prefs.get(key, null);
            if (path != null) {
                File dir = new File(path);
                if (dir.isDirectory()) return dir;
            }
        }
        File home = new File(System.getProperty("user.home"));
        return home.isDirectory() ? home : null;
    }

    /** Appends .cfg if missing. Returns a new File; original is untouched. */
    public static File ensureCfgExtension(File target) {
        if (target.getName().toLowerCase().endsWith(".cfg")) return target;
        return new File(target.getParentFile(), target.getName() + ".cfg");
    }

    /** Writes the export and remembers the directory on success. */
    public static void export(File target, List<HandlingData> cars) throws IOException {
        CfgWriter writer = CfgWriter.fromTemplate();
        writer.write(target.toPath(), cars);

        if (target.getParent() != null) {
            prefs.put(KEY_LAST_EXPORT_DIR, target.getParent());
        }
    }

    public static ObservableList<HandlingData> parseEntriesFromFile(File handlingFile, VehicleDatabase vehicleDatabase) {
        setLastFilePath(handlingFile);
        ObservableList<HandlingData> result = FXCollections.observableArrayList();

        try (BufferedReader reader = new BufferedReader(new FileReader(handlingFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith(";") || trimmed.equalsIgnoreCase("the end")) {
                    continue;
                }

                int modelId = 0;
                String category = "";

                Matcher m = DATA_LINE.matcher(trimmed);
                if (!m.matches()) continue;

                String handlingId = m.group(1);
                String payload = m.group(2);

                for(VehicleDefinition vehicle : vehicleDatabase.vehicles())
                    if(vehicle.handlingId().equals(handlingId)){
                        modelId = vehicle.modelId();
                        category = vehicle.category();
                    }

                try {
                    String[] f = tokenize(payload);

                    // A: handlingId (extracted above)
                    // B: fMass  C: fTurnMass  D: fDragMult
                    double mass          = d(f, 0);
                    double turnMass      = d(f, 1);
                    double dragMult      = d(f, 2);

                    // F/G/H: CentreOfMass (f[3], f[4], f[5])
                    double comX          = d(f, 3);
                    double comY          = d(f, 4);
                    double comZ          = d(f, 5);

                    // I: nPercentSubmerged (f[6], integer)
                    int percentSubmerged = i(f, 6);

                    // J: fTractionMultiplier  K: fTractionLoss  L: fTractionBias
                    double tractionMult  = d(f, 7);
                    double tractionLoss  = d(f, 8);
                    double tractionBias  = d(f, 9);

                    // M: numberOfGears  N: fMaxVelocity  O: fEngineAcceleration  P: fEngineInertia
                    int gears            = i(f, 10);
                    double maxVelocity   = d(f, 11);
                    double engineAccel   = d(f, 12);
                    double engineInertia = d(f, 13);

                    // Q: driveType  R: engineType
                    String driveType     = s(f, 14);
                    String engineType    = s(f, 15);

                    // S: fBrakeDeceleration  T: fBrakeBias  U: bABS
                    double brakeDecel    = d(f, 16);
                    double brakeBias     = d(f, 17);
                    boolean abs          = i(f, 18) == 1;

                    // V: fSteeringLock
                    double steeringLock  = d(f, 19);

                    // a: suspensionForce  b: damping  c: highSpdComDamp
                    double suspForce     = d(f, 20);
                    double suspDamp      = d(f, 21);
                    double suspHighSpd   = d(f, 22);

                    // d: upperLimit  e: lowerLimit  f: bias  g: antiDive
                    double suspUpper     = d(f, 23);
                    double suspLower     = d(f, 24);
                    double suspBias      = d(f, 25);
                    double suspAntiDive  = d(f, 26);

                    // aa: seatOffset  ab: collisionDamageMult  ac: monetaryValue
                    double seatOffset    = d(f, 27);
                    double collisionDmg  = d(f, 28);
                    int monetaryValue    = i(f, 29);

                    // af: modelFlags  ag: handlingFlags  (hex strings)
                    String modelFlags    = s(f, 30);
                    String handlingFlags = s(f, 31);

                    // ah: frontLights  ai: rearLights  aj: animGroup
                    int frontLights      = i(f, 32);
                    int rearLights       = i(f, 33);
                    int animGroup        = i(f, 34);

                    HandlingData data = new HandlingData(
                            modelId, handlingId, handlingId, category, // modelId/category filled later
                            mass, turnMass, dragMult,
                            tractionMult, maxVelocity,
                            comX, comY, comZ,
                            percentSubmerged,
                            tractionLoss, tractionBias,
                            gears, engineAccel, engineInertia,
                            driveType, engineType,
                            brakeDecel, brakeBias, abs,
                            steeringLock,
                            suspForce, suspDamp, suspHighSpd,
                            suspUpper, suspLower, suspBias, suspAntiDive,
                            seatOffset, collisionDmg, monetaryValue,
                            modelFlags, handlingFlags,
                            frontLights, rearLights, animGroup
                    );
                    result.add(data);
                } catch (Exception e) {
                    System.err.println("Parse failed: " + line + " → " + e.getMessage());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Splits payload into tokens while repairing known concatenations.
     * Key fixes:
     * - "0.40.37" → "0.4" + "0.37"  (seatOffset + collisionDamage)
     * - "40002004C04000" → "40002004" + "C04000"  (modelFlags + handlingFlags)
     */
    private static String[] tokenize(String payload) {
        String[] raw = payload.split("\\s+");
        List<String> out = new ArrayList<>();
        for (String tok : raw) {
            // Two decimal points: split before the second one
            int d1 = tok.indexOf('.');
            if (d1 >= 0) {
                int d2 = tok.indexOf('.', d1 + 1);
                if (d2 > d1) {
                    out.add(tok.substring(0, d2));
                    out.add(tok.substring(d2));
                    continue;
                }
            }
            // 12+ hex chars: split 8+remaining (modelFlags is 8 hex, handlingFlags 4-8 hex)
            if (tok.length() > 10 && tok.matches("[0-9A-Fa-f]+")) {
                out.add(tok.substring(0, 8));
                out.add(tok.substring(8));
                continue;
            }
            out.add(tok);
        }
        return out.toArray(new String[0]);
    }

    private static double d(String[] a, int idx) {
        if (idx >= a.length) return 0.0;
        try { return Double.parseDouble(a[idx]); } catch (NumberFormatException e) { return 0.0; }
    }

    private static int i(String[] a, int idx) {
        if (idx >= a.length) return 0;
        try { return Integer.parseInt(a[idx]); } catch (NumberFormatException e) { return 0; }
    }

    private static String s(String[] a, int idx) {
        return idx < a.length ? a[idx] : "";
    }


}
