package com.example.demo.Controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.Model.MyAppUser;
import com.example.demo.Model.MyAppUserRepository;

@Controller
public class VerificationController {
    
    @Autowired
    private MyAppUserRepository myAppUserRepository;
    
    // Yeh function ab use nahi ho raha hai, lekin future ke liye rakh sakte hain
    @GetMapping("/req/verify-otp")
    public String showOtpPage(@RequestParam("email") String email, Model model) {
        model.addAttribute("email", email);
        return "verify-otp"; // Ek fallback page
    }

    // Yeh function aapke naye signup form ke "Verify" button se call hota hai
    @PostMapping("/req/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestParam("email") String email, @RequestParam("otp") String otp) {
        // Database se user ko email ke zariye dhoondhein
        MyAppUser user = myAppUserRepository.findOneByEmail(email);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not found.");
        }

        // Check karein ki OTP sahi hai ya nahi
        if (user.getOtp() == null || !user.getOtp().equals(otp)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid OTP.");
        }

        // Check karein ki OTP expire to nahi ho gaya
        if (user.getOtpExpiryTime().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("OTP has expired. Please try signing up again.");
        }

        // Sab kuch sahi hai, to user ko verify karein
        user.setVerified(true);
        user.setOtp(null); // OTP use hone ke baad use हटा dein
        user.setOtpExpiryTime(null);
        myAppUserRepository.save(user);
        
        // Frontend ko success message bhejein
        return ResponseEntity.ok("Email successfully verified!");
    }
}
