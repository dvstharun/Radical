package com.online.MiniUdemy.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.online.MiniUdemy.config.CustomUserDetails;
import com.online.MiniUdemy.entity.User;
import com.online.MiniUdemy.service.UserService;

@Controller
public class AuthController {
	private final UserValidator userValidator;
	private final UserService userService;
	

	public AuthController(UserValidator userValidator, UserService userService) {
		this.userValidator = userValidator;
		this.userService = userService;
	}
	
	@GetMapping("/login")
	public String login() {
		return "login";
	}
	
	@GetMapping("/register")
	public String register(Model model) {
		model.addAttribute("newuser", new User());
		return "register";
	}
	
	@GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
	
	@PostMapping("/register")
	public String createAccount(@ModelAttribute("newuser") User user, BindingResult result, RedirectAttributes ra) {
		user.setRole(com.online.MiniUdemy.enums.Role.STUDENT);
		userValidator.validate(user, result);
        if (result.hasErrors()) {
            return "register";
        }
        userService.saveUser(user);
        ra.addFlashAttribute("registered", true);
        return "redirect:/login?success=true";
	}
	
	
	
	@GetMapping("/admin/dashboard")
	public String adminDashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
		// Pass the logged-in admin to the HTML (This fixes the null 'user.name' error!)
		User user = userDetails.getUser();
		model.addAttribute("user", user);
		
		// Add the dummy stats the admin dashboard HTML is expecting
		model.addAttribute("totalStudents", 500);
		model.addAttribute("totalInstructors", 25);
		model.addAttribute("totalCourses", 40);
		
		return "admin-dashboard";
	}
	

}
