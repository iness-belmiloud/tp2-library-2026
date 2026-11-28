package library;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryTest {

    private Library library;

    private static final String ISBN = "978-0-00-000001-1";

    private static final LocalDate DAY =
            LocalDate.of(2026, 10, 1);

    @BeforeEach
    void setUp() {

        library = new Library();

        Book book = new Book(
                ISBN, "Software Engineering", 2016
        );

        library.addBook(book);

        library.addCopy(
                new Copy("C-001", book)
        );

        library.registerMember(
                new Member("M-01", "First Member")
        );
    }

    @Test
    void lendingMakesCopyUnavailable() {

        Loan loan = library.lend(
                "M-01", "C-001", DAY
        );

        assertFalse(
                library.findCopy("C-001").isAvailable()
        );

        assertTrue(loan.isOpen());

        assertEquals(
                DAY.plusDays(14),
                loan.getDueDate()
        );
    }

    @Test
    void cannotLendUnavailableCopy() {

        library.lend("M-01", "C-001", DAY);

        assertThrows(
                IllegalStateException.class,
                () -> library.lend("M-01", "C-001", DAY)
        );
    }

    @Test
    void returningMakesCopyAvailable() {

        library.lend("M-01", "C-001", DAY);

        library.returnCopy(
                "C-001", DAY.plusDays(5)
        );

        assertTrue(
                library.findCopy("C-001").isAvailable()
        );
    }

    @Test
    void loanIsLateAfterDueDate() {

        Loan loan = library.lend(
                "M-01", "C-001", DAY
        );

        assertTrue(
                loan.isLate(DAY.plusDays(15))
        );

        assertFalse(
                loan.isLate(DAY.plusDays(10))
        );
    }

    @Test
    void unknownCopyCausesException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> library.findCopy("UNKNOWN")
        );
    }

    @Test
    void memberCannotHaveMoreThanFiveOpenLoans() {

        for (int i = 1; i <= 6; i++) {

            Book book = new Book(
                    "ISBN-" + i, "Book " + i, 2020
            );

            library.addBook(book);

            library.addCopy(
                    new Copy("COPY-" + i, book)
            );
        }

        for (int i = 1; i <= 5; i++) {

            library.lend(
                    "M-01", "COPY-" + i, DAY
            );
        }

        assertThrows(
                IllegalStateException.class,
                () -> library.lend(
                        "M-01", "COPY-6", DAY
                )
        );
    }

    @Test
    void booksAreEqualWhenIsbnIsEqual() {

        Book first = new Book(
                ISBN, "Book One", 2016
        );

        Book second = new Book(
                ISBN, "Another Title", 2020
        );

        assertEquals(first, second);
    }

    @Test
    void searchByTitleIgnoresCase() {

        assertEquals(
                1,
                library.searchByTitle("software").size()
        );
    }@Test
    void unknownMemberCausesException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> library.lend("UNKNOWN", "C-001", DAY)
        );
    }@Test
    void cannotReturnCopyThatWasNotLent() {

        assertThrows(
                IllegalStateException.class,
                () -> library.returnCopy("C-001", DAY)
        );
    }@Test
    void returningCopyClosesLoan() {

        Loan loan = library.lend("M-01", "C-001", DAY);

        library.returnCopy("C-001", DAY.plusDays(5));

        assertFalse(loan.isOpen());
    }@Test
    void duplicateMemberCausesException() {

        Library library = new Library();

        Member member = new Member("M1", "Ahmed");

        library.registerMember(member);

        assertThrows(IllegalArgumentException.class, () ->
            library.registerMember(new Member("M1", "Ali"))
        );
    }@Test
    void cannotAddCopyForUnknownBook() {

        Book unknownBook = new Book(
                "UNKNOWN-ISBN", "Unknown Book", 2020
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> library.addCopy(
                        new Copy("C-999", unknownBook)
                )
        );
    }@Test
    void cannotAddDuplicateCopy() {

        Book book = new Book(
                ISBN, "Software Engineering", 2016
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> library.addCopy(
                        new Copy("C-001", book)
                )
        );
    }@Test
    void cannotReturnCopyBeforeLoanDate() {

        Loan loan = library.lend(
                "M-01", "C-001", DAY
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> loan.returnCopy(DAY.minusDays(1))
        );
    }@Test
    void cannotReturnLoanTwice() {

        library.lend("M-01", "C-001", DAY);

        library.returnCopy("C-001", DAY.plusDays(5));

        assertThrows(
                IllegalStateException.class,
                () -> library.returnCopy("C-001", DAY.plusDays(6))
        );
    }@Test
    void cannotLendUnknownCopy() {

        assertThrows(
                IllegalArgumentException.class,
                () -> library.lend("M-01", "UNKNOWN", DAY)
        );
    }
}
