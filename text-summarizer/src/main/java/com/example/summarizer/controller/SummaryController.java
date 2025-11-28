package com.example.summarizer.controller;

import com.example.summarizer.model.SummaryEntity;
import com.example.summarizer.repository.SummaryRepository;
import com.example.summarizer.service.GeminiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class SummaryController {

    private final GeminiService geminiService;
    private final SummaryRepository repository;

    public SummaryController(GeminiService geminiService, SummaryRepository repository) {
        this.geminiService = geminiService;
        this.repository = repository;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/summarize")
    public String summarize(@RequestParam("text") String text, Model model) {
        if (text == null || text.isBlank()) {
            model.addAttribute("error", "Insira um texto para resumir.");
            return "index";
        }

        String summary = geminiService.summarizeWithGemini(text);
        SummaryEntity s = new SummaryEntity(text, summary);
        repository.save(s);

        model.addAttribute("summary", summary);
        model.addAttribute("original", text);
        model.addAttribute("id", s.getId());
        return "result";
    }

    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("items", repository.findAll());
        return "history";
    }
}
