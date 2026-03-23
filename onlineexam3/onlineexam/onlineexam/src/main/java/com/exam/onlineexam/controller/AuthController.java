package com.exam.onlineexam.controller;

import com.exam.onlineexam.model.Admin;
import com.exam.onlineexam.model.Student;
import com.exam.onlineexam.service.AdminService;
import com.exam.onlineexam.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired private StudentService studentService;
    @Autowired private AdminService adminService;

    @GetMapping("/")
    public String home(HttpSession session) {
        if (session.getAttribute("student") != null) return "redirect:/dashboard";
        if (session.getAttribute("admin") != null) return "redirect:/admin/admin-dashboard";
        return "index";
    }

    // ─── Student Login ──────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("student") != null) return "redirect:/dashboard";
        return "login";
    }

    @PostMapping("/login")
    public String login(Student student, HttpSession session, Model model) {
        Student s = studentService.login(student.getEmail(), student.getPassword());
        if (s != null) {
            session.setAttribute("student", s);
            return "redirect:/dashboard";
        }
        model.addAttribute("error", "Invalid email or password. Please try again.");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ─── Student Registration ───────────────────────────────────────────────────

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (session.getAttribute("student") != null) return "redirect:/dashboard";
        return "register";
    }

    @PostMapping("/register")
    public String register(Student student, Model model) {
        // Password length check
        if (student.getPassword() == null || student.getPassword().length() < 6) {
            model.addAttribute("error", "Password must be at least 6 characters long.");
            model.addAttribute("formName", student.getName());
            model.addAttribute("formEmail", student.getEmail());
            return "register";
        }
        // Duplicate email check
        if (studentService.getAllStudents().stream()
                .anyMatch(s -> s.getEmail().equalsIgnoreCase(student.getEmail()))) {
            model.addAttribute("error", "An account with this email already exists. Please sign in instead.");
            model.addAttribute("formName", student.getName());
            model.addAttribute("formEmail", student.getEmail());
            return "register";
        }
        studentService.register(student);
        return "student-register-success";
    }

    // ─── Admin Login ────────────────────────────────────────────────────────────

    @GetMapping("/AdminLogin")
    public String AdminLoginPage(HttpSession session) {
        if (session.getAttribute("admin") != null) return "redirect:/admin/admin-dashboard";
        return "AdminLogin";
    }

    @PostMapping("/AdminLogin")
    public String AdminLogin(Admin admin, HttpSession session, Model model) {
        Admin a = adminService.AdminLogin(admin.getEmail(), admin.getPassword());
        if (a != null) {
            session.setAttribute("admin", a);
            return "redirect:/admin/admin-dashboard";
        }
        model.addAttribute("error", "Invalid email or password. Please try again.");
        return "AdminLogin";
    }

    @GetMapping("/AdminLogout")
    public String AdminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/AdminLogin";
    }

    // ─── Admin Registration ─────────────────────────────────────────────────────

    @GetMapping("/AdminRegister")
    public String AdminRegisterPage(HttpSession session) {
        if (session.getAttribute("admin") != null) return "redirect:/admin/admin-dashboard";
        return "AdminRegister";
    }

    @PostMapping("/AdminRegister")
    public String AdminRegister(Admin admin, Model model) {
        // Password length check
        if (admin.getPassword() == null || admin.getPassword().length() < 6) {
            model.addAttribute("error", "Password must be at least 6 characters long.");
            model.addAttribute("formName", admin.getName());
            model.addAttribute("formEmail", admin.getEmail());
            return "AdminRegister";
        }
        // Duplicate email check using AdminService login (tries to find by email)
        Admin existing = adminService.findByEmail(admin.getEmail());
        if (existing != null) {
            model.addAttribute("error", "An admin account with this email already exists. Please sign in instead.");
            model.addAttribute("formName", admin.getName());
            model.addAttribute("formEmail", admin.getEmail());
            return "AdminRegister";
        }
        adminService.AdminRegister(admin);
        return "admin-register-success";
    }
}
