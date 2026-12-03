/**
 * Contract for anything the park's staff can inspect for safety. A ride and a toilet are
 * otherwise unrelated types - they share no common ancestor - so Java's interface is the
 * reusable contract that lets one {@link Staff#performInspection(Inspectable)} method handle
 * both.
 *
 * <p>The contract deliberately holds only inspection concerns: recording an outcome, reporting
 * the current status, and being closed during the inspection and reopened afterwards. Nothing
 * about running an attraction belongs here, because a toilet has no visitors to serve.</p>
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public interface Inspectable {

    /** Close the item so it cannot be used while the inspection is under way. */
    void closeForInspection();

    /** Record the outcome of the inspection. */
    void recordInspectionResult(String result);

    /** Reopen the item after the inspection has finished. */
    void reopenAfterInspection();

    /**
     * @return {@code true} if the item is currently shut for an inspection
     */
    boolean isClosed();

    /**
     * @return a short human-readable report of the item and its inspection state
     */
    String getInspectionReport();
}
