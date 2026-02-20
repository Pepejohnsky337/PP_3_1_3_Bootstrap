package ru.kata.spring.boot_security.demo.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    public AdminController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping("/")
    public String getAllUsers(Authentication authentication, Model model) {
        User currentUser = (User) authentication.getPrincipal();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isAdminPage", true);
        model.addAttribute("isUserPage", false);

        List<User> allUsers = userService.getUsers();

        List<User> admins = allUsers.stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName().equals("ROLE_ADMIN")))
                .collect(Collectors.toList());

        List<User> users = allUsers.stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName().equals("ROLE_USER")))
                .collect(Collectors.toList());

        model.addAttribute("allUsers", allUsers);
        model.addAttribute("admins", admins);
        model.addAttribute("users", users);
        model.addAttribute("allRoles", roleService.findAll());
        model.addAttribute("newUser", new User());
        model.addAttribute("editUser", new User());

        return "admin/users";
    }

    @PostMapping
    public String createUser(@ModelAttribute("newUser") @Valid User user, BindingResult bindingResult,
                             Authentication authentication, Model model) {
        if (bindingResult.hasErrors()) {
            User currentUser = (User) authentication.getPrincipal();
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("allUsers", userService.getUsers());
            model.addAttribute("allRoles", roleService.findAll());
            return "admin/users";
        }
        userService.addUser(user);
        return "redirect:/admin/";
    }


    @PostMapping("/edit")
    public String editUser(@ModelAttribute("editUser") @Valid User user, BindingResult bindingResult,
                           Authentication authentication, Model model) {
        if (bindingResult.hasErrors()) {
            User currentUser = (User) authentication.getPrincipal();
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("isAdminPage", true);
            model.addAttribute("isUserPage", false);
            model.addAttribute("allUsers", userService.getUsers());
            model.addAttribute("allRoles", roleService.findAll());

            return "admin/users";
        }
        userService.editUser(user);
        return "redirect:/admin/";
    }

    @PostMapping("/delete")
    public String deleteUser(@RequestParam("id") Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/";
    }
}