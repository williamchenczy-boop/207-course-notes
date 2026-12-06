# Written course-note exercises

These worked answers were drafted with OpenAI Codex for review. They cover the written exercises that accompany the Java modules. The diagrams have separate PlantUML files. The prose and Java sketch below are self-check material outside the Maven test suite.

## Chapter 3 · Reading a class diagram

[Section 3.8, question 1](../03-relationships-between-classes.md#exercises) asks which Java declarations the account diagram specifies. A solid triangle points to the superclass. A dashed triangle points to the interface that the class implements.

```java
abstract class Account {
    protected double balance;

    public Account(double balance) {
        this.balance = balance;
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public abstract boolean withdraw(double amount);
}

interface InterestBearing {
    void addInterest();
}

class ChequingAccount extends Account {
    private double overdraftLimit;

    public ChequingAccount(double balance) {
        super(balance);
    }

    @Override
    public boolean withdraw(double amount) {
        throw new UnsupportedOperationException();
    }
}

class SavingsAccount extends Account implements InterestBearing {
    private double rate;

    public SavingsAccount(double balance) {
        super(balance);
    }

    @Override
    public boolean withdraw(double amount) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addInterest() {
        throw new UnsupportedOperationException();
    }
}
```

Each concrete subclass calls the available parent constructor. The throwing method bodies keep the declaration sketch compilable without inventing withdrawal or interest rules. The notes also provide a reference answer. For the reverse task in question 2, see the [vehicle class diagram](../plantuml/exercises/vehicles-uml-starter.puml).

## Chapter 8 · Modelling a library and a booking system

### 1. Nouns, verbs and class choices

The [library class diagram](../plantuml/exercises/library-uml-starter.puml) models the specification in [the chapter’s library exercise](../08-program-specification.md#question-2-scenario-walk-through). The words in the specification suggest objects, information those objects store, and actions.

| Candidate nouns | Design decision |
| --- | --- |
| Library, member, librarian | Keep three classes. `Library` coordinates circulation. A `Member` can owe a fee. A `Librarian` can authorize a waiver. No common identifier or login rule for both roles is specified. |
| Item, book, DVD, reference-only item | `Item` holds the shared title and catalogue number. Three subclasses distinguish the kinds of item. Only `Book` and `DVD` implement `Borrowable`. |
| Loan, hold | Keep both classes. A loan associates a borrower and an item with a due date. A hold records who is waiting for which item. It can exist while someone else still has the loan. |
| Title, catalogue number, member number, late fee | Store values. The catalogue number identifies an item, the member number identifies a member, and the fee is an amount the member owes. |
| Catalogue, weeks, loan period | The catalogue is the library's collection of items. Weeks measure a duration. The two lending classes supply a loan period of 21 or 7 days. |

| Responsibility from the verbs | Owner and collaborators |
| --- | --- |
| Log in and find an item | `Library.logIn` identifies the registered member by number. `Library.findItem` looks up the item's unique catalogue number. |
| Borrow an item | `Library.borrow` asks the `Borrowable` for its loan period, computes the due date and records the active `Loan`. A reference-only item cannot be passed to this operation. |
| Place a hold | `Library.placeHold` checks for an active loan, then records a `Hold` linking the member to the item. |
| Add to the catalogue or waive a fee | `Librarian.addItem` delegates catalogue insertion to `Library.addItem`. `Librarian.waiveLateFee` calls `Member.clearLateFee` on the member who owes the fee. |

Inheritance shares item identity and title. The interface distinguishes items eligible for lending. Another reasonable design would use one lending class with a loan-period field. That would avoid adding a subclass when a new format differs only in its lending period.

### 2. A member places a hold

1. The member gives their number. `Library.logIn` looks up the corresponding `Member`.
2. The member selects an item. `Library.findItem` retrieves it by catalogue number. Here it is a borrowable book that someone else has checked out.
3. `Library.placeHold(member, item)` calls `Library.isOnLoan(item)`. The library finds the active `Loan` for that item. Without one, the request would end with no hold.
4. The library creates a `Hold` for that member and item and adds it to its pending holds. The original loan remains active, with its borrower and due date unchanged.

**Who knows whether the book is on loan?** In this design the library can answer from its active loans, which also makes a library-wide loan report straightforward. An alternative is for each lending item to hold a reference to its current loan. That makes checking a single item direct, but a library-wide report then needs to inspect the items or maintain an additional index. Storing an independent boolean in both places would introduce two values that could disagree.

### 3. Reserve a study room

| Use-case element | Description |
| --- | --- |
| Primary actor and goal | A student reserves a particular study room for a chosen time. |
| Preconditions | The student is signed in and has selected a room, date and time. Availability can still change. |
| Trigger | The student requests the reservation. |
| Success outcome | The student has one confirmed reservation for that room and time and sees its confirmation. No overlapping reservation was accepted. |

**Main success scenario**

1. The student submits the request for the selected room and time.
2. The system accepts the reservation only if the room is still available for the whole period and records it for the student. If two requests compete for the same period, at most one can succeed.
3. The system displays confirmation identifying the room, date and time.

**Extensions**

- **2a. Another student has just reserved the room.** The system explains that the chosen time is unavailable. It leaves the other reservation intact and creates none for the requesting student.
- **2b. The system cannot save the reservation.** It reports that the reservation was unsuccessful and invites the student to retry. No reservation is recorded and no confirmation is shown.

## Chapter 9 · Applying SOLID

[Section 9.3](../09-design-principles.md#93-exercise-examples-of-solid-in-java) asks how Java features can help implement design principles. A language feature creates an opportunity. The class design still determines whether the principle holds.

| Java feature | Example and limit |
| --- | --- |
| Parent constructor | A subclass calls the parent constructor, which can initialize shared state and establish base-class invariants. Liskov substitution also requires the subclass's behaviour to preserve the promises made by the base type. |
| Generics | A sorting routine bounded by a comparison contract can accept a newly written comparable type without editing the routine. This illustrates the open/closed principle. |
| Private fields | If a class hides its collection, it can change how it stores entries while keeping its public operations stable. Encapsulation limits the effect on clients. It does not by itself give the class a single responsibility. |
| Interface reference | A manager that accepts `IWorker` can ask any implementation to work. This illustrates dependency inversion if the high-level code owns or uses the abstraction and the low-level workers implement it. |

In [section 9.4](../09-design-principles.md#which-principle-is-violated), the report class has three reasons to change. A content requirement, a file-format change and an email delivery change should be handled separately. Keep report generation in `Report`, move file output to a writer and move email delivery to a sender. This is an application of the single responsibility principle. The chapter includes a reference answer.

## Chapter 12 · Deriving design patterns

The [section 12.1.2 reflection](../12-design-patterns.md#1212-an-analogy-mathematical-axioms-and-theorems) asks how design principles motivate each pattern. These are possible explanations.

| Pattern | From a design problem to the pattern |
| --- | --- |
| Factory | Repeated constructor-selection code gives many clients the same reason to change. A simple factory places that decision in one place. If clients also need interchangeable creators, accept a factory abstraction and supply a concrete factory at setup time. |
| Builder | Combining options, assembling a product and using it are different responsibilities. Let a builder collect the options and perform construction, so clients can work with the finished product. |
| Strategy | Directions vary by mode of transport. Give each algorithm the same interface and pass one to the navigator. Adding a new mode leaves the navigator unchanged, illustrating open/closed design. |
| Observer | A model should be able to announce changes without knowing every concrete view. Notify registered observers through a small interface. A new view can subscribe without changing the model. |
| Façade | A client that only starts a playback session need not coordinate every audio and video subsystem. A façade can expose that focused operation and keep the coordination in one place. |
| Adapter | Existing code may provide the desired operation under an incompatible interface. A wrapper implements the client's expected contract and delegates to the existing object. Both the client and the original implementation can stay unchanged. |
