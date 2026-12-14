package com.oasis.library;

import com.oasis.library.domain.Book;
import com.oasis.library.repository.BookRepository;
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

    @Autowired
    private BookRepository books;

    @Autowired
    private LibraryService service;

    @Test
    void bookCanBeSavedAndSearchedWithoutConflictingWithSeedData() {
        String uniqueSuffix = UUID.randomUUID().toString();
        Book book = new Book();
        book.setTitle("Library Test " + uniqueSuffix);
        book.setAuthor("OASIS Test Author");
        book.setIsbn("TEST-" + uniqueSuffix);
        book.setCategory("Testing");
        book.setQuantity(3);
        book.setAvailableCopies(3);

        books.save(book);

        assertThat(service.catalogue(uniqueSuffix, null))
                .extracting(Book::getIsbn)
                .containsExactly(book.getIsbn());
    }
}
