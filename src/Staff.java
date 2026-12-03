/**
 * A member of park staff who operates an attraction or carries out a safety inspection.
 * Adds a job role to the shared person details and knows how to inspect anything that
 * implements {@link Inspectable} - a ride today, a toilet or another facility tomorrow -
 * through one shared contract rather than a type-specific method.
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public class Staff extends Person {

    /** Default role when none is supplied. */
    public static final String DEFAULT_ROLE = "Operator";

    /** Job role, for example Operator or Inspector. */
    private final String role;

    /**
     * Full constructor.
     *
     * @param id   digits-only staff ID
     * @param name staff member's full name
     * @param age  staff member's age in years
     * @param role job role
     * @throws IllegalArgumentException if the role is blank
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        this.role = validateRole(role);
    }

    /**
     * Convenience constructor that defaults the role to operator.
     *
     * @param id   digits-only staff ID
     * @param name staff member's full name
     * @param age  staff member's age in years
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, DEFAULT_ROLE);
    }

    /** Rejects a blank role. */
    private static String validateRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff role cannot be blank.");
        }
        return role.trim();
    }

    /**
     * @return the job role
     */
    public String getRole() {
        return role;
    }

    /**
     * Carries out a safety inspection on an inspectable item: the item is closed first so it
     * cannot be used during the inspection, the result is recorded, and the item is reopened
     * afterwards. The same method works for a ride and a toilet because both honour the contract.
     *
     * @param item the ride, toilet or other facility to inspect
     */
    public void performInspection(Inspectable item) {
        if (item == null) {
            System.out.println("[Inspection] No item was supplied, so nothing was inspected.");
            return;
        }
        System.out.println("[Inspection] " + role + " " + getName()
                + " (staff " + getId() + ") begins inspecting " + item.getInspectionReport() + ".");
        item.closeForInspection();
        String result = "Passed inspection by " + getName() + " (staff " + getId() + ") on the day.";
        item.recordInspectionResult(result);
        item.reopenAfterInspection();
        System.out.println("[Inspection] Inspection finished; result recorded and item reopened.");
    }

    @Override
    public String toString() {
        return super.toString() + " | " + role;
    }
}
