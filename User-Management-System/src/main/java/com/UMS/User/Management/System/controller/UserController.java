package com.UMS.User.Management.System.controller;

import com.UMS.User.Management.System.entity.User;
import com.UMS.User.Management.System.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;


@Controller
public class UserController {

    @Autowired
    UserRepository userRepository;


    @GetMapping("/add-user")
    public String showForm(User user) {
        return "add-user-form";
    }


    @PostMapping("/save-user")
    public String saveUser(@Valid User user, BindingResult result) {
        if (result.hasErrors()) {
            return "add-user-form";
        }
        userRepository.save(user); // Hibernate sends an INSERT to Postgres
        return "redirect:/list-users";
    }
    @GetMapping("/list-users")
    public String listUsers(org.springframework.ui.Model model) {
        // userRepository.findAll() is a built-in method from JpaRepository!
        model.addAttribute("users", userRepository.findAll());
        return "user-list";
    }

    @GetMapping("/delete-user/{id}")
    public String deleteUser(@PathVariable("id") Long id) {
        userRepository.deleteById(id);
        return "redirect:/list-users";
    }


    // 1. Show the edit form with pre-filled data
    @GetMapping("/edit-user/{id}")
    public String showUpdateForm(@PathVariable("id") Long id, org.springframework.ui.Model model) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));
        model.addAttribute("user", user);
        return "update-user-form"; // We will create this next
    }

    // 2. Process the update
    @PostMapping("/update-user/{id}")
    public String updateUser(@PathVariable("id") Long id, @Valid User user, BindingResult result) {
        if (result.hasErrors()) {
            user.setId(id);
            return "update-user-form";
        }
        userRepository.save(user); // JPA knows to 'Update' if the ID already exists
        return "redirect:/list-users";
    }

}
