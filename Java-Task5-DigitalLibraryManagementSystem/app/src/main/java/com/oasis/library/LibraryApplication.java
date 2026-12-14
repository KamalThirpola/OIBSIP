package com.oasis.library;
import com.oasis.library.domain.*;import com.oasis.library.repository.*;import org.springframework.boot.*;import org.springframework.boot.autoconfigure.SpringBootApplication;import org.springframework.context.annotation.Bean;import org.springframework.security.crypto.password.PasswordEncoder;
@SpringBootApplication public class LibraryApplication {
 public static void main(String[] a){SpringApplication.run(LibraryApplication.class,a);}
 @Bean CommandLineRunner init(UserRepository users,BookRepository books,PasswordEncoder enc){return a->{
 if(users.findByUsername("admin").isEmpty()){LibraryUser u=new LibraryUser();u.setUsername(System.getenv().getOrDefault("LIBRARY_ADMIN_USERNAME","admin"));u.setFullName("Library Administrator");u.setPassword(enc.encode(System.getenv().getOrDefault("LIBRARY_ADMIN_PASSWORD","ChangeMe123!")));u.setRole("ADMIN");users.save(u);}
 if(books.count()==0){String[][] seed={{"Clean Code","Robert C. Martin","9780132350884","Software"},{"Effective Java","Joshua Bloch","9780134685991","Software"},{"The Pragmatic Programmer","David Thomas","9780135957059","Software"},{"Atomic Habits","James Clear","9780735211292","Self Help"}};for(String[] x:seed){Book b=new Book();b.setTitle(x[0]);b.setAuthor(x[1]);b.setIsbn(x[2]);b.setCategory(x[3]);b.setQuantity(4);b.setAvailableCopies(4);books.save(b);}}
 };}}
