package com.library.service;

import com.library.model.*;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class BorrowService {

    private static final int LOAN_PERIOD_DAYS = 14;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private BookRepository bookRepository;

    public List<BorrowRecord> findAll() {
        return borrowRecordRepository.findAllByOrderByBorrowDateDesc();
    }

    public List<BorrowRecord> findCurrentlyBorrowed() {
        return borrowRecordRepository.findByStatus(BorrowStatus.BORROWED);
    }

    /**
     * Issues a book to a member, decrementing available copies.
     * Throws IllegalStateException if no copies are available.
     */
    public BorrowRecord borrowBook(Book book, Member member) {
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies of \"" + book.getTitle() + "\" are currently available.");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        BorrowRecord record = new BorrowRecord();
        record.setBook(book);
        record.setMember(member);
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(LOAN_PERIOD_DAYS));
        record.setStatus(BorrowStatus.BORROWED);

        return borrowRecordRepository.save(record);
    }

    /**
     * Marks a borrow record as returned and increments the book's available copies.
     */
    public BorrowRecord returnBook(Long borrowRecordId) {
        BorrowRecord record = borrowRecordRepository.findById(borrowRecordId)
                .orElseThrow(() -> new IllegalArgumentException("Borrow record not found"));

        if (record.getStatus() == BorrowStatus.RETURNED) {
            return record; // already returned, nothing to do
        }

        record.setReturnDate(LocalDate.now());
        record.setStatus(BorrowStatus.RETURNED);

        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        return borrowRecordRepository.save(record);
    }

    /** Refreshes overdue statuses for all active loans. Call before rendering lists. */
    public void refreshOverdueStatuses() {
        List<BorrowRecord> active = borrowRecordRepository.findByStatus(BorrowStatus.BORROWED);
        for (BorrowRecord r : active) {
            if (r.getDueDate() != null && r.getDueDate().isBefore(LocalDate.now())) {
                r.setStatus(BorrowStatus.OVERDUE);
                borrowRecordRepository.save(r);
            }
        }
    }
}
