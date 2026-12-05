/**
 * A visitor admitted to the park. Adds a ticket type to the shared person details, and knows how
 * to order visitors by age (the natural ordering the brief asks for) as well as by name and
 * ticket type through a separate comparator.
 *
 * <p>Equality follows {@link Person}: the digits-only ID identifies the visitor, so the same
 * visitor arriving twice still counts as one person in the park-wide distinct total.</p>
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket type for an adult guest. */
    public static final String ADULT = "Adult";

    /** Ticket type for a child guest. */
    public static final String CHILD = "Child";

    /** Ticket type for a senior guest. */
    public static final String SENIOR = "Senior";

    /** Comparator that orders by name first, then by ticket type, with ID as the final tie-break. */
    public static final java.util.Comparator<Visitor> BY_NAME_THEN_TICKET =
            java.util.Comparator.comparing(Visitor::getName)
                    .thenComparing(Visitor::getTicketType)
                    .thenComparing(Visitor::getId);

    /** One of {@link #ADULT}, {@link #CHILD} or {@link #SENIOR}. */
    private String ticketType;

    /**
     * Full constructor.
     *
     * @param id         digits-only visitor ID
     * @param name       visitor's full name
     * @param age        visitor's age in years
     * @param ticketType one of Adult, Child or Senior
     * @throws IllegalArgumentException if the ticket type is not recognised
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = validateTicketType(ticketType);
    }

    /**
     * Convenience constructor that defaults the ticket type to adult.
     *
     * @param id   digits-only visitor ID
     * @param name visitor's full name
     * @param age  visitor's age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, ADULT);
    }

    /** Keeps the ticket type within the closed set the park sells. */
    private static String validateTicketType(String ticketType) {
        if (ticketType == null) {
            throw new IllegalArgumentException("Ticket type cannot be null.");
        }
        String trimmed = ticketType.trim();
        if (ADULT.equalsIgnoreCase(trimmed) || CHILD.equalsIgnoreCase(trimmed)
                || SENIOR.equalsIgnoreCase(trimmed)) {
            return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1).toLowerCase();
        }
        throw new IllegalArgumentException(
                "Ticket type must be Adult, Child or Senior, but was: \"" + ticketType + "\"");
    }

    /**
     * @return the ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Updates the visitor's editable details (name, age and ticket type) after validation.
     * The ID stays unchanged because it is the identity key.
     *
     * @param name       the new full name
     * @param age        the new age in years
     * @param ticketType the new ticket type (Adult/Child/Senior)
     * @throws IllegalArgumentException if any value fails validation
     */
    public void updateDetails(String name, int age, String ticketType) {
        setName(name);
        setAge(age);
        this.ticketType = validateTicketType(ticketType);
    }

    /**
     * Natural ordering: younger visitors first; for the same age, by name and then ID so the
     * ordering is stable and total.
     *
     * @param other the visitor to compare against
     * @return a negative, zero or positive value as this visitor is younger than, the same age as,
     *         or older than the other
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(this.getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        int byName = this.getName().compareTo(other.getName());
        if (byName != 0) {
            return byName;
        }
        return this.getId().compareTo(other.getId());
    }

    @Override
    public String toString() {
        return super.toString() + " | " + ticketType + " ticket";
    }
}
