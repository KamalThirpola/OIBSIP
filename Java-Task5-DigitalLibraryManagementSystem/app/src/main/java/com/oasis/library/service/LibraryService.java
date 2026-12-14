package com.oasis.library.service;

import com.oasis.library.domain.*;
import com.oasis.library.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class LibraryService {
    private static final List<String> ACTIVE_RESERVATION_STATUSES = List.of("WAITING", "READY");

    private final UserRepository users;
    private final BookRepository books;
    private final LoanRepository loans;
    private final ReservationRepository reservations;
    private final ContactMessageRepository messages;
    private final PasswordEncoder encoder;

    public LibraryService(UserRepository users, BookRepository books, LoanRepository loans,
                          ReservationRepository reservations, ContactMessageRepository messages,
                          PasswordEncoder encoder) {
        this.users = users;
        this.books = books;
        this.loans = loans;
        this.reservations = reservations;
        this.messages = messages;
        this.encoder = encoder;
    }

    public LibraryUser register(String name, String username, String password) {
        if (name.isBlank() || !username.matches("[A-Za-z0-9._-]{3,60}") || password.length() < 8) {
            throw new IllegalArgumentException("Use a valid name, username (3–60 characters) and password (8+ characters).");
        }
        if (users.existsByUsername(username)) throw new IllegalArgumentException("Username already exists.");
        LibraryUser user = new LibraryUser();
        user.setFullName(name.trim());
        user.setUsername(username.trim());
        user.setPassword(encoder.encode(password));
        user.setRole("MEMBER");
        return users.save(user);
    }

    public List<Book> catalogue(String query, String category) {
        if (query != null && !query.isBlank()) {
            return books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
        }
        if (category != null && !category.isBlank()) return books.findByCategoryIgnoreCase(category);
        return books.findAllByOrderByTitleAsc();
    }

    public List<String> categories() {
        return books.findAll().stream().map(Book::getCategory).distinct().sorted().toList();
    }

    public List<Loan> myLoans(String username) {
        return loans.findByMemberUsernameOrderByBorrowedAtDesc(username);
    }

    public List<BookReservation> myReservations(String username) {
        return reservations.findByMemberUsernameOrderByCreatedAtDesc(username);
    }

    public LibraryUser member(String username) {
        return users.findByUsername(username).orElseThrow();
    }

    @Transactional
    public Loan borrow(String username, Long bookId) {
        LibraryUser user = member(username);
        Book book = books.findById(bookId).orElseThrow();
        if (book.getAvailableCopies() < 1) throw new IllegalStateException("No copies available. Use advance booking.");
        if (loans.countByMemberUsernameAndReturnedAtIsNull(username) >= 3) {
            throw new IllegalStateException("Maximum three active loans allowed.");
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        Loan loan = new Loan();
        loan.setMember(user);
        loan.setBook(book);
        loan.setBorrowedAt(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));
        return loans.save(loan);
    }

    @Transactional
    public Loan returnBook(String username, Long loanId) {
        Loan loan = loans.findByIdAndMemberUsername(loanId, username).orElseThrow();
        if (loan.getReturnedAt() != null) throw new IllegalStateException("Already returned.");

        long overdueDays = Math.max(0, ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now()));
        BigDecimal fine = BigDecimal.valueOf(overdueDays).multiply(new BigDecimal("5.00"));
        loan.setReturnedAt(LocalDate.now());
        loan.setFineAmount(fine);
        loan.setFinePaid(fine.signum() == 0);

        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        Optional<BookReservation> next = reservations.findFirstByBookAndStatusOrderByCreatedAtAsc(book, "WAITING");
        if (next.isPresent()) {
            next.get().setStatus("READY");
            // Keep this copy allocated to the next member in the queue.
            book.setAvailableCopies(book.getAvailableCopies() - 1);
        }
        return loans.save(loan);
    }

    @Transactional
    public BookReservation reserve(String username, Long bookId) {
        LibraryUser user = member(username);
        Book book = books.findById(bookId).orElseThrow();
        if (book.getAvailableCopies() > 0) throw new IllegalStateException("A copy is available; issue it instead.");
        if (reservations.existsByBookAndMemberAndStatusIn(book, user, ACTIVE_RESERVATION_STATUSES)) {
            throw new IllegalStateException("Already reserved.");
        }
        BookReservation reservation = new BookReservation();
        reservation.setMember(user);
        reservation.setBook(book);
        return reservations.save(reservation);
    }

    /**
     * Converts a READY reservation into a loan. The reserved copy has already
     * been removed from availableCopies when the previous loan was returned,
     * so claiming it must not decrement stock a second time.
     */
    @Transactional
    public Loan claimReservation(String username, Long reservationId) {
        BookReservation reservation = reservations.findByIdAndMemberUsername(reservationId, username)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));
        if (!"READY".equals(reservation.getStatus())) {
            throw new IllegalStateException("This reservation is not ready to claim yet.");
        }
        if (loans.countByMemberUsernameAndReturnedAtIsNull(username) >= 3) {
            throw new IllegalStateException("Maximum three active loans allowed. Return a book before claiming this reservation.");
        }

        Loan loan = new Loan();
        loan.setMember(reservation.getMember());
        loan.setBook(reservation.getBook());
        loan.setBorrowedAt(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));
        reservation.setStatus("CLAIMED");
        return loans.save(loan);
    }

    /** Cancels a member's own WAITING or READY reservation. */
    @Transactional
    public void cancelReservation(String username, Long reservationId) {
        BookReservation reservation = reservations.findByIdAndMemberUsername(reservationId, username)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));
        if (!ACTIVE_RESERVATION_STATUSES.contains(reservation.getStatus())) {
            throw new IllegalStateException("Only waiting or ready reservations can be cancelled.");
        }
        if ("READY".equals(reservation.getStatus())) {
            Book book = reservation.getBook();
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            // If another member is waiting, allocate the released copy to them.
            Optional<BookReservation> next = reservations.findFirstByBookAndStatusOrderByCreatedAtAsc(book, "WAITING");
            if (next.isPresent()) {
                next.get().setStatus("READY");
                book.setAvailableCopies(book.getAvailableCopies() - 1);
            }
        }
        reservation.setStatus("CANCELLED");
    }

    public List<LibraryUser> members() {
        return users.findAll().stream().filter(user -> user.getRole().equals("MEMBER")).toList();
    }

    public List<Loan> activeLoans() {
        return loans.findByReturnedAtIsNullOrderByDueDateAsc();
    }

    public List<Loan> unpaidFines() {
        return loans.findByFineAmountGreaterThanAndFinePaidFalseOrderByDueDateAsc(BigDecimal.ZERO);
    }

    public List<ContactMessage> allMessages() {
        return messages.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public Book saveBook(Long id, String title, String author, String isbn, String category, int quantity) {
        if (title.isBlank() || author.isBlank() || isbn.isBlank() || category.isBlank() || quantity < 0) {
            throw new IllegalArgumentException("Complete all book fields and use a non-negative quantity.");
        }
        Book book = id == null ? new Book() : books.findById(id).orElseThrow();
        int issuedCopies = book.getQuantity() - book.getAvailableCopies();
        if (quantity < issuedCopies) throw new IllegalArgumentException("Quantity cannot be below currently issued copies.");
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setCategory(category);
        book.setQuantity(quantity);
        book.setAvailableCopies(quantity - issuedCopies);
        return books.save(book);
    }

    public void deleteBook(Long id) {
        Book book = books.findById(id).orElseThrow();
        if (book.getQuantity() != book.getAvailableCopies()) {
            throw new IllegalStateException("Return issued copies first.");
        }
        books.delete(book);
    }

    @Transactional
    public void paid(Long id) {
        Loan loan = loans.findById(id).orElseThrow();
        loan.setFinePaid(true);
        loans.save(loan);
    }

    @Transactional
    public void toggleMember(Long id) {
        LibraryUser user = users.findById(id).orElseThrow();
        user.setEnabled(!user.isEnabled());
        users.save(user);
    }

    public void saveMessage(String name, String email, String body) {
        if (name.isBlank() || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || body.isBlank()) {
            throw new IllegalArgumentException("Enter valid contact details and a message.");
        }
        ContactMessage message = new ContactMessage();
        message.setSenderName(name);
        message.setEmail(email);
        message.setMessage(body);
        messages.save(message);
    }

    @Transactional
    public void resolve(Long id) {
        ContactMessage message = messages.findById(id).orElseThrow();
        message.setResolved(true);
        messages.save(message);
    }
}