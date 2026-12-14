package com.oasis.library;

import com.oasis.library.domain.Book;
import com.oasis.library.domain.BookReservation;
import com.oasis.library.repository.BookRepository;
import com.oasis.library.repository.LoanRepository;
import com.oasis.library.repository.ReservationRepository;
import com.oasis.library.service.LibraryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class LibraryApplicationTests {
    @Autowired private BookRepository books;
    @Autowired private ReservationRepository reservations;
    @Autowired private LoanRepository loans;
    @Autowired private LibraryService service;

    @Test
    void bookCanBeSavedAndSearchedWithoutConflictingWithSeedData() {
        String suffix = UUID.randomUUID().toString();
        Book book = new Book();
        book.setTitle("Library Test " + suffix);
        book.setAuthor("OASIS Test Author");
        book.setIsbn("TEST-" + suffix);
        book.setCategory("Testing");
        book.setQuantity(3);
        book.setAvailableCopies(3);
        books.save(book);

        assertThat(service.catalogue(suffix, null))
                .extracting(Book::getIsbn)
                .containsExactly(book.getIsbn());
    }

    @Test
    void memberCanClaimReadyReservationAndReceiveFourteenDayLoan() {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        String username = "member" + suffix.substring(0, 12);
        service.register("Test Member", username, "Password123!");

        Book book = new Book();
        book.setTitle("Reserved Test Book " + suffix);
        book.setAuthor("Test Author");
        book.setIsbn("RES-" + suffix);
        book.setCategory("Testing");
        book.setQuantity(1);
        book.setAvailableCopies(0);
        books.save(book);

        BookReservation reservation = new BookReservation();
        reservation.setMember(service.member(username));
        reservation.setBook(book);
        reservation.setStatus("READY");
        reservation = reservations.save(reservation);

        var loan = service.claimReservation(username, reservation.getId());

        assertThat(loan.getBook().getId()).isEqualTo(book.getId());
        assertThat(loan.getDueDate()).isEqualTo(loan.getBorrowedAt().plusDays(14));
        assertThat(reservations.findById(reservation.getId()).orElseThrow().getStatus()).isEqualTo("CLAIMED");
        assertThat(loans.countByMemberUsernameAndReturnedAtIsNull(username)).isEqualTo(1);
        // The copy was allocated when the reservation became READY; claiming does not decrement stock again.
        assertThat(book.getAvailableCopies()).isZero();
    }

    @Test
    void cancellingReadyReservationReleasesCopy() {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        String username = "member" + suffix.substring(0, 12);
        service.register("Cancel Test Member", username, "Password123!");

        Book book = new Book();
        book.setTitle("Cancel Test Book " + suffix);
        book.setAuthor("Test Author");
        book.setIsbn("CAN-" + suffix);
        book.setCategory("Testing");
        book.setQuantity(1);
        book.setAvailableCopies(0);
        books.save(book);

        BookReservation reservation = new BookReservation();
        reservation.setMember(service.member(username));
        reservation.setBook(book);
        reservation.setStatus("READY");
        reservation = reservations.save(reservation);

        service.cancelReservation(username, reservation.getId());

        assertThat(reservations.findById(reservation.getId()).orElseThrow().getStatus()).isEqualTo("CANCELLED");
        assertThat(books.findById(book.getId()).orElseThrow().getAvailableCopies()).isEqualTo(1);
    }
}
