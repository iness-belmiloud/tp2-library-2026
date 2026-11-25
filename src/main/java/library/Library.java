package library;

import java.time.LocalDate;
import java.util.*;

public class Library {

    private Map<String, Book> books = new HashMap<>();
    private Map<String, Copy> copies = new HashMap<>();
    private Map<String, Member> members = new HashMap<>();
    private List<Loan> loans = new ArrayList<>();

    // Add a book
    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    // Add a copy
    public void addCopy(Copy copy) {

        if (!books.containsKey(copy.getBook().getIsbn())) {
            throw new IllegalArgumentException("Unknown book");
        }

        if (copies.containsKey(copy.getInventoryNumber())) {
            throw new IllegalArgumentException("Duplicate copy");
        }

        copies.put(copy.getInventoryNumber(), copy);
    }

    // Register a member
    public void registerMember(Member member) {

        if (members.containsKey(member.getNumber())) {
            throw new IllegalArgumentException("Duplicate member");
        }

        members.put(member.getNumber(), member);
    }

    // Find a copy
    public Copy findCopy(String inventoryNumber) {

        Copy copy = copies.get(inventoryNumber);

        if (copy == null) {
            throw new IllegalArgumentException("Unknown copy");
        }

        return copy;
    }

    // Lend a copy
    public Loan lend(String memberNumber,
                     String inventoryNumber,
                     LocalDate today) {

        Member member = members.get(memberNumber);
        Copy copy = copies.get(inventoryNumber);

        if (member == null || copy == null) {
            throw new IllegalArgumentException(
                "Unknown member or copy"
            );
        }

        if (!copy.isAvailable()) {
            throw new IllegalStateException(
                "Copy is unavailable"
            );
        }

        long activeLoans = loans.stream()
                .filter(loan -> loan.isOpen())
                .filter(loan -> loan.getMember()
                        .getNumber().equals(memberNumber))
                .count();

        if (activeLoans >= 5) {
            throw new IllegalStateException(
                "Member cannot have more than 5 open loans"
            );
        }

        Loan loan = new Loan(member, copy, today);

        loans.add(loan);
        copy.setAvailable(false);

        return loan;
    }

    // Return a copy
    public void returnCopy(String inventoryNumber,
                           LocalDate today) {

        Copy copy = copies.get(inventoryNumber);

        if (copy == null) {
            throw new IllegalArgumentException("Unknown copy");
        }

        Loan activeLoan = loans.stream()
                .filter(loan -> loan.isOpen())
                .filter(loan -> loan.getCopy()
                        .getInventoryNumber()
                        .equals(inventoryNumber))
                .findFirst()
                .orElseThrow(() ->
                    new IllegalStateException("No open loan")
                );

        activeLoan.returnCopy(today);
        copy.setAvailable(true);
    }

    // Search books by title
    public List<Book> searchByTitle(String keyword) {

        return books.values().stream()
                .filter(book -> book.getTitle()
                        .toLowerCase()
                        .contains(keyword.toLowerCase()))
                .toList();
    }

    // Get all loans
    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }
 // Search books by title
    public List<Book> searchByTitle1(String title) {
        return books.values().stream()
                .filter(book -> book.getTitle().toLowerCase()
                        .contains(title.toLowerCase()))
                .toList();
    }
}