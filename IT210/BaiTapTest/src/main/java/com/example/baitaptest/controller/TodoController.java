package com.example.baitaptest.controller;

import com.example.baitaptest.entity.Todo;
import com.example.baitaptest.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;



import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class TodoController {

    @Autowired
    private TodoRepository repo;

    @GetMapping("/")
    public String welcome() {
        return "welcome";
    }

    @PostMapping("/save-name")
    public String saveName(@RequestParam String name, Model model, HttpSession session) {
        if (name == null || name.trim().isEmpty()) {
            model.addAttribute("error", "Name cannot be empty!");
            return "welcome";
        }
        session.setAttribute("ownerName", name);
        return "redirect:/todos";
    }

    @GetMapping("/todos")
    public String list(Model model, HttpSession session) {
        if (session.getAttribute("ownerName") == null) {
            return "redirect:/";
        }
        model.addAttribute("todos", repo.findAll());
        return "todo/list";
    }

    @GetMapping("/add")
    public String showAdd(Model model, HttpSession session) {
        if (session.getAttribute("ownerName") == null) {
            return "redirect:/";
        }
        model.addAttribute("todo", new Todo());
        return "todo/add";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("todo") Todo todo,
                      BindingResult result,
                      RedirectAttributes ra,
                      HttpSession session) {

        if (session.getAttribute("ownerName") == null) {
            return "redirect:/";
        }

        if (result.hasErrors()) {
            return "todo/add";
        }

        repo.save(todo);
        ra.addFlashAttribute("msg", "Add success!");
        return "redirect:/todos";
    }

    @GetMapping("/edit/{id}")
    public String showEdit(@PathVariable Long id, Model model, HttpSession session) {
        if (session.getAttribute("ownerName") == null) {
            return "redirect:/";
        }

        Todo todo = repo.findById(id).orElse(null);
        if (todo == null) {
            return "redirect:/todos";
        }
        model.addAttribute("todo", todo);
        return "todo/edit";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("todo") Todo todo,
                         BindingResult result,
                         RedirectAttributes ra,
                         HttpSession session) {

        if (session.getAttribute("ownerName") == null) {
            return "redirect:/";
        }

        if (result.hasErrors()) {
            return "todo/edit";
        }

        repo.save(todo);
        ra.addFlashAttribute("msg", "Update success!");
        return "redirect:/todos";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra, HttpSession session) {
        if (session.getAttribute("ownerName") == null) {
            return "redirect:/";
        }
        repo.deleteById(id);
        ra.addFlashAttribute("msg", "Deleted!");
        return "redirect:/todos";
    }
}