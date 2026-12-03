/**
 * Reusable inspection state shared by every {@link Inspectable} type. A ride and a toilet have
 * no common ancestor, so the inspection counters, status flag and result record are kept here
 * and delegated to, instead of being copied into both classes.
 *
 * <p>Package-private: it is an internal helper, not part of the park's public model.</p>
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
class InspectionState {

    /** Human-readable label used in log messages, for example {@code "Ride 'Thunder Coaster'"}. */
    private final String label;

    /** Current lifecycle state. */
    private InspectionStatus status = InspectionStatus.OPEN;

    /** Most recent inspection result, or {@code null} if never inspected. */
    private String inspectionResult;

    /**
     * @param label readable description of the item being inspected
     */
    InspectionState(String label) {
        this.label = label;
    }

    /** Closes the item so it cannot be used while the inspection runs. */
    void closeForInspection() {
        status = InspectionStatus.CLOSED_FOR_INSPECTION;
        System.out.println("[Inspection] " + label + " is now CLOSED for inspection.");
    }

    /** Records the outcome of the inspection. */
    void recordInspectionResult(String result) {
        this.inspectionResult = result;
        System.out.println("[Inspection] Result recorded for " + label + ": " + result);
    }

    /** Reopens the item once the inspection is over. */
    void reopenAfterInspection() {
        status = inspectionResult == null ? InspectionStatus.OPEN : InspectionStatus.INSPECTED;
        System.out.println("[Inspection] " + label + " is reopened; status is " + status + ".");
    }

    /**
     * @return {@code true} if the item is shut for an in-progress inspection
     */
    boolean isClosed() {
        return status == InspectionStatus.CLOSED_FOR_INSPECTION;
    }

    /**
     * @return the current inspection status
     */
    InspectionStatus getStatus() {
        return status;
    }

    /**
     * @return the most recent inspection result, or {@code null} if never inspected
     */
    String getInspectionResult() {
        return inspectionResult;
    }

    /**
     * Restores a previously saved status and result (used when loading the park from file).
     *
     * @param status          saved lifecycle state
     * @param inspectionResult saved result, or {@code null}
     */
    void restore(InspectionStatus status, String inspectionResult) {
        this.status = status == null ? InspectionStatus.OPEN : status;
        this.inspectionResult = inspectionResult;
    }

    /**
     * @return a short report combining the label and the current state
     */
    String getReport() {
        return label + " [" + status + "]";
    }
}
