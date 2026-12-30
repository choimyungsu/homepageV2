package com.j1it.site.controller;

import com.j1it.site.domain.Inquiry;
import com.j1it.site.mapper.InquiryMapper;
import com.j1it.site.service.SiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/inquiry")
@RequiredArgsConstructor
public class InquiryController {

    private final SiteService siteService;
    private final InquiryMapper inquiryMapper;
    private final PasswordEncoder passwordEncoder;

    private static final int PAGE_SIZE = 10;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page, Model model) {
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "CONTACT");
        int offset = Math.max(0, (page - 1) * PAGE_SIZE);
        List<Inquiry> items = inquiryMapper.search(null, null, PAGE_SIZE, offset);
        int total = inquiryMapper.countSearch(null, null);
        model.addAttribute("inquiries", items);
        model.addAttribute("page", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE)));
        return "public/inquiry";
    }

    @GetMapping("/new")
    public String form(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "CONTACT");
        return "public/inquiry-form";
    }

    @PostMapping
    public String create(@RequestParam String name,
                         @RequestParam(required = false) String contact,
                         @RequestParam(required = false) String email,
                         @RequestParam String title,
                         @RequestParam String content,
                         @RequestParam String password,
                         @RequestParam(defaultValue = "false") boolean secret) {
        if (name.isBlank() || title.isBlank() || password.isBlank()) {
            return "redirect:/inquiry/new?error=true";
        }
        Inquiry inq = new Inquiry();
        inq.setName(name.trim());
        inq.setContact(contact);
        inq.setEmail(email);
        inq.setTitle(title.trim());
        inq.setContent(content);
        inq.setSecret(secret);
        inq.setPasswordHash(passwordEncoder.encode(password));
        inq.setAnswered(false);
        inquiryMapper.insert(inq);
        return "redirect:/inquiry/" + inq.getId() + "?created=true";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Inquiry inq = inquiryMapper.findById(id);
        if (inq == null) return "redirect:/inquiry";
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "CONTACT");
        if (inq.isSecret()) {
            // never expose body on the verification page
            model.addAttribute("locked", true);
            model.addAttribute("inqId", id);
            model.addAttribute("inqTitle", inq.getTitle());
            return "public/inquiry-unlock";
        }
        model.addAttribute("inq", inq);
        model.addAttribute("locked", false);
        return "public/inquiry-detail";
    }

    @PostMapping("/{id}/unlock")
    public String unlock(@PathVariable Long id, @RequestParam String password, Model model) {
        Inquiry inq = inquiryMapper.findById(id);
        if (inq == null) return "redirect:/inquiry";
        if (!passwordEncoder.matches(password, inq.getPasswordHash())) {
            siteService.applyCommon(model);
            model.addAttribute("activeNav", "CONTACT");
            model.addAttribute("locked", true);
            model.addAttribute("inqId", id);
            model.addAttribute("inqTitle", inq.getTitle());
            model.addAttribute("error", "비밀번호가 일치하지 않습니다.");
            return "public/inquiry-unlock";
        }
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "CONTACT");
        model.addAttribute("inq", inq);
        model.addAttribute("locked", false);
        return "public/inquiry-detail";
    }
}
