# A2-zliu69 - Theme Park Attraction and Visitor Management System

PROG2004 Object Oriented Programming - Assessment 2 (zliu69)

A Java model of a theme park's attractions and visitors. There is no graphical interface: the
project is the object model plus an interactive console flow in `AssignmentTwo.main`. A top-level
main menu lets the viewer choose which of the Part 1-8 demonstrations to run; a free-playground
menu then lets the user enter new visitors, inspect lines and histories, run cycles, remove or
edit a waiting visitor by ID, and save/load the park. Every change is printed to the console.

---

## 1. How to compile and run

All source files are in `src/` and use the default package.

```bash
# from the project root
javac -d out src/*.java
java -cp out AssignmentTwo
```

In VS Code, open the folder and run `AssignmentTwo` with the Java extension. The `out/` folder
and run-time `.txt` backups are listed in `.gitignore`.

---

## 2. Class model

```
Person (abstract)
│   id, name, age; validation; equals/hashCode on id; toString()
├── Staff                        role; performInspection(Inspectable)
└── Visitor implements Comparable<Visitor>
        ticketType; compareTo by age; BY_NAME_THEN_TICKET comparator

Inspectable (interface)
│   closeForInspection / recordInspectionResult / reopenAfterInspection /
│   isClosed / getInspectionReport
├── Ride  extends Attraction implements Inspectable
└── Toilet (facility, not an attraction)

InspectionStatus (enum)           OPEN / CLOSED_FOR_INSPECTION / INSPECTED
InspectionState (package-private) shared inspection status, result and logs

Attraction (abstract)
│   id, name, batchSize, operator, waitingLine (Queue), servedHistory (List), cycleCount
│   operator assign/remove; queue/history ops; find/remove waiting visitor by ID; final runCycle()
│   abstract: canRunCycle(), refusalReason(), getTypeLabel()
├── Ride                          runs only with operator + visitor waiting + not closed
└── Show                          runs with an operator even to an empty house

ThemePark
│   Map<id, Attraction>; Map<id, Toilet> facilities; Set<Visitor> distinct visitors;
│   AtomicInteger total served today
│   register / remove / find attraction by id; register / find facility; seats served
│   per attraction; distinct visitor count

ParkStore                         save to / load from a pipe-delimited text file;
                                  ATTR / FACILITY / QUEUE / HIST records;
                                  missing file and malformed lines handled gracefully

AttractionCycleTask implements Runnable
                                  runs a fixed number of cycles for one attraction
AssignmentTwo                     entry point, main menu dispatching eight demonstrations,
                                  free-playground menu for entering/removing/editing visitors and save/load
```

Collaboration: `ThemePark` owns the attractions and the distinct-visitor set; each `Attraction`
owns its waiting queue and history; `Staff` inspects any `Inspectable`; `ParkStore` reconstructs
people and attractions from file; `AttractionCycleTask` reports served visitors back to the park.

---

## 3. Design decisions by part

| Part | Decision | Why |
|---|---|---|
| 1 People | Abstract `Person` holds ID/name/age once; `Visitor` implements `Comparable`; equality by ID | Shared rules written once; age ordering is the visitor's natural order; ID identifies the same person for de-duplication |
| 2 Attractions | Abstract `Attraction` extracts shared state; `Inspectable` interface crosses unrelated types | No generic attraction can be created; a ride and a toilet share an inspection contract without sharing a parent |
| 3 Waiting line | `LinkedList` as `Queue<Visitor>` | Strict FIFO, no fixed cap; head/tail operations match the queue semantics |
| 4 History | `ArrayList<Visitor>`; natural order by age plus a name+ticket comparator | Repeated visits are kept; insertion order preserved; two independent orderings are supported |
| 5 Operating | `runCycle()` template in the parent; each subclass supplies `canRunCycle()` | Shared serving machinery lives once; the run rule differs per attraction |
| 6 Park | `HashMap` by ID; `HashSet` for distinct visitors | O(1) lookup by identifier; uniqueness enforced through visitor equality |
| 7 Backup | Single pipe-delimited text file; ATTR/FACILITY/QUEUE/HIST records; try-with-resources; per-line skip on error | Attractions, queues, history and toilet facilities are all restored; resources always closed; one bad line does not lose the rest of the park |
| 8 Concurrency | Thread pool; `synchronized` per-attraction `runCycle()`; thread-safe distinct-visitor set; `AtomicInteger` park total; `awaitTermination` | Attractions run in parallel; one attraction's line/history/cycle count cannot be updated by two threads at once; the shared count cannot lose an update; the main thread waits for all tasks |

---

## 4. The four pillars in the code

| Pillar | Where | Why |
|---|---|---|
| Encapsulation | Fields are `private final`; validation in constructors; collections handed out as copies | An object cannot be put into an invalid state, and internal records cannot be mutated from outside |
| Inheritance | `Person -> Staff/Visitor`; `Attraction -> Ride/Show` | Common data and behaviour are written once; subclasses add only what differs |
| Abstraction | Abstract `Person`/`Attraction`; `Inspectable` interface | Callers ask meaningful questions instead of inspecting concrete types; incomplete types cannot be instantiated |
| Polymorphism | One `Attraction` collection holds rides and shows; `canRunCycle()`/`toString()` differ per type; `performInspection` accepts any `Inspectable` | Mixed types are processed through a common interface; new attractions or facilities fit without changing callers |

---

## 5. Repository and submission contents

- `src/` - fourteen source files, default package, command-line compilable with no IDE-only setup;
- `README.md` - this document;
- `.gitignore` and `.vscode/settings.json` - build settings.

The GitHub repository link, WakaTime report, short video link and GenAI declaration are submitted
separately on MySCU, as listed in the assessment brief.
