package com.exam.onlineexam.controller;

import com.exam.onlineexam.model.Exam;
import com.exam.onlineexam.model.Question;
import com.exam.onlineexam.model.Student;
import com.exam.onlineexam.service.ExamService;
import com.exam.onlineexam.service.QuestionService;
import com.exam.onlineexam.service.ResultService;
import com.exam.onlineexam.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ExamController {

    @Autowired private ExamService examService;
    @Autowired private QuestionService questionService;
    @Autowired private StudentService studentService;
    @Autowired private ResultService resultService;

    // ── Dashboard ────────────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) return "redirect:/login";

        List<Exam> exams = examService.getAllExams();
        model.addAttribute("exams", exams);
        model.addAttribute("studentName", student.getName());

        // Pass set of already-attempted exam IDs so dashboard can mark them
        List<Long> attemptedIds = resultService.getResultsByStudent(student.getId())
                .stream().map(r -> r.getExamId()).toList();
        model.addAttribute("attemptedExamIds", attemptedIds);

        return "dashboard";
    }

    // ── Exam (with re-take guard) ─────────────────────────────────────────────────

    @GetMapping("/exam/{id}")
    public String startExam(@PathVariable Long id, Model model, HttpSession session) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) return "redirect:/login";

        // Block re-attempt
        if (resultService.hasAttempted(student.getId(), id)) {
            model.addAttribute("exams", examService.getAllExams());
            model.addAttribute("studentName", student.getName());
            List<Long> attemptedIds = resultService.getResultsByStudent(student.getId())
                    .stream().map(r -> r.getExamId()).toList();
            model.addAttribute("attemptedExamIds", attemptedIds);
            model.addAttribute("alreadyAttempted", true);
            model.addAttribute("attemptedExamTitle", examService.getExam(id) != null ? examService.getExam(id).getTitle() : "");
            return "dashboard";
        }

        List<Question> questions = questionService.getQuestionsByExam(id);
        model.addAttribute("questions", questions);
        model.addAttribute("student", student);
        model.addAttribute("examId", id);
        model.addAttribute("totalQuestions", questions.size());
        return "exam";
    }

    // ── Student Profile ──────────────────────────────────────────────────────────

    @GetMapping("/student/profile")
    public String profilePage(Model model, HttpSession session) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) return "redirect:/login";
        Student fresh = studentService.getStudentById(student.getId());
        model.addAttribute("student", fresh);
        return "profile";
    }

    @PostMapping("/student/profile")
    public String updateProfile(@RequestParam String name,
                                @RequestParam(required = false) String currentPassword,
                                @RequestParam(required = false) String newPassword,
                                @RequestParam(required = false) String confirmPassword,
                                HttpSession session, Model model) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) return "redirect:/login";

        Student db = studentService.getStudentById(student.getId());

        if (name != null && !name.trim().isEmpty()) db.setName(name.trim());

        if (currentPassword != null && !currentPassword.isEmpty()) {
            if (!db.getPassword().equals(currentPassword)) {
                model.addAttribute("student", db);
                model.addAttribute("error", "Current password is incorrect.");
                return "profile";
            }
            if (newPassword == null || newPassword.length() < 6) {
                model.addAttribute("student", db);
                model.addAttribute("error", "New password must be at least 6 characters.");
                return "profile";
            }
            if (!newPassword.equals(confirmPassword)) {
                model.addAttribute("student", db);
                model.addAttribute("error", "New passwords do not match.");
                return "profile";
            }
            db.setPassword(newPassword);
        }

        Student updated = studentService.updateStudent(db);
        session.setAttribute("student", updated);
        model.addAttribute("student", updated);
        model.addAttribute("success", "Profile updated successfully!");
        return "profile";
    }
}