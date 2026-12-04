package com.example.dgnl1.controller;

import com.example.dgnl1.entity.Artifact;
import com.example.dgnl1.service.ArtifactService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class ArtifactController {
    private final ArtifactService artifactService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("artifacts", artifactService.getAllArtifacts());
        return "list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("artifact", new Artifact());
        return "form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute
                       Artifact artifact,
                       BindingResult result) {
        if (result.hasErrors()) {
            return "form";
        }
        artifactService.save(artifact);
        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String edit(Model model, @PathVariable Long id) {
        model.addAttribute("artifact", artifactService.findById(id));
        return "form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        artifactService.deleteById(id);
        return "redirect:/";
    }
}
