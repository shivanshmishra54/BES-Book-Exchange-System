package com.example.demo.Model;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyAppUserService implements UserDetailsService {
    
    @Autowired
    private MyAppUserRepository repository;
    
    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        // Pehle username se user dhoondhne ki koshish karein
        Optional<MyAppUser> userByUsername = repository.findByUsername(usernameOrEmail);
        
        if (userByUsername.isPresent()) {
            return buildUserDetails(userByUsername.get());
        }

        // Agar username se nahi mila, to email se dhoondhne ki koshish karein
        Optional<MyAppUser> userByEmail = repository.findByEmail(usernameOrEmail);
        if (userByEmail.isPresent()) {
            return buildUserDetails(userByEmail.get());
        }

        // Agar dono se nahi mila, to error dein
        throw new UsernameNotFoundException("User not found with username or email: " + usernameOrEmail);
    }

    private UserDetails buildUserDetails(MyAppUser user) {
        return User.builder()
                .username(user.getUsername()) // Spring Security hamesha username field ka use karta hai
                .password(user.getPassword())
                .roles("USER") // Aap roles bhi add kar sakte hain
                .build();
    }
}
