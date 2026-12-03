/**
 * A park facility that is not an attraction but can still be inspected for safety. Shows how the
 * {@link Inspectable} contract reaches types that share no ancestor with a ride: a toilet has no
 * waiting line, no served history and no cycle, yet staff can inspect it through the same method.
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public class Toilet implements Inspectable {

    /** Digits-only facility ID. */
    private final String id;

    /** Facility name, for example {@code "Family Toilet - Block A"}. */
    private final String name;

    /** Shared inspection counters, status and result. */
    private final InspectionState inspection;

    /**
     * @param id   digits-only facility ID
     * @param name facility name
     */
    public Toilet(String id, String name) {
        this.id = validateId(id);
        this.name = validateName(name);
        this.inspection = new InspectionState("Toilet '" + name + "'");
    }

    /** Reject a blank ID. */
    private static String validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Toilet ID cannot be blank.");
        }
        return id.trim();
    }

    /** Reject a blank name. */
    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Toilet name cannot be blank.");
        }
        return name.trim();
    }

    /**
     * @return the facility ID
     */
    public String getId() {
        return id;
    }

    /**
     * @return the facility name
     */
    public String getName() {
        return name;
    }

    @Override
    public void closeForInspection() {
        inspection.closeForInspection();
    }

    @Override
    public void recordInspectionResult(String result) {
        inspection.recordInspectionResult(result);
    }

    @Override
    public void reopenAfterInspection() {
        inspection.reopenAfterInspection();
    }

    @Override
    public boolean isClosed() {
        return inspection.isClosed();
    }

    @Override
    public String getInspectionReport() {
        return inspection.getReport();
    }

    /**
     * @return the saved inspection result, used by the backup routine
     */
    String getInspectionResult() {
        return inspection.getInspectionResult();
    }

    /**
     * @return the saved inspection status, used by the backup routine
     */
    InspectionStatus getInspectionStatus() {
        return inspection.getStatus();
    }

    /**
     * Restores inspection state after loading from file.
     *
     * @param status          saved status
     * @param inspectionResult saved result
     */
    void restoreInspection(InspectionStatus status, String inspectionResult) {
        inspection.restore(status, inspectionResult);
    }

    @Override
    public String toString() {
        return "Toilet " + id + " | " + name + " | " + inspection.getStatus();
    }
}
