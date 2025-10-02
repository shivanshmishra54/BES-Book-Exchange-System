package com.example.demo.Controller;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Model.MyAppUser;
import com.example.demo.Model.MyAppUserRepository;
import com.example.demo.service.EmailService;
import com.example.demo.utils.OtpUtil;

@RestController
public class RegistrationController {
    
    @Autowired private MyAppUserRepository myAppUserRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private EmailService emailService;
    @Autowired private OtpUtil otpUtil;

    @GetMapping("/req/check-username")
    public ResponseEntity<Map<String, Boolean>> checkUsername(@RequestParam String username) {
        Optional<MyAppUser> user = myAppUserRepository.findByUsername(username);
        return ResponseEntity.ok(Map.of("available", user.isEmpty()));
    }
    
    @PostMapping("/req/send-otp")
    public ResponseEntity<String> sendOtp(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        Optional<MyAppUser> existingUserOpt = myAppUserRepository.findByEmail(email);

        if (existingUserOpt.isPresent() && existingUserOpt.get().isVerified()) {
            return ResponseEntity.badRequest().body("This email is already registered and verified.");
        }

        String otp = otpUtil.generateOtp();
        MyAppUser userToSave = existingUserOpt.orElse(new MyAppUser());
        
        userToSave.setEmail(email);
        
        // === YAHAN BADLAV KIYA GAYA HAI ===
        // Agar yeh ek naya user hai, to username ko temporarily email set kar dein
        if (userToSave.getId() == null) {
            userToSave.setUsername(email); 
        }

        userToSave.setOtp(otp);
        userToSave.setOtpExpiryTime(LocalDateTime.now().plusMinutes(10));
        myAppUserRepository.save(userToSave);

        emailService.sendVerificationOtp(email, otp);
        return ResponseEntity.ok("OTP sent successfully.");
    }
    
    @PostMapping("/req/signup")
    public ResponseEntity<String> createUser(@ModelAttribute MyAppUser user) {
        Optional<MyAppUser> existingUserByEmailOpt = myAppUserRepository.findByEmail(user.getEmail());
        
        if (existingUserByEmailOpt.isEmpty()) {
            return new ResponseEntity<>("Invalid signup process. Please verify your email first.", HttpStatus.BAD_REQUEST);
        }
        
        MyAppUser userToUpdate = existingUserByEmailOpt.get();

        if (!userToUpdate.isVerified()) {
            return new ResponseEntity<>("Email not verified.", HttpStatus.BAD_REQUEST);
        }
        
        // Check karein ki naya username unique hai ya nahi (lekin khud ke temporary username se conflict na ho)
        Optional<MyAppUser> existingUserByUsername = myAppUserRepository.findByUsername(user.getUsername());
        if(existingUserByUsername.isPresent() && !existingUserByUsername.get().getEmail().equals(user.getEmail())){
            return new ResponseEntity<>("Username is already taken.", HttpStatus.BAD_REQUEST);
        }

        // Ab saari details save karein
        userToUpdate.setFirstName(user.getFirstName());
        userToUpdate.setLastName(user.getLastName());
        userToUpdate.setUsername(user.getUsername()); // Yahan temporary username update ho jaayega
        userToUpdate.setPhoneNumber(user.getPhoneNumber());
        userToUpdate.setPassword(passwordEncoder.encode(user.getPassword()));
        
        myAppUserRepository.save(userToUpdate);
        
        return new ResponseEntity<>("User registered successfully.", HttpStatus.OK);
    }
}

