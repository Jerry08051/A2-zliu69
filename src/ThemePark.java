import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Park-level manager that holds every attraction together. It can look an attraction up directly
 * by its identifier, report how many visitor visits each attraction has served, and report how many
 * distinct visitors the park admitted across the day (a visitor who returns several times counts
 * only once in that total).
 *
 * <p>The park-wide served total used in the concurrent run is an {@link AtomicInteger} so that
 * several attractions updating it at the same time cannot lose an update.</p>
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public class ThemePark {

    /** Attractions keyed by ID for single-step lookup. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /** Non-attraction inspectable facilities (e.g. toilets) keyed by ID for lookup and backup. */
    private final Map<String, Toilet> facilities = new HashMap<>();

    /** Visitors admitted at least once today; duplicates are removed by visitor equality. */
    private final Set<Visitor> distinctVisitors = Collections.synchronizedSet(new HashSet<>());

    /** Park-wide count of visitor visits served today, shared by concurrent attractions. */
    private final AtomicInteger totalServedToday = new AtomicInteger(0);

    /**
     * Registers an attraction with the park.
     *
     * @param attraction the attraction to add
     * @return {@code true} if registered, {@code false} if an attraction with the same ID exists
     */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("[Park] Cannot register a null attraction.");
            return false;
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("[Park] An attraction with ID " + attraction.getId()
                    + " is already registered; registration rejected.");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("[Park] Registered " + attraction.getTypeLabel() + " '"
                + attraction.getName() + "' (ID " + attraction.getId() + ").");
        return true;
    }

    /**
     * Removes an attraction by ID.
     *
     * @param id the attraction ID to remove
     * @return {@code true} if an attraction was removed, {@code false} if no such ID exists
     */
    public boolean removeAttraction(String id) {
        Attraction removed = attractions.remove(id);
        if (removed == null) {
            System.out.println("[Park] No attraction with ID " + id + " to remove.");
            return false;
        }
        System.out.println("[Park] Removed " + removed.getTypeLabel() + " '" + removed.getName()
                + "' (ID " + id + ").");
        return true;
    }

    /**
     * Registers a non-attraction inspectable facility (for example a toilet) with the park.
     *
     * @param facility the facility to add
     * @return {@code true} if registered, {@code false} if a facility with the same ID exists
     */
    public boolean registerFacility(Toilet facility) {
        if (facility == null) {
            System.out.println("[Park] Cannot register a null facility.");
            return false;
        }
        if (facilities.containsKey(facility.getId())) {
            System.out.println("[Park] A facility with ID " + facility.getId()
                    + " is already registered; registration rejected.");
            return false;
        }
        facilities.put(facility.getId(), facility);
        System.out.println("[Park] Registered toilet '" + facility.getName()
                + "' (ID " + facility.getId() + ").");
        return true;
    }

    /**
     * Finds a facility directly by its identifier.
     *
     * @param id the facility ID
     * @return the matching facility, or {@code null} if none has that ID
     */
    public Toilet findFacilityById(String id) {
        if (id == null) {
            return null;
        }
        return facilities.get(id);
    }

    /**
     * @return all registered facilities as a collection for reporting and backup
     */
    public Collection<Toilet> allFacilities() {
        return new ArrayList<>(facilities.values());
    }

    /**
     * Finds an attraction directly by its identifier.
     *
     * @param id the attraction ID
     * @return the matching attraction, or {@code null} if none has that ID
     */
    public Attraction findAttractionById(String id) {
        if (id == null) {
            return null;
        }
        return attractions.get(id);
    }

    /**
     * Reports how many visitor visits one attraction has served (repeat visits count separately).
     *
     * @param attraction the attraction to report on
     * @return the number of recorded served visits
     */
    public int seatsServedFor(Attraction attraction) {
        return attraction == null ? 0 : attraction.servedCount();
    }

    /**
     * Records visitors served in a cycle: each enters the distinct-visitor set once, and the
     * park-wide visit total grows by the number served.
     *
     * @param served the visitors served in the latest cycle
     */
    public void recordServedBatch(List<Visitor> served) {
        if (served == null) {
            return;
        }
        for (Visitor visitor : served) {
            distinctVisitors.add(visitor);
            totalServedToday.incrementAndGet();
        }
    }

    /**
     * @return how many distinct visitors were admitted today (repeat visits counted once)
     */
    public int distinctVisitorCount() {
        return distinctVisitors.size();
    }

    /**
     * @return the park-wide total of visitor visits served today
     */
    public int getTotalServedToday() {
        return totalServedToday.get();
    }

    /**
     * Resets the park-wide visit total (used when starting a fresh concurrent demonstration).
     */
    public void resetTotalServedToday() {
        totalServedToday.set(0);
    }

    /**
     * @return all registered attractions as a collection for reporting and backup
     */
    public Collection<Attraction> allAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * Prints a summary line for every registered attraction.
     */
    public void printAttractionSummary() {
        System.out.println("[Park] Attraction summary (" + attractions.size() + " registered):");
        if (attractions.isEmpty()) {
            System.out.println("  (no attractions)");
            return;
        }
        for (Attraction attraction : attractions.values()) {
            System.out.println("  - " + attraction + " | visits served: "
                    + seatsServedFor(attraction));
        }
    }
}
