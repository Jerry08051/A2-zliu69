import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Backs the park up to a plain text file and restores it on restart. The whole park is stored in
 * one file: each attraction, its operator, the visitors still waiting in its line and the visitors
 * already served. Records are one per line, fields separated by a pipe character.
 *
 * <p>The storage is treated as unreliable: a missing file, an unreadable file or a malformed line
 * must be reported clearly rather than crashing the program. A single bad line is skipped so the
 * rest of the park's data still loads. Files are closed with try-with-resources whether the work
 * succeeds or fails.</p>
 *
 * <p>Supported record formats:</p>
 * <ul>
 *     <li>{@code ATTR|RIDE|id|name|batchSize|cycleCount|staffId|staffName|staffAge|staffRole|inspectionResult}</li>
 *     <li>{@code ATTR|SHOW|id|name|batchSize|cycleCount|staffId|staffName|staffAge|staffRole}</li>
 *     <li>{@code FACILITY|TOILET|id|name|inspectionStatus|inspectionResult}</li>
 *     <li>{@code QUEUE|attractionId|visitorId|name|age|ticketType}</li>
 *     <li>{@code HIST|attractionId|visitorId|name|age|ticketType}</li>
 * </ul>
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public class ParkStore {

    /** Field separator used in the backup file. */
    private static final String DELIMITER = "|";

    /** Record type prefix for an attraction. */
    private static final String ATTR = "ATTR";

    /** Record type prefix for a non-attraction facility (for example a toilet). */
    private static final String FACILITY = "FACILITY";

    /** Record type prefix for a waiting visitor. */
    private static final String QUEUE = "QUEUE";

    /** Record type prefix for a served visitor. */
    private static final String HIST = "HIST";

    /**
     * Writes the current park state to the given file.
     *
     * @param park      the park to back up
     * @param filePath  destination file path
     */
    public void save(ThemePark park, String filePath) {
        if (park == null) {
            System.out.println("[Backup] No park supplied; nothing saved.");
            return;
        }
        File file = new File(filePath);
        try (BufferedWriter writer = new BufferedWriter(
                new java.io.OutputStreamWriter(new java.io.FileOutputStream(file),
                        StandardCharsets.UTF_8))) {
            for (Attraction attraction : park.allAttractions()) {
                writeAttraction(writer, attraction);
                for (Visitor visitor : attraction.getWaitingLineCopy()) {
                    writer.write(QUEUE + DELIMITER + attraction.getId() + DELIMITER
                            + visitorLine(visitor));
                    writer.newLine();
                }
                for (Visitor visitor : attraction.getServedHistoryCopy()) {
                    writer.write(HIST + DELIMITER + attraction.getId() + DELIMITER
                            + visitorLine(visitor));
                    writer.newLine();
                }
            }
            for (Toilet toilet : park.allFacilities()) {
                String status = toilet.getInspectionStatus().name();
                String result = toilet.getInspectionResult();
                writer.write(FACILITY + DELIMITER + "TOILET" + DELIMITER
                        + toilet.getId() + DELIMITER + toilet.getName() + DELIMITER
                        + status + DELIMITER + (result == null ? "" : result));
                writer.newLine();
            }
            System.out.println("[Backup] Park state saved to " + file.getName() + ".");
        } catch (IOException e) {
            System.out.println("[Backup] Could not write the backup file: " + e.getMessage());
        }
    }

    /** Writes one attraction record, including its operator and inspection result for rides. */
    private void writeAttraction(BufferedWriter writer, Attraction attraction) throws IOException {
        String type = attraction instanceof Ride ? "RIDE" : "SHOW";
        Staff operator = attraction.getOperator();
        String staffId = operator == null ? "" : operator.getId();
        String staffName = operator == null ? "" : operator.getName();
        String staffAge = operator == null ? "" : String.valueOf(operator.getAge());
        String staffRole = operator == null ? "" : operator.getRole();

        StringBuilder line = new StringBuilder();
        line.append(ATTR).append(DELIMITER).append(type).append(DELIMITER)
                .append(attraction.getId()).append(DELIMITER)
                .append(attraction.getName()).append(DELIMITER)
                .append(attraction.getBatchSize()).append(DELIMITER)
                .append(attraction.getCycleCount()).append(DELIMITER)
                .append(staffId).append(DELIMITER)
                .append(staffName).append(DELIMITER)
                .append(staffAge).append(DELIMITER)
                .append(staffRole);

        if (attraction instanceof Ride ride) {
            String result = ride.getInspectionResult();
            line.append(DELIMITER).append(result == null ? "" : result);
        }
        writer.write(line.toString());
        writer.newLine();
    }

    /** Builds the shared visitor field tail used by QUEUE and HIST records. */
    private String visitorLine(Visitor visitor) {
        return visitor.getId() + DELIMITER + visitor.getName() + DELIMITER
                + visitor.getAge() + DELIMITER + visitor.getTicketType();
    }

    /**
     * Loads a park from the given file. A missing file produces an empty park with a clear message;
     * malformed lines are skipped with a warning and do not abort the rest of the load.
     *
     * @param filePath source backup file path
     * @return the restored park (possibly empty if the file could not be read)
     */
    public ThemePark load(String filePath) {
        ThemePark park = new ThemePark();
        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("[Restore] Backup file '" + file.getName()
                    + "' was not found; starting with an empty park.");
            return park;
        }

        Map<String, Attraction> byId = new HashMap<>();
        int skipped = 0;

        try (BufferedReader reader = new BufferedReader(
                new java.io.InputStreamReader(new java.io.FileInputStream(file),
                        StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] parts = line.split(Pattern.quote(DELIMITER), -1);
                    String recordType = parts[0];
                    switch (recordType) {
                        case ATTR -> restoreAttraction(parts, park, byId);
                        case FACILITY -> restoreFacility(parts, park);
                        case QUEUE -> restoreVisitor(parts, byId, true);
                        case HIST -> restoreVisitor(parts, byId, false);
                        default -> throw new IllegalArgumentException("unknown record type");
                    }
                } catch (RuntimeException e) {
                    skipped++;
                    System.out.println("[Restore] Skipped a malformed line: \"" + line
                            + "\" (" + e.getMessage() + ").");
                }
            }
            System.out.println("[Restore] Finished reading '" + file.getName() + "'"
                    + (skipped > 0 ? ("; " + skipped + " line(s) skipped.") : "."));
        } catch (FileNotFoundException e) {
            System.out.println("[Restore] Backup file could not be opened; empty park returned.");
        } catch (IOException e) {
            System.out.println("[Restore] Could not read the backup file: " + e.getMessage()
                    + "; loaded whatever was read before the failure.");
        }
        return park;
    }

    /** Reconstructs one attraction and its operator from an ATTR record. */
    private void restoreAttraction(String[] parts, ThemePark park, Map<String, Attraction> byId) {
        // ATTR, TYPE, id, name, batchSize, cycleCount, staffId, staffName, staffAge, staffRole[, result]
        if (parts.length < 10) {
            throw new IllegalArgumentException("not enough attraction fields");
        }
        String type = parts[1];
        String id = parts[2];
        String name = parts[3];
        int batchSize = Integer.parseInt(parts[4]);
        int cycleCount = Integer.parseInt(parts[5]);
        String staffId = parts[6];
        String staffName = parts[7];
        int staffAge = parts[8].isEmpty() ? 0 : Integer.parseInt(parts[8]);
        String staffRole = parts[9];

        Attraction attraction;
        if ("RIDE".equals(type)) {
            attraction = new Ride(id, name, batchSize);
            if (parts.length >= 11 && !parts[10].isEmpty()) {
                ((Ride) attraction).restoreInspection(InspectionStatus.INSPECTED, parts[10]);
            }
        } else if ("SHOW".equals(type)) {
            attraction = new Show(id, name, batchSize);
        } else {
            throw new IllegalArgumentException("unknown attraction type: " + type);
        }

        attraction.restoreCycleCount(cycleCount);
        park.registerAttraction(attraction);
        byId.put(id, attraction);

        if (!staffId.isEmpty()) {
            Staff operator = new Staff(staffId, staffName, staffAge, staffRole);
            attraction.assignOperator(operator);
        }
    }

    /** Reconstructs one toilet facility and registers it with the restored park. */
    private void restoreFacility(String[] parts, ThemePark park) {
        // FACILITY, TOILET, id, name, inspectionStatus, inspectionResult
        if (parts.length < 5) {
            throw new IllegalArgumentException("not enough facility fields");
        }
        String type = parts[1];
        if (!"TOILET".equals(type)) {
            throw new IllegalArgumentException("unknown facility type: " + type);
        }
        String id = parts[2];
        String name = parts[3];
        InspectionStatus status = InspectionStatus.valueOf(parts[4]);
        String result = parts.length >= 6 && !parts[5].isEmpty() ? parts[5] : null;
        Toilet toilet = new Toilet(id, name);
        toilet.restoreInspection(status, result);
        park.registerFacility(toilet);
    }

    /** Reconstructs a waiting or served visitor and attaches it to the matching attraction. */
    private void restoreVisitor(String[] parts, Map<String, Attraction> byId, boolean waiting) {
        // QUEUE/HIST, attractionId, visitorId, name, age, ticketType
        if (parts.length < 6) {
            throw new IllegalArgumentException("not enough visitor fields");
        }
        String attractionId = parts[1];
        Attraction attraction = byId.get(attractionId);
        if (attraction == null) {
            throw new IllegalArgumentException("no attraction with ID " + attractionId);
        }
        Visitor visitor = new Visitor(parts[2], parts[3], Integer.parseInt(parts[4]), parts[5]);
        if (waiting) {
            attraction.restoreWaitingVisitor(visitor);
        } else {
            attraction.restoreServedVisitor(visitor);
        }
    }
}
