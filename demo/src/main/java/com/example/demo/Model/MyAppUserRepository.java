package com.example.demo.Model;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MyAppUserRepository extends JpaRepository<MyAppUser, Long> {
    
    // Username se user dhoondhne ke liye
    Optional<MyAppUser> findByUsername(String username);
    
    // Email se user dhoondhne ke liye (login ke liye)
    Optional<MyAppUser> findByEmail(String email);
    
    // Signup ke dauraan email check karne ke liye (purana function)
    MyAppUser findOneByEmail(String email);
}
