import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Program entry point and scripted demonstration for Assessment 2. The class creates the park's
 * people, attractions, facilities and manager, then drives each requirement in eight labelled
 * sections that match Parts 1-8 of the brief. Every state-changing operation prints a clear log
 * message, so the running system can be followed from the console output.
 *
 * <p>After the scripted demonstration, a small console menu gives an interactive way to enter new
 * visitors, inspect lines and histories, run cycles, and save or load the park.</p>
 *
 * @author zliu69
 * @version 1.0 (2026-12-03)
 */
public class AssignmentTwo {

    /** Width of the console rule used to separate report sections. */
    private static final int RULE_WIDTH = 78;

    /** File used for the demonstration backup and restore. */
    private static final String BACKUP_FILE = "park-backup.txt";

    /** File used to demonstrate graceful handling of a corrupted backup. */
    private static final String CORRUPT_FILE = "corrupted-backup.txt";

    /** Private constructor: the class only holds demonstration helpers and is never created. */
    private AssignmentTwo() {
    }

    /**
     * Runs the whole demonstration.
     *
     * @param args command-line arguments; not used by this simulation
     */
    public static void main(String[] args) {
        printRule('=');
        System.out.println("PROG2004 Object Oriented Programming - Assessment 2");
        System.out.println("Theme Park Attraction and Visitor Management System - demonstration");
        printRule('=');

        demonstratePart1();
        demonstratePart2();
        demonstratePart3();
        demonstratePart4();
        demonstratePart5();
        demonstratePart6();
        demonstratePart7();
        demonstratePart8();

        runInteractiveMenu();

        System.out.println();
        printRule('=');
        System.out.println("Demonstration finished.");
        printRule('=');
    }

    // ---- Part 1: staff and visitors ----------------------------------------

    /** Creates people, prints their details and shows visitors ordered by age. */
    private static void demonstratePart1() {
        printHeading("PART 1 - MODELLING THE PARK'S PEOPLE");

        Staff nora = new Staff("7001", "Nora Reed", 34, "Operator");
        Staff owen = new Staff("7002", "Owen Hall", 41, "Inspector");
        System.out.println("Staff members:");
        System.out.println("  " + nora);
        System.out.println("  " + owen);

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(new Visitor("101", "Amy", 12, "Child"));
        visitors.add(new Visitor("102", "Ben", 30));
        visitors.add(new Visitor("103", "Cara", 8, "Child"));
        visitors.add(new Visitor("104", "David", 65, "Senior"));

        System.out.println("\nVisitors (insertion order):");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        List<Visitor> byAge = new ArrayList<>(visitors);
        Collections.sort(byAge);
        System.out.println("\nVisitors ordered by age (natural ordering):");
        for (Visitor visitor : byAge) {
            System.out.println("  " + visitor);
        }
    }

    // ---- Part 2: attractions and inspectable items --------------------------

    /** Creates a ride, a show and a toilet; assigns/removes an operator; inspects ride and toilet. */
    private static void demonstratePart2() {
        printHeading("PART 2 - MODELLING THE PARK'S ATTRACTIONS");

        Ride coaster = new Ride("R1", "Thunder Coaster", 3);
        Show revue = new Show("S1", "Lakeside Revue", 4);
        Toilet blockToilet = new Toilet("T1", "Block A Toilet");

        System.out.println("Created attractions and facility:");
        System.out.println("  " + coaster);
        System.out.println("  " + revue);
        System.out.println("  " + blockToilet);

        Staff nora = new Staff("7001", "Nora Reed", 34, "Operator");
        coaster.assignOperator(nora);
        coaster.removeOperator();

        Staff inspector = new Staff("7003", "Ivy Chen", 38, "Inspector");
        System.out.println("\nInspecting a ride:");
        inspector.performInspection(coaster);
        System.out.println("\nInspecting a toilet:");
        inspector.performInspection(blockToilet);
    }

    // ---- Part 3: the waiting line -----------------------------------------

    /** Adds visitors to a line, displays it, serves the next visitor and displays it again. */
    private static void demonstratePart3() {
        printHeading("PART 3 - THE WAITING LINE");

        Ride queueRide = new Ride("R3", "Queue Demo Ride", 2);
        List<Visitor> visitors = new ArrayList<>();
        visitors.add(new Visitor("101", "Amy", 12, "Child"));
        visitors.add(new Visitor("102", "Ben", 30));
        visitors.add(new Visitor("103", "Cara", 8, "Child"));
        visitors.add(new Visitor("104", "David", 65, "Senior"));

        for (Visitor visitor : visitors) {
            queueRide.joinLine(visitor);
        }
        queueRide.displayWaitingLine();

        System.out.println("\nServing the next visitor:");
        queueRide.serveNext();
        queueRide.displayWaitingLine();
    }

    // ---- Part 4: the visit history ----------------------------------------

    /** Records served visitors, checks membership, reports count and shows both orderings. */
    private static void demonstratePart4() {
        printHeading("PART 4 - THE VISIT HISTORY");

        Ride historyRide = new Ride("R4", "History Demo Ride", 2);
        Visitor ben = new Visitor("102", "Ben", 30);
        Visitor david = new Visitor("104", "David", 65, "Senior");
        Visitor amy = new Visitor("101", "Amy", 12, "Child");
        Visitor cara = new Visitor("103", "Cara", 8, "Child");

        historyRide.recordServed(ben);
        historyRide.recordServed(david);
        historyRide.recordServed(amy);
        historyRide.recordServed(ben); // repeat visit appears again in the history

        System.out.println("Has Ben been served? " + historyRide.hasServed(ben));
        System.out.println("Has Cara been served? " + historyRide.hasServed(cara));
        System.out.println("Total recorded visits: " + historyRide.servedCount());

        historyRide.displayHistory();
        historyRide.displayHistoryByAge();
        historyRide.displayHistoryByNameThenTicket();
    }

    // ---- Part 5: operating an attraction -----------------------------------

    /** Runs cycles for a ride and a show, including refusal cases and an empty-house performance. */
    private static void demonstratePart5() {
        printHeading("PART 5 - OPERATING AN ATTRACTION");

        Staff nora = new Staff("7001", "Nora Reed", 34, "Operator");
        Staff owen = new Staff("7002", "Owen Hall", 41, "Operator");

        Ride cycleRide = new Ride("R5", "Cycle Ride", 2);
        Show cycleShow = new Show("S5", "Cycle Show", 3);
        cycleRide.assignOperator(nora);
        cycleShow.assignOperator(owen);

        cycleRide.joinLine(new Visitor("101", "Amy", 12, "Child"));
        cycleRide.joinLine(new Visitor("102", "Ben", 30));
        cycleRide.joinLine(new Visitor("103", "Cara", 8, "Child"));

        System.out.println("\nBefore any cycle:");
        cycleRide.displayWaitingLine();
        cycleRide.displayHistory();
        System.out.println("Ride cycles run: " + cycleRide.getCycleCount()
                + " | Show cycles run: " + cycleShow.getCycleCount());

        System.out.println("\nRunning one cycle on each:");
        cycleRide.runCycle();
        cycleShow.runCycle();

        System.out.println("\nAfter the cycles:");
        cycleRide.displayWaitingLine();
        cycleRide.displayHistory();
        System.out.println("Ride cycles run: " + cycleRide.getCycleCount()
                + " | Show cycles run: " + cycleShow.getCycleCount());

        System.out.println("\nRefusal case - ride with no operator:");
        Ride noOperatorRide = new Ride("R6", "No Operator Ride", 2);
        noOperatorRide.joinLine(new Visitor("104", "David", 65, "Senior"));
        noOperatorRide.runCycle();

        System.out.println("\nRefusal case - ride closed for inspection:");
        Ride closedRide = new Ride("R7", "Closed Ride", 2);
        closedRide.assignOperator(nora);
        closedRide.joinLine(new Visitor("104", "David", 65, "Senior"));
        closedRide.closeForInspection();
        closedRide.runCycle();
        closedRide.reopenAfterInspection();
    }

    // ---- Part 6: managing the whole park -----------------------------------

    /** Registers attractions, looks one up by ID, reports per-attraction visits and distinct visitors. */
    private static void demonstratePart6() {
        printHeading("PART 6 - MANAGING THE PARK");

        ThemePark park = new ThemePark();
        Ride parkRide = new Ride("R8", "Park Coaster", 2);
        Show parkShow = new Show("S8", "Park Stage", 3);
        park.registerAttraction(parkRide);
        park.registerAttraction(parkShow);

        Attraction found = park.findAttractionById("S8");
        System.out.println("\nLooked up attraction by ID S8: "
                + (found == null ? "not found" : found.getName()));

        Visitor repeat = new Visitor("201", "Ella", 22);
        Visitor felix = new Visitor("202", "Felix", 35);
        parkRide.joinLine(repeat);
        parkShow.joinLine(repeat);
        parkRide.recordServed(repeat);
        parkShow.recordServed(repeat);
        parkRide.recordServed(felix);
        // Report the served visits to the park so the distinct-visitor set and total stay current.
        park.recordServedBatch(List.of(repeat, repeat, felix));

        park.printAttractionSummary();
        System.out.println("Distinct visitors admitted across the park: "
                + park.distinctVisitorCount());
    }

    // ---- Part 7: backup and restore ---------------------------------------

    /** Saves a populated park, restores it into a fresh park, and tests missing/corrupted files. */
    private static void demonstratePart7() {
        printHeading("PART 7 - BACKING UP AND RESTORING THE PARK");

        ThemePark original = new ThemePark();
        Ride backupRide = new Ride("R9", "Backup Coaster", 2);
        Show backupShow = new Show("S9", "Backup Show", 3);
        backupRide.assignOperator(new Staff("7001", "Nora Reed", 34, "Operator"));
        backupShow.assignOperator(new Staff("7002", "Owen Hall", 41, "Operator"));
        backupRide.joinLine(new Visitor("301", "Grace", 19, "Adult"));
        backupRide.joinLine(new Visitor("302", "Henry", 27, "Adult"));
        backupRide.recordServed(new Visitor("303", "Iris", 44, "Adult"));
        backupShow.recordServed(new Visitor("304", "Jack", 9, "Child"));
        original.registerAttraction(backupRide);
        original.registerAttraction(backupShow);

        ParkStore store = new ParkStore();
        System.out.println("\nSaving the original park:");
        store.save(original, BACKUP_FILE);

        System.out.println("\nRestoring into a fresh park:");
        ThemePark restored = store.load(BACKUP_FILE);
        restored.printAttractionSummary();
        for (Attraction attraction : restored.allAttractions()) {
            System.out.println("  " + attraction.getName() + " -> waiting "
                    + attraction.getWaitingLineCopy().size() + ", served "
                    + attraction.getServedHistoryCopy().size());
        }

        System.out.println("\nMissing file case:");
        store.load("no-such-backup.txt");

        writeCorruptedFile();
        System.out.println("\nCorrupted file case:");
        store.load(CORRUPT_FILE);
    }

    /** Writes a small file containing malformed records for the corruption test. */
    private static void writeCorruptedFile() {
        StringBuilder builder = new StringBuilder();
        builder.append("ATTR|RIDE|BAD|Broken Ride|not-a-number|1|7001|Nora|34|Operator\n");
        builder.append("this line has no record type at all\n");
        builder.append("QUEUE|XX|401|Lost Visitor|twelve|Adult\n");
        try (java.io.FileWriter writer = new java.io.FileWriter(CORRUPT_FILE)) {
            writer.write(builder.toString());
        } catch (IOException e) {
            System.out.println("[Backup] Could not prepare the corrupted test file: " + e.getMessage());
        }
    }

    // ---- Part 8: running attractions concurrently --------------------------

    /** Runs a ride and a show at the same time on a thread pool, then reports the shared total. */
    private static void demonstratePart8() {
        printHeading("PART 8 - RUNNING THE PARK CONCURRENTLY");

        ThemePark park = new ThemePark();
        Ride concurrentRide = new Ride("R10", "Concurrent Coaster", 2);
        Show concurrentShow = new Show("S10", "Concurrent Stage", 3);
        concurrentRide.assignOperator(new Staff("7001", "Nora Reed", 34, "Operator"));
        concurrentShow.assignOperator(new Staff("7002", "Owen Hall", 41, "Operator"));

        for (int i = 1; i <= 6; i++) {
            concurrentRide.joinLine(new Visitor("40" + i, "Guest " + i, 20 + i));
        }
        concurrentShow.joinLine(new Visitor("410", "Guest 10", 33, "Adult"));

        park.registerAttraction(concurrentRide);
        park.registerAttraction(concurrentShow);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            pool.submit(new AttractionCycleTask(concurrentRide, park, 3));
            pool.submit(new AttractionCycleTask(concurrentShow, park, 3));
            pool.shutdown();
            boolean finished = pool.awaitTermination(10, TimeUnit.SECONDS);
            if (!finished) {
                System.out.println("[Concurrency] Some tasks did not finish in time.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Concurrency] Wait was interrupted: " + e.getMessage());
        }

        System.out.println("\nPark-wide total of visitor visits served: " + park.getTotalServedToday());
        System.out.println("Distinct visitors admitted: " + park.distinctVisitorCount());
    }

    // ---- Interactive console menu -----------------------------------------

    /**
     * Runs a small interactive menu over a fresh park. The menu can enter new visitors, view lines
     * and histories, run a cycle, and save or load the park, so newly entered data works alongside
     * whatever was restored from storage.
     */
    private static void runInteractiveMenu() {
        printHeading("INTERACTIVE MENU");
        System.out.println("You can now drive a small park from the console.");

        ThemePark menuPark = new ThemePark();
        Ride menuRide = new Ride("M1", "Menu Coaster", 2);
        Show menuShow = new Show("M2", "Menu Stage", 3);
        menuRide.assignOperator(new Staff("7001", "Nora Reed", 34, "Operator"));
        menuShow.assignOperator(new Staff("7002", "Owen Hall", 41, "Operator"));
        menuPark.registerAttraction(menuRide);
        menuPark.registerAttraction(menuShow);

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenuOptions();
                int choice = readMenuChoice(scanner);
                switch (choice) {
                    case 1 -> menuAddVisitor(scanner, menuPark);
                    case 2 -> menuViewLine(scanner, menuPark);
                    case 3 -> menuViewHistory(scanner, menuPark);
                    case 4 -> menuRunCycle(scanner, menuPark);
                    case 5 -> new ParkStore().save(menuPark, BACKUP_FILE);
                    case 6 -> {
                        ThemePark loaded = new ParkStore().load(BACKUP_FILE);
                        loaded.printAttractionSummary();
                    }
                    case 7 -> running = false;
                    default -> System.out.println("Please choose a number between 1 and 7.");
                }
            }
        }
        System.out.println("Interactive menu closed.");
    }

    /** Prints the interactive menu options. */
    private static void printMenuOptions() {
        System.out.println();
        System.out.println("1. Add a new visitor to an attraction");
        System.out.println("2. View the waiting line of an attraction");
        System.out.println("3. View the served history of an attraction");
        System.out.println("4. Run one cycle on an attraction");
        System.out.println("5. Save the park to the backup file");
        System.out.println("6. Load the park from the backup file");
        System.out.println("7. Exit the menu");
        System.out.print("Enter your choice: ");
    }

    /** Reads the menu choice defensively, returning -1 on bad input. */
    private static int readMenuChoice(Scanner scanner) {
        String input = scanner.hasNextLine() ? scanner.nextLine() : "";
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Prompts for visitor details and joins the visitor to the chosen attraction. */
    private static void menuAddVisitor(Scanner scanner, ThemePark park) {
        System.out.print("Visitor ID (digits only): ");
        String id = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        System.out.print("Visitor name: ");
        String name = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        System.out.print("Visitor age: ");
        int age = readIntLine(scanner);
        System.out.print("Ticket type (Adult/Child/Senior, default Adult): ");
        String ticket = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        System.out.print("Attraction ID (M1 or M2): ");
        String attractionId = scanner.hasNextLine() ? scanner.nextLine().trim() : "";

        Attraction attraction = park.findAttractionById(attractionId);
        if (attraction == null) {
            System.out.println("No attraction with ID " + attractionId + ".");
            return;
        }
        try {
            Visitor visitor = ticket.isEmpty()
                    ? new Visitor(id, name, age)
                    : new Visitor(id, name, age, ticket);
            attraction.joinLine(visitor);
        } catch (IllegalArgumentException e) {
            System.out.println("Visitor not added: " + e.getMessage());
        }
    }

    /** Reads an integer from one scanner line, returning 0 on bad input. */
    private static int readIntLine(Scanner scanner) {
        String input = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Asks for an attraction ID and prints its waiting line. */
    private static void menuViewLine(Scanner scanner, ThemePark park) {
        Attraction attraction = askAttraction(scanner, park);
        if (attraction != null) {
            attraction.displayWaitingLine();
        }
    }

    /** Asks for an attraction ID and prints its served history. */
    private static void menuViewHistory(Scanner scanner, ThemePark park) {
        Attraction attraction = askAttraction(scanner, park);
        if (attraction != null) {
            attraction.displayHistory();
        }
    }

    /** Asks for an attraction ID and runs one cycle on it. */
    private static void menuRunCycle(Scanner scanner, ThemePark park) {
        Attraction attraction = askAttraction(scanner, park);
        if (attraction != null) {
            attraction.runCycle();
        }
    }

    /** Looks up an attraction by ID entered at the console. */
    private static Attraction askAttraction(Scanner scanner, ThemePark park) {
        System.out.print("Attraction ID: ");
        String id = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        Attraction attraction = park.findAttractionById(id);
        if (attraction == null) {
            System.out.println("No attraction with ID " + id + ".");
        }
        return attraction;
    }

    // ---- Shared report helpers --------------------------------------------

    /** Prints a section heading. */
    private static void printHeading(String title) {
        System.out.println();
        printRule('-');
        System.out.println(title);
        printRule('-');
    }

    /** Prints a horizontal rule of the given character. */
    private static void printRule(char character) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < RULE_WIDTH; i++) {
            builder.append(character);
        }
        System.out.println(builder);
    }
}
