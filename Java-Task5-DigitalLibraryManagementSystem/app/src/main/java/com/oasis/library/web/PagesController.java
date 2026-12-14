package com.oasis.library.web;
import com.oasis.library.service.LibraryService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class PagesController {
 private final LibraryService service;
 public PagesController(LibraryService service){this.service=service;}
 @GetMapping("/") public String home(){return "redirect:/catalog";}
 @GetMapping("/login") public String login(){return "login";}
 @GetMapping("/register") public String register(){return "register";}
 @PostMapping("/register") public String register(@RequestParam String fullName,@RequestParam String username,@RequestParam String password,RedirectAttributes f){try{service.register(fullName,username,password);f.addFlashAttribute("success","Account created. Please sign in.");return "redirect:/login";}catch(RuntimeException e){f.addFlashAttribute("error",e.getMessage());return "redirect:/register";}}
 @GetMapping("/after-login") public String afterLogin(Authentication a){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN"))?"redirect:/admin":"redirect:/catalog";}
 @GetMapping("/catalog") public String catalog(@RequestParam(required=false)String search,@RequestParam(required=false)String category,Model m){m.addAttribute("books",service.catalogue(search,category));m.addAttribute("categories",service.categories());return "catalog";}
 @PostMapping("/books/{id}/borrow") public String borrow(@PathVariable Long id,Authentication a,RedirectAttributes f){try{f.addFlashAttribute("success","Book issued. Due date: "+service.borrow(a.getName(),id).getDueDate());}catch(RuntimeException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/catalog";}
 @PostMapping("/books/{id}/reserve") public String reserve(@PathVariable Long id,Authentication a,RedirectAttributes f){try{service.reserve(a.getName(),id);f.addFlashAttribute("success","Advance booking added to the waiting queue.");}catch(RuntimeException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/catalog";}
 @GetMapping("/my-library") public String mine(Authentication a,Model m){m.addAttribute("loans",service.myLoans(a.getName()));m.addAttribute("reservations",service.myReservations(a.getName()));return "my-library";}
 @PostMapping("/reservations/{id}/claim") public String claim(@PathVariable Long id,Authentication a,RedirectAttributes f){try{var loan=service.claimReservation(a.getName(),id);f.addFlashAttribute("success","Reserved book issued. Due date: "+loan.getDueDate());}catch(RuntimeException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/my-library";}
 @PostMapping("/reservations/{id}/cancel") public String cancel(@PathVariable Long id,Authentication a,RedirectAttributes f){try{service.cancelReservation(a.getName(),id);f.addFlashAttribute("success","Reservation cancelled.");}catch(RuntimeException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/my-library";}
 @PostMapping("/loans/{id}/return") public String back(@PathVariable Long id,Authentication a,RedirectAttributes f){try{var loan=service.returnBook(a.getName(),id);f.addFlashAttribute("success","Book returned. Fine: ₹"+loan.getFineAmount());}catch(RuntimeException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/my-library";}
 @GetMapping("/contact") public String contact(){return "contact";}
 @PostMapping("/contact") public String contact(@RequestParam String senderName,@RequestParam String email,@RequestParam String message,RedirectAttributes f){try{service.saveMessage(senderName,email,message);f.addFlashAttribute("success","Your message has been submitted.");}catch(RuntimeException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/contact";}
}