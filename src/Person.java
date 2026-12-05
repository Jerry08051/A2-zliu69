/**
 * The common abstraction for every person recorded by the park: a staff member or a visitor.
 * Holds only the facts that every person shares - a digits-only ID, a name and an age - and
 * validates them once, so subclasses do not repeat the same checks.
 *
 * <p>The ID is the identity key: two person objects with the same ID refer to the same person,
 * which the park relies on when it removes duplicate visitors from its day total.</p>
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public abstract class Person {

    /** Smallest believable age accepted by the park. */
    private static final int MIN_AGE = 0;

    /** Oldest believable age accepted by the park. */
    private static final int MAX_AGE = 120;

    /** Digits-only identifier, for example {@code "10042"}. */
    private final String id;

    /** Full name, trimmed of surrounding whitespace. */
    private String name;

    /** Age in whole years. */
    private int age;

    /**
     * Shared constructor used by every subclass.
     *
     * @param id   the digits-only identifier
     * @param name the person's full name
     * @param age  the person's age in years
     * @throws IllegalArgumentException if the ID is not digits-only, the name is blank,
     *                                  or the age is outside the accepted range
     */
    protected Person(String id, String name, int age) {
        this.id = validateId(id);
        this.name = validateName(name);
        this.age = validateAge(age);
    }

    /** Rejects null, blank and any non-digit character in the ID. */
    private static String validateId(String id) {
        if (id == null) {
            throw new IllegalArgumentException("Person ID cannot be null.");
        }
        String trimmed = id.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Person ID cannot be blank.");
        }
        for (int i = 0; i < trimmed.length(); i++) {
            if (!Character.isDigit(trimmed.charAt(i))) {
                throw new IllegalArgumentException(
                        "Person ID must contain digits only, but was: \"" + trimmed + "\"");
            }
        }
        return trimmed;
    }

    /** Rejects a null or blank name. */
    private static String validateName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Person name cannot be null.");
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Person name cannot be blank.");
        }
        return trimmed;
    }

    /** Keeps the age inside a believable range. */
    private static int validateAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Age must be between " + MIN_AGE + " and " + MAX_AGE + ", but was: " + age);
        }
        return age;
    }

    /**
     * @return the digits-only identifier
     */
    public String getId() {
        return id;
    }

    /**
     * @return the full name
     */
    public String getName() {
        return name;
    }

    /**
     * @return the age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Updates the name after validation; available to subclasses that expose an edit operation.
     *
     * @param name the new full name
     * @throws IllegalArgumentException if the name is blank
     */
    protected void setName(String name) {
        this.name = validateName(name);
    }

    /**
     * Updates the age after validation; available to subclasses that expose an edit operation.
     *
     * @param age the new age in years
     * @throws IllegalArgumentException if the age is outside the accepted range
     */
    protected void setAge(int age) {
        this.age = validateAge(age);
    }

    /**
     * Two people are the same person when their IDs match.
     *
     * @param other the object to compare with
     * @return {@code true} if both objects are {@code Person}s with the same ID
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Person)) {
            return false;
        }
        Person that = (Person) other;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /**
     * @return the person's basic details: ID, name and age
     */
    @Override
    public String toString() {
        return "ID " + id + " | " + name + " | age " + age;
    }
}
