package com.ram.voixclient.controller;

import com.ram.voixclient.entity.Categorie;
import com.ram.voixclient.entity.MotInterdit;
import com.ram.voixclient.entity.StatutIdee;
import com.ram.voixclient.entity.Utilisateur;
import com.ram.voixclient.repository.CategorieRepository;
import com.ram.voixclient.repository.MotInterditRepository;
import com.ram.voixclient.security.InputSecurity;
import com.ram.voixclient.service.AdminStatsService;
import com.ram.voixclient.service.IdeeService;
import com.ram.voixclient.service.UtilisateurService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AdminController {

    private final AdminStatsService adminStatsService;
    private final IdeeService ideeService;
    private final UtilisateurService utilisateurService;
    private final CategorieRepository categorieRepository;
    private final MotInterditRepository motInterditRepository;

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", adminStatsService.statistiques());
        model.addAttribute("idees", ideeService.toutesLesIdees());
        model.addAttribute("statuts", StatutIdee.values());
        model.addAttribute("statutForm", new StatutForm());
        return "admin/dashboard";
    }

    @GetMapping("/admin/statistiques")
    public String statistiques(Model model) {
        model.addAttribute("stats", adminStatsService.statistiques());
        model.addAttribute("topIdees", adminStatsService.ideesLesPlusVotees());
        model.addAttribute("statuts", StatutIdee.values());
        return "admin/statistiques";
    }

    @PostMapping("/admin/idees/statut")
    public String changerStatut(@Valid @ModelAttribute StatutForm form,
                                Authentication authentication) {
        Utilisateur admin = utilisateurService.getByEmail(authentication.getName());
        ideeService.changerStatut(form.getIdeeId(), form.getStatut(), admin);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categorieRepository.findAll());
        model.addAttribute("form", new CategorieForm());
        return "admin/categories";
    }

    @PostMapping("/admin/categories")
    public String creerCategorie(@Valid @ModelAttribute("form") CategorieForm form,
                                 BindingResult bindingResult,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categorieRepository.findAll());
            model.addAttribute("messageErreur", "Categorie invalide.");
            return "admin/categories";
        }
        String nom = InputSecurity.requireText(form.getNom(), "Nom", 80);
        String description = InputSecurity.trimToNull(form.getDescription());
        if (description != null && description.length() > 300) {
            model.addAttribute("categories", categorieRepository.findAll());
            model.addAttribute("messageErreur", "Description trop longue.");
            return "admin/categories";
        }
        if (!categorieRepository.existsByNomIgnoreCase(nom)) {
            categorieRepository.save(new Categorie(nom, description));
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/admin/categories/supprimer")
    public String supprimerCategorie(@Valid @ModelAttribute DeleteForm form) {
        categorieRepository.deleteById(InputSecurity.requirePositiveId(form.getId(), "Categorie"));
        return "redirect:/admin/categories";
    }

    @GetMapping("/admin/mots-interdits")
    public String motsInterdits(Model model) {
        model.addAttribute("mots", motInterditRepository.findAll());
        model.addAttribute("form", new MotInterditForm());
        return "admin/mots-interdits";
    }

    @GetMapping("/admin/utilisateurs")
    public String utilisateurs(Model model) {
        model.addAttribute("utilisateurs", utilisateurService.tousLesUtilisateurs());
        return "admin/utilisateurs";
    }

    @PostMapping("/admin/utilisateurs/statut")
    public String changerStatutUtilisateur(@Valid @ModelAttribute UserStatusForm form,
                                           Model model) {
        try {
            utilisateurService.changerActivationClient(form.getId(), form.isActif());
            return "redirect:/admin/utilisateurs";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("utilisateurs", utilisateurService.tousLesUtilisateurs());
            model.addAttribute("messageErreur", exception.getMessage());
            return "admin/utilisateurs";
        }
    }

    @PostMapping("/admin/mots-interdits")
    public String creerMotInterdit(@Valid @ModelAttribute("form") MotInterditForm form,
                                   BindingResult bindingResult,
                                   Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("mots", motInterditRepository.findAll());
            model.addAttribute("messageErreur", "Mot invalide.");
            return "admin/mots-interdits";
        }
        String mot = InputSecurity.requireText(form.getMot(), "Mot", 80);
        if (!motInterditRepository.existsByMotIgnoreCase(mot)) {
            motInterditRepository.save(new MotInterdit(mot));
        }
        return "redirect:/admin/mots-interdits";
    }

    @PostMapping("/admin/mots-interdits/supprimer")
    public String supprimerMotInterdit(@Valid @ModelAttribute DeleteForm form) {
        motInterditRepository.deleteById(InputSecurity.requirePositiveId(form.getId(), "Mot"));
        return "redirect:/admin/mots-interdits";
    }

    @Data
    public static class StatutForm {
        @NotNull
        @Positive
        private Long ideeId;

        @NotNull
        private StatutIdee statut;
    }

    @Data
    public static class CategorieForm {
        @NotBlank
        @Size(max = 80)
        private String nom;

        @Size(max = 300)
        private String description;
    }

    @Data
    public static class MotInterditForm {
        @NotBlank
        @Size(max = 80)
        private String mot;
    }

    @Data
    public static class DeleteForm {
        @NotNull
        @Positive
        private Long id;
    }

    @Data
    public static class UserStatusForm {
        @NotNull
        @Positive
        private Long id;

        private boolean actif;
    }
}
