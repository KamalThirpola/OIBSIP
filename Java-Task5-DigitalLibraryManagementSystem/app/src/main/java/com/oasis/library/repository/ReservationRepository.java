package com.oasis.library.repository;

import com.oasis.library.domain.Book;
import com.oasis.library.domain.BookReservation;
import com.oasis.library.domain.LibraryUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<BookReservation, Long> {
    Optional<BookReservation> findFirstByBookAndStatusOrderByCreatedAtAsc(Book book, String status);
    boolean existsByBookAndMemberAndStatusIn(Book book, LibraryUser member, Collection<String> statuses);
    List<BookReservation> findByMemberUsernameOrderByCreatedAtDesc(String username);
    Optional<BookReservation> findByIdAndMemberUsername(Long id, String username);
}