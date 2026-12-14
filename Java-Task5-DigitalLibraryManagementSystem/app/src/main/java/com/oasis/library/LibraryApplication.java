package com.oasis.library;

import com.oasis.library.domain.Book;
import com.oasis.library.domain.LibraryUser;
import com.oasis.library.repository.BookRepository;
import com.oasis.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class LibraryApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryApplication.class, args);
    }

    @Bean
    CommandLineRunner init(UserRepository users, BookRepository books, PasswordEncoder encoder) {
        return args -> {
            String adminUsername = System.getenv().getOrDefault("LIBRARY_ADMIN_USERNAME", "admin");
            String adminPassword = System.getenv().getOrDefault("LIBRARY_ADMIN_PASSWORD", "ChangeMe123!");

            if (users.findByUsername(adminUsername).isEmpty()) {
                LibraryUser admin = new LibraryUser();
                admin.setUsername(adminUsername);
                admin.setFullName("Library Administrator");
                admin.setPassword(encoder.encode(adminPassword));
                admin.setRole("ADMIN");
                users.save(admin);
            }

            if (books.count() == 0) {
                String[][] seedBooks = {
                    {"Clean Code", "Robert C. Martin", "9780132350884", "Software"},
                    {"Effective Java", "Joshua Bloch", "9780134685991", "Software"},
                    {"The Pragmatic Programmer", "David Thomas", "9780135957059", "Software"},
                    {"Atomic Habits", "James Clear", "9780735211292", "Self Help"}
                };

                for (String[] seed : seedBooks) {
                    Book book = new Book();
                    book.setTitle(seed[0]);
                    book.setAuthor(seed[1]);
                    book.setIsbn(seed[2]);
                    book.setCategory(seed[3]);
                    book.setQuantity(4);
                    book.setAvailableCopies(4);
                    books.save(book);
                }
            }
        };
    }
}
