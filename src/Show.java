/**
 * A show attraction, such as a live stage performance. Unlike a ride, a show runs whenever it has
 * an operator: the performance goes ahead even to an empty house, and an empty performance still
 * counts as one cycle. A show does not need safety inspection, so it does not implement
 * {@link Inspectable}.
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public class Show extends Attraction {

    /**
     * @param id        digits-only show ID
     * @param name      show name
     * @param batchSize maximum visitors admitted per performance
     */
    public Show(String id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    /**
     * A show may run as long as it has an operator, whether or not anyone is waiting.
     *
     * @return {@code true} if an operator is assigned
     */
    @Override
    protected boolean canRunCycle() {
        return getOperator() != null;
    }

    @Override
    protected String refusalReason() {
        return "no operator is assigned.";
    }

    @Override
    protected String getTypeLabel() {
        return "Show";
    }
}
