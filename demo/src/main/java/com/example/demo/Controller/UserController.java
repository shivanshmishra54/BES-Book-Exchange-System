package com.example.demo.Controller;

import java.security.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import com.example.demo.Model.MyAppUser;
import com.example.demo.Model.MyAppUserRepository;

@Controller
public class UserController {

    @Autowired
    private MyAppUserRepository myAppUserRepository;

    @PostMapping("/user/preferences")
    public String savePreferences(Principal principal) {
        // Principal se logged-in user ka username milta hai
        MyAppUser user = myAppUserRepository.findByUsername(principal.getName()).get();
        user.setHasSetPreferences(true);
        myAppUserRepository.save(user);
        return "redirect:/dashboard";
    }
}
