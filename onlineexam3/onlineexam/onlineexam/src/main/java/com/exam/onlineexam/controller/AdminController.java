package com.exam.onlineexam.controller;

import com.exam.onlineexam.model.Admin;
import com.exam.onlineexam.model.Exam;
import com.exam.onlineexam.model.Question;
import com.exam.onlineexam.service.AdminService;
import com.exam.onlineexam.service.ExamService;
import com.exam.onlineexam.service.QuestionService;
import com.exam.onlineexam.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private ExamService examService;
    @Autowired private QuestionService questionService;
    @Autowired private StudentService studentService;
    @Autowired private AdminService adminService;

    /** Session guard — null means OK, non-null means redirect */
    private String guardAdmin(HttpSession session) {
        return session.getAttribute("admin") == null ? "redirect:/AdminLogin" : null;
    }

    // ── Dashboard ────────────────────────────────────────────────────────────────

    @GetMapping("/admin-dashboard")
    public String adminDashboard(Model model, HttpSession session) {
        String g = guardAdmin(session); if (g != null) return g;

        Admin admin = (Admin) session.getAttribute("admin");
        model.addAttribute("admin", admin);

        List<Exam> exams = examService.getAllExams();
        model.addAttribute("exams", exams);

        Map<Long, List<Question>> examQuestions = new HashMap<>();
        for (Exam exam : exams) examQuestions.put(exam.getId(), questionService.getQuestionsByExam(exam.getId()));
        model.addAttribute("examQuestions", examQuestions);

        int totalQ = examQuestions.values().stream().mapToInt(List::size).sum();
        model.addAttribute("totalQuestions", totalQ);
        model.addAttribute("totalStudents", studentService.getAllStudents().size());
        return "admin-dashboard";
    }

    // ── Students ─────────────────────────────────────────────────────────────────

    @GetMapping("/students")
    public String studentsPage(Model model, HttpSession session) {
        String g = guardAdmin(session); if (g != null) return g;
        model.addAttribute("students", studentService.getAllStudents());
        return "admin-students";
    }

    // ── Admin Profile ─────────────────────────────────────────────────────────────

    @GetMapping("/profile")
    public String profilePage(Model model, HttpSession session) {
        String g = guardAdmin(session); if (g != null) return g;
        Admin admin = (Admin) session.getAttribute("admin");
        Admin fresh = adminService.getAdminById(admin.getId());
        model.addAttribute("admin", fresh);
        return "admin-profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String name,
                                @RequestParam(required = false) String currentPassword,
                                @RequestParam(required = false) String newPassword,
                                @RequestParam(required = false) String confirmPassword,
                                HttpSession session, Model model) {
        String g = guardAdmin(session); if (g != null) return g;

        Admin admin = (Admin) session.getAttribute("admin");
        Admin db = adminService.getAdminById(admin.getId());

        if (name != null && !name.trim().isEmpty()) db.setName(name.trim());

        if (currentPassword != null && !currentPassword.isEmpty()) {
            if (!db.getPassword().equals(currentPassword)) {
                model.addAttribute("admin", db);
                model.addAttribute("error", "Current password is incorrect.");
                return "admin-profile";
            }
            if (newPassword == null || newPassword.length() < 6) {
                model.addAttribute("admin", db);
                model.addAttribute("error", "New password must be at least 6 characters.");
                return "admin-profile";
            }
            if (!newPassword.equals(confirmPassword)) {
                model.addAttribute("admin", db);
                model.addAttribute("error", "New passwords do not match.");
                return "admin-profile";
            }
            db.setPassword(newPassword);
        }

        Admin updated = adminService.updateAdmin(db);
        session.setAttribute("admin", updated);
        model.addAttribute("admin", updated);
        model.addAttribute("success", "Profile updated successfully!");
        return "admin-profile";
    }

    // ── Create Exam ──────────────────────────────────────────────────────────────

    @GetMapping("/createExam")
    public String createExamPage(HttpSession session) {
        String g = guardAdmin(session); if (g != null) return g;
        return "create-exam";
    }

    @PostMapping("/createExam")
    public String createExam(Exam exam, HttpSession session, Model model) {
        String g = guardAdmin(session); if (g != null) return g;

        // Duplicate title check
        if (examService.examTitleExists(exam.getTitle())) {
            model.addAttribute("error", "An exam with the title \"" + exam.getTitle() + "\" already exists. Please use a different title.");
            model.addAttribute("formTitle", exam.getTitle());
            model.addAttribute("formDuration", exam.getDuration());
            return "create-exam";
        }

        examService.createExam(exam);
        return "create-exam-success";
    }

    // ── Add Question ─────────────────────────────────────────────────────────────

    @GetMapping("/addQuestion/{examId}")
    public String addQuestionPage(@PathVariable Long examId, Model model, HttpSession session) {
        String g = guardAdmin(session); if (g != null) return g;
        Exam exam = examService.getExam(examId);
        model.addAttribute("examId", examId);
        model.addAttribute("examTitle", exam != null ? exam.getTitle() : "");
        return "add-question";
    }

    @PostMapping("/addQuestion")
    public String addQuestion(Question question, @RequestParam Long examId, Model model, HttpSession session) {
        String g = guardAdmin(session); if (g != null) return g;
        Exam exam = examService.getExam(examId);

        // Duplicate question check within same exam
        if (questionService.questionExistsInExam(examId, question.getQuestionText())) {
            model.addAttribute("examId", examId);
            model.addAttribute("examTitle", exam != null ? exam.getTitle() : "");
            model.addAttribute("error", "This question already exists in the exam. Please add a different question.");
            model.addAttribute("formQuestion", question.getQuestionText());
            model.addAttribute("formOptionA", question.getOptionA());
            model.addAttribute("formOptionB", question.getOptionB());
            model.addAttribute("formOptionC", question.getOptionC());
            model.addAttribute("formOptionD", question.getOptionD());
            return "add-question";
        }

        question.setExam(exam);
        questionService.addQuestion(question);
        model.addAttribute("examId", examId);
        model.addAttribute("examTitle", exam != null ? exam.getTitle() : "");
        return "add-question-success";
    }

    // ── Delete ───────────────────────────────────────────────────────────────────

    @GetMapping("/deleteExam/{id}")
    public String deleteExam(@PathVariable Long id, HttpSession session) {
        String g = guardAdmin(session); if (g != null) return g;
        questionService.deleteByExamId(id);
        examService.deleteExam(id);
        return "redirect:/admin/admin-dashboard";
    }

    @GetMapping("/deleteQuestion/{id}")
    public String deleteQuestion(@PathVariable Long id, HttpSession session) {
        String g = guardAdmin(session); if (g != null) return g;
        questionService.deleteQuestion(id);
        return "redirect:/admin/admin-dashboard";
    }
}
