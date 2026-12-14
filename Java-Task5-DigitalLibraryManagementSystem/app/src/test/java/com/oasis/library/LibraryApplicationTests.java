package com.oasis.library;
import com.oasis.library.domain.Book;import com.oasis.library.repository.BookRepository;import com.oasis.library.service.LibraryService;import org.junit.jupiter.api.Test;import org.springframework.beans.factory.annotation.Autowired;import org.springframework.boot.test.context.SpringBootTest;import org.springframework.test.context.ActiveProfiles;import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest @ActiveProfiles("test") class LibraryApplicationTests{
@Autowired BookRepository books;@Autowired LibraryService service;
@Test void bookCanBeSavedAndSearched(){Book b=new Book();b.setTitle("Clean Code");b.setAuthor("Robert C. Martin");b.setIsbn("9780132350884");b.setCategory("Software");b.setQuantity(3);b.setAvailableCopies(3);books.save(b);assertThat(service.catalogue("clean",null)).isNotEmpty();}
}