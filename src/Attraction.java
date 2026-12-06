import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Shared backbone for every park attraction. Holds the state and machinery common to a ride and a
 * show: the identifier, name, operator, waiting line, served history, visitors per cycle and cycle
 * count. The shared "run a cycle" routine lives here once, while each concrete attraction
 * supplies its own rule for whether a cycle may start.
 *
 * <p>The class is abstract: a generic "attraction" that is neither a ride nor a show cannot be
 * created, and every subclass must answer the run-rule questions.</p>
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public abstract class Attraction {

    /** Digits-only attraction identifier used to look the attraction up in the park map. */
    private final String id;

    /** Attraction name shown in reports. */
    private final String name;

    /** Maximum number of visitors served in one cycle. */
    private final int batchSize;

    /** Staff member operating the attraction, or {@code null} if none is assigned. */
    private Staff operator;

    /** Visitors waiting in arrival order; the head of the queue is served next. */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /** Visitors already served; the same visitor may appear more than once across cycles. */
    private final List<Visitor> servedHistory = new ArrayList<>();

    /** How many cycles have run during the day. */
    private int cycleCount;

    /**
     * @param id        digits-only attraction ID
     * @param name      attraction name
     * @param batchSize maximum visitors served per cycle, at least one
     */
    protected Attraction(String id, String name, int batchSize) {
        this.id = validateId(id);
        this.name = validateName(name);
        this.batchSize = validateBatchSize(batchSize);
        this.cycleCount = 0;
    }

    /** Reject a blank attraction ID. */
    private static String validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction ID cannot be blank.");
        }
        return id.trim();
    }

    /** Reject a blank attraction name. */
    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name cannot be blank.");
        }
        return name.trim();
    }

    /** A cycle must be able to serve at least one visitor. */
    private static int validateBatchSize(int batchSize) {
        if (batchSize < 1) {
            throw new IllegalArgumentException(
                    "Batch size must be at least 1, but was: " + batchSize);
        }
        return batchSize;
    }

    // ---- Operator assignment -------------------------------------------------

    /**
     * Assigns the staff member who operates this attraction.
     *
     * @param staff the operator to assign
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("[Operator] No staff supplied for " + name + "; operator unchanged.");
            return;
        }
        this.operator = staff;
        System.out.println("[Operator] " + staff.getName() + " (staff " + staff.getId()
                + ") is now operating " + name + ".");
    }

    /** Removes the current operator, if any. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("[Operator] " + name + " has no operator to remove.");
            return;
        }
        System.out.println("[Operator] " + operator.getName() + " (staff " + operator.getId()
                + ") has left operating " + name + ".");
        this.operator = null;
    }

    /**
     * @return the current operator, or {@code null} if none is assigned
     */
    public Staff getOperator() {
        return operator;
    }

    // ---- Waiting line (Part 3) ----------------------------------------------

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the visitor joining the line
     */
    public void joinLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[Queue] No visitor supplied, so nobody joined " + name + ".");
            return;
        }
        waitingLine.offer(visitor);
        System.out.println("[Queue] " + visitor.getName() + " (visitor " + visitor.getId()
                + ") joined the line for " + name + ". Waiting: " + waitingLine.size() + ".");
    }

    /**
     * Removes and returns the visitor at the head of the line.
     *
     * @return the next visitor to serve, or {@code null} if the line is empty
     */
    public Visitor serveNext() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[Queue] " + name + " has nobody waiting to be served.");
        } else {
            System.out.println("[Queue] " + next.getName() + " (visitor " + next.getId()
                    + ") is next to be served at " + name + ".");
        }
        return next;
    }

    /** Prints every waiting visitor in arrival order. */
    public void displayWaitingLine() {
        System.out.println("[Queue] Waiting line for " + name + " (" + waitingLine.size()
                + " visitor(s)):");
        if (waitingLine.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("  " + position + ". " + visitor);
            position++;
        }
    }

    /**
     * @return how many visitors are currently waiting
     */
    public int waitingCount() {
        return waitingLine.size();
    }

    /**
     * Finds a visitor still waiting in line by their ID.
     *
     * @param visitorId the visitor ID to look for
     * @return the matching waiting visitor, or {@code null} if none matches
     */
    public Visitor findWaitingVisitorById(String visitorId) {
        if (visitorId == null) {
            return null;
        }
        for (Visitor visitor : waitingLine) {
            if (visitorId.equals(visitor.getId())) {
                return visitor;
            }
        }
        return null;
    }

    /**
     * Removes a waiting visitor by ID. Only the waiting line is affected; visitors already
     * recorded in the served history are left untouched.
     *
     * @param visitorId the visitor ID to remove
     * @return {@code true} if a waiting visitor was removed, {@code false} if no match was found
     */
    public boolean removeWaitingVisitorById(String visitorId) {
        if (visitorId == null) {
            return false;
        }
        return waitingLine.removeIf(visitor -> visitorId.equals(visitor.getId()));
    }

    // ---- Served history (Part 4) -------------------------------------------

    /**
     * Records a visitor as having been served by this attraction.
     *
     * @param visitor the served visitor
     */
    public void recordServed(Visitor visitor) {
        if (visitor == null) {
            return;
        }
        servedHistory.add(visitor);
    }

    /**
     * Checks whether the visitor has already been recorded in this history.
     *
     * @param visitor the visitor to look for
     * @return {@code true} if a visitor with the same ID appears in the history
     */
    public boolean hasServed(Visitor visitor) {
        return visitor != null && servedHistory.contains(visitor);
    }

    /**
     * @return how many visitor visits are recorded (repeated visits counted separately)
     */
    public int servedCount() {
        return servedHistory.size();
    }

    /** Prints the history in service order. */
    public void displayHistory() {
        System.out.println("[History] Served history for " + name + " (" + servedHistory.size()
                + " visit(s)):");
        printHistory(servedHistory);
    }

    /** Prints the history sorted by visitor age (natural ordering). */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        Collections.sort(sorted);
        System.out.println("[History] " + name + " history ordered by age:");
        printHistory(sorted);
    }

    /** Prints the history sorted by name, then by ticket type. */
    public void displayHistoryByNameThenTicket() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        sorted.sort(Visitor.BY_NAME_THEN_TICKET);
        System.out.println("[History] " + name + " history ordered by name, then ticket type:");
        printHistory(sorted);
    }

    /** Shared helper that prints a supplied list of visitors, one per line. */
    private void printHistory(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("  (no visitors served yet)");
            return;
        }
        int position = 1;
        for (Visitor visitor : visitors) {
            System.out.println("  " + position + ". " + visitor);
            position++;
        }
    }

    // ---- Running a cycle (Part 5) ------------------------------------------

    /**
     * Runs one cycle if the attraction's own rule allows it. The shared routine takes up to
     * {@link #batchSize} visitors from the head of the line, moves them into the history and
     * counts the cycle; the decision about whether it may start is left to the subclass.
     *
     * <p>The method is {@code synchronized} so that one attraction's waiting line, served history
     * and cycle count are not updated by two threads at the same time during the concurrent run.</p>
     *
     * @return the visitors served in this cycle (empty if the cycle did not run)
     */
    public synchronized final List<Visitor> runCycle() {
        if (!canRunCycle()) {
            System.out.println("[Cycle] " + name + " did NOT run: " + refusalReason());
            return Collections.emptyList();
        }

        List<Visitor> served = new ArrayList<>();
        int toTake = Math.min(batchSize, waitingLine.size());
        for (int i = 0; i < toTake; i++) {
            Visitor visitor = waitingLine.poll();
            recordServed(visitor);
            served.add(visitor);
        }

        cycleCount++;
        System.out.println("[Cycle] " + getTypeLabel() + " '" + name + "' completed cycle "
                + cycleCount + "; served " + served.size() + " visitor(s).");
        for (Visitor visitor : served) {
            System.out.println("    - served " + visitor.getName() + " (visitor " + visitor.getId() + ")");
        }
        if (served.isEmpty()) {
            System.out.println("    - the performance went ahead to an empty house.");
        }
        return served;
    }

    /**
     * @return {@code true} if a cycle may start right now
     */
    protected abstract boolean canRunCycle();

    /**
     * @return a human-readable reason the cycle cannot start, used in the refusal message
     */
    protected abstract String refusalReason();

    /**
     * @return the short type label used in log messages, for example "Ride" or "Show"
     */
    protected abstract String getTypeLabel();

    // ---- Accessors used by the park and the backup routine -----------------

    /**
     * @return the attraction ID
     */
    public String getId() {
        return id;
    }

    /**
     * @return the attraction name
     */
    public String getName() {
        return name;
    }

    /**
     * @return maximum visitors served per cycle
     */
    public int getBatchSize() {
        return batchSize;
    }

    /**
     * @return how many cycles have run today
     */
    public int getCycleCount() {
        return cycleCount;
    }

    /**
     * @return a copy of the waiting line, in arrival order
     */
    public List<Visitor> getWaitingLineCopy() {
        return new ArrayList<>(waitingLine);
    }

    /**
     * @return a copy of the served history, in service order
     */
    public List<Visitor> getServedHistoryCopy() {
        return new ArrayList<>(servedHistory);
    }

    /**
     * Restores the cycle count after loading from file.
     *
     * @param cycleCount saved cycle count
     */
    void restoreCycleCount(int cycleCount) {
        this.cycleCount = Math.max(0, cycleCount);
    }

    /**
     * Restores a waiting visitor after loading from file.
     *
     * @param visitor the visitor to put back in the line
     */
    void restoreWaitingVisitor(Visitor visitor) {
        waitingLine.offer(visitor);
    }

    /**
     * Restores a served visitor after loading from file.
     *
     * @param visitor the visitor to put back in the history
     */
    void restoreServedVisitor(Visitor visitor) {
        servedHistory.add(visitor);
    }

    @Override
    public String toString() {
        return getTypeLabel() + " " + id + " | " + name + " | batch " + batchSize
                + " | cycles " + cycleCount + " | waiting " + waitingLine.size()
                + " | served " + servedHistory.size();
    }
}
