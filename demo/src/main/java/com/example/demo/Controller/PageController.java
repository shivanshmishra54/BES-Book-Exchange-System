package com.example.demo.Controller;

import com.example.demo.Model.Book;
import com.example.demo.Model.BookRepository;
import com.example.demo.Model.MyAppUser;
import com.example.demo.Model.MyAppUserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class PageController {

    @Autowired private BookRepository bookRepository;
    @Autowired private MyAppUserRepository myAppUserRepository;

    @GetMapping({"/", "/landing"})
    public String landingPage() {
        return "landing";
    }

    @GetMapping("/req/login")
    public String login(@RequestParam(value = "share", required = false) boolean share, Model model) {
        if (share) {
            model.addAttribute("message", "Please login to start sharing your books!");
        }
        return "login";
    }
    
    @GetMapping("/req/signup")
    public String signup(){
        return "signup";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal){
        // Logged-in user ka username Principal se milta hai
        String username = principal.getName();
        MyAppUser user = myAppUserRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        // User ka firstName model mein add karein
        model.addAttribute("userFirstName", user.getFirstName());
        
        List<Book> books = bookRepository.findAll();
        // Agar database mein koi book nahi hai, to sample books daalein
        if (books.isEmpty()) {
            addSampleBooks();
            books = bookRepository.findAll();
        }
        model.addAttribute("books", books);
        return "dashboard";
    }

    @GetMapping("/explore")
    public String exploreBooks(Model model) {
        List<Book> books = bookRepository.findAll();
        // Agar database mein koi book nahi hai, to sample books daalein
        if (books.isEmpty()) {
            addSampleBooks();
            books = bookRepository.findAll();
        }
        model.addAttribute("books", books);
        return "explore";
    }

    @GetMapping("/preferences")
    public String preferences() {
        return "preferences";
    }
    
    // Sample books add karne ke liye ek helper function
    private void addSampleBooks() {
        List<Book> sampleBooks = new ArrayList<>();
        sampleBooks.add(new Book("Atomic Habits", "James Clear", "https://images.unsplash.com/photo-1589998059171-988d887df646?w=400&h=500&fit=crop"));
        sampleBooks.add(new Book("The Psychology of Money", "Morgan Housel", "https://images.unsplash.com/photo-1621351180558-83b15b24b825?w=400&h=500&fit=crop"));
        sampleBooks.add(new Book("Project Hail Mary", "Andy Weir", "https://images.unsplash.com/photo-1618665803423-f3f27a3c3b0f?w=400&h=500&fit=crop"));
        bookRepository.saveAll(sampleBooks);
    }
}

