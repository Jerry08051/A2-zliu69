import java.util.List;

/**
 * A unit of work that runs a fixed number of cycles for one attraction on a worker thread. Several
 * of these tasks can be submitted to a thread pool so that different attractions run at the same
 * time rather than one after another. Each batch served is reported back to the park so the
 * shared park-wide total stays up to date.
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public class AttractionCycleTask implements Runnable {

    /** The attraction whose cycles this task runs. */
    private final Attraction attraction;

    /** The park the served visitors are reported to. */
    private final ThemePark park;

    /** How many cycles this task should run. */
    private final int cyclesToRun;

    /**
     * @param attraction  the attraction to operate
     * @param park        the shared park for recording served visitors
     * @param cyclesToRun  number of cycles to run
     */
    public AttractionCycleTask(Attraction attraction, ThemePark park, int cyclesToRun) {
        this.attraction = attraction;
        this.park = park;
        this.cyclesToRun = Math.max(1, cyclesToRun);
    }

    /**
     * Runs the requested cycles one by one; every batch served is recorded with the park.
     */
    @Override
    public void run() {
        for (int cycle = 1; cycle <= cyclesToRun; cycle++) {
            List<Visitor> served = attraction.runCycle();
            park.recordServedBatch(served);
        }
    }
}
