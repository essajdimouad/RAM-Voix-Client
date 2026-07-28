package com.ram.voixclient.controller;

import com.ram.voixclient.service.UtilisateurService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UtilisateurService utilisateurService;

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        model.addAttribute("error", error != null);
        model.addAttribute("logout", logout != null);
        return "auth/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("form") RegisterForm form,
                                 BindingResult bindingResult,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("messageErreur", "Veuillez corriger les informations saisies.");
            return "auth/register";
        }

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Les mots de passe ne correspondent pas.");
            model.addAttribute("messageErreur", "Les mots de passe ne correspondent pas.");
            return "auth/register";
        }

        try {
            utilisateurService.inscrireClient(form.getNom(), form.getEmail(), form.getPassword());
            return "redirect:/login?registered";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("messageErreur", "Inscription impossible avec les informations fournies.");
            return "auth/register";
        }
    }

    @Data
    public static class RegisterForm {
        @NotBlank
        @Size(max = 120)
        private String nom;

        @Email
        @NotBlank
        @Size(max = 254)
        private String email;

        @NotBlank
        @Size(min = 8, max = 128)
        private String password;

        @NotBlank
        @Size(min = 8, max = 128)
        private String confirmPassword;
    }
}
