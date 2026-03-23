package com.exam.onlineexam.controller;

import com.exam.onlineexam.model.Question;
import com.exam.onlineexam.model.Result;
import com.exam.onlineexam.service.QuestionService;
import com.exam.onlineexam.service.ResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class ResultController {

    @Autowired
    private ResultService resultService;

    @Autowired
    private QuestionService questionService;

    @PostMapping("/submitExam")
    public String submitExam(@RequestParam Long studentId,
                             @RequestParam Long examId,
                             @RequestParam Map<String, String> answers,
                             Model model) {

        List<Question> questions = questionService.getQuestionsByExam(examId);
        int total = questions.size();
        int score = 0;

        for (Question q : questions) {
            String selected = answers.get(String.valueOf(q.getId()));
            if (selected != null && selected.trim().equalsIgnoreCase(q.getCorrectAnswer().trim())) {
                score++;
            }
        }

        Result result = new Result();
        result.setStudentId(studentId);
        result.setExamId(examId);
        result.setScore(score);
        resultService.saveResult(result);

        int percentage = total > 0 ? (score * 100 / total) : 0;

        model.addAttribute("score", score);
        model.addAttribute("totalQuestions", total);
        model.addAttribute("percentage", percentage);

        return "result";
    }
}