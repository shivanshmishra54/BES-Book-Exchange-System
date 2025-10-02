package com.example.demo.Security;

import com.example.demo.Model.MyAppUser;
import com.example.demo.Model.MyAppUserRepository;
import com.example.demo.Model.MyAppUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private MyAppUserService appUserService;

    @Autowired
    private MyAppUserRepository myAppUserRepository;

    @Bean
    public UserDetailsService userDetailsService() {
        return appUserService;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(appUserService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(form -> form
                        .loginPage("/req/login")
                        .loginProcessingUrl("/req/login") // Action URL for the login form
                        .successHandler(customAuthenticationSuccessHandler()) // Smart redirect handler
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/landing") // Logout ke baad landing page par bhejein
                        .permitAll()
                )
                .authorizeHttpRequests(registry -> registry
                        // Public pages jinke liye login zaroori nahi hai
                        .requestMatchers("/", "/landing", "/explore", "/req/**", "/css/**", "/js/**", "/images/**").permitAll()
                        // Baaki sabhi pages ke liye login zaroori hai
                        .anyRequest().authenticated()
                )
                .build();
    }

    @Bean
    public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
        return (request, response, authentication) -> {
            // Logged-in user ka username (ya email) prapt karein
            String username = authentication.getName();
            // Database se user ki poori details nikaalein
            MyAppUser user = myAppUserRepository.findByUsername(username)
                    .or(() -> myAppUserRepository.findByEmail(username)) // Email se bhi check karein
                    .orElseThrow(() -> new IllegalStateException("User not found after authentication"));

            // Check karein ki user ne preferences set ki hain ya nahi
            if (user.isHasSetPreferences()) {
                // Agar haan, to dashboard par bhejein
                response.sendRedirect("/dashboard");
            } else {
                // Agar nahi, to preferences page par bhejein
                response.sendRedirect("/preferences");
            }
        };
    }
}

