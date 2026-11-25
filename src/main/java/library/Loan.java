package library;

import java.time.LocalDate;

public class Loan {

    private Member member;
    private Copy copy;
    private LocalDate startDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(Member member, Copy copy, LocalDate startDate) {

        this.member = member;
        this.copy = copy;
        this.startDate = startDate;
        this.dueDate = startDate.plusDays(14);
        this.returnDate = null;
    }

    public Member getMember() {
        return member;
    }

    public Copy getCopy() {
        return copy;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isOpen() {
        return returnDate == null;
    }

    public boolean isLate(LocalDate today) {
        return isOpen() && today.isAfter(dueDate);
    }

    public void returnCopy(LocalDate date) {

        if (!isOpen()) {
            throw new IllegalStateException(
                "Loan already closed"
            );
        }

        if (date.isBefore(startDate)) {
            throw new IllegalArgumentException(
                "Invalid return date"
            );
        }

        returnDate = date;
    }
}