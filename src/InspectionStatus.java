/**
 * Lifecycle states of anything that can be inspected for safety.
 *
 * <ul>
 *     <li>{@link #OPEN} - usable by visitors;</li>
 *     <li>{@link #CLOSED_FOR_INSPECTION} - shut while an inspection is under way, cannot be used;</li>
 *     <li>{@link #INSPECTED} - inspected and reopened, with a result on record.</li>
 * </ul>
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public enum InspectionStatus {

    /** Usable by visitors. */
    OPEN,

    /** Temporarily shut for inspection; visitors cannot use it. */
    CLOSED_FOR_INSPECTION,

    /** Inspection completed; the item is open again and a result is recorded. */
    INSPECTED
}
