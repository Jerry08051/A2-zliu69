/**
 * A ride attraction, such as a roller coaster or merry-go-round. A ride only runs when it has an
 * operator, at least one visitor waiting, and is not shut for inspection; an empty line means it
 * stays idle. A ride is also {@link Inspectable}: staff close it for a safety inspection and
 * reopen it afterwards.
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public class Ride extends Attraction implements Inspectable {

    /** Shared inspection state delegated to the reusable helper. */
    private final InspectionState inspection;

    /**
     * @param id        digits-only ride ID
     * @param name      ride name
     * @param batchSize maximum visitors dispatched per cycle
     */
    public Ride(String id, String name, int batchSize) {
        super(id, name, batchSize);
        this.inspection = new InspectionState("Ride '" + name + "'");
    }

    /**
     * A ride may run only with an operator, a waiting visitor and no inspection closure.
     *
     * @return {@code true} if all three conditions hold
     */
    @Override
    protected boolean canRunCycle() {
        return getOperator() != null && waitingCount() > 0 && !inspection.isClosed();
    }

    @Override
    protected String refusalReason() {
        if (getOperator() == null) {
            return "no operator is assigned.";
        }
        if (inspection.isClosed()) {
            return "the ride is closed for inspection.";
        }
        return "nobody is waiting in the line.";
    }

    @Override
    protected String getTypeLabel() {
        return "Ride";
    }

    // ---- Inspectable contract, delegated to the shared inspection state -----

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
     * @param status           saved status
     * @param inspectionResult saved result
     */
    void restoreInspection(InspectionStatus status, String inspectionResult) {
        inspection.restore(status, inspectionResult);
    }
}
