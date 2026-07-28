package com.ram.voixclient.controller;

import com.ram.voixclient.entity.Utilisateur;
import com.ram.voixclient.repository.CategorieRepository;
import com.ram.voixclient.service.IdeeService;
import com.ram.voixclient.service.NotificationService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class ClientController {

    private final IdeeService ideeService;
    private final UtilisateurService utilisateurService;
    private final CategorieRepository categorieRepository;
    private final NotificationService notificationService;

    @GetMapping("/client/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Utilisateur client = utilisateurService.getByEmail(authentication.getName());
        List<com.ram.voixclient.entity.Idee> ideesPubliees = ideeService.ideesPubliees();
        model.addAttribute("client", client);
        model.addAttribute("mesIdees", ideeService.ideesDuClient(client));
        model.addAttribute("idees", ideesPubliees);
        model.addAttribute("voteCounts", ideesPubliees.stream()
                .collect(Collectors.toMap(com.ram.voixclient.entity.Idee::getId, ideeService::nombreVotes)));
        model.addAttribute("votedIdeeIds", ideesPubliees.stream()
                .filter(idee -> ideeService.aVote(client, idee))
                .map(com.ram.voixclient.entity.Idee::getId)
                .collect(Collectors.toSet()));
        model.addAttribute("notifications", notificationService.notificationsDuClient(client));
        model.addAttribute("notificationsNonLues", notificationService.nombreNonLues(client));
        return "client/dashboard";
    }

    @GetMapping("/client/nouvelle-idee")
    public String nouvelleIdee(Model model) {
        model.addAttribute("categories", categorieRepository.findAll());
        model.addAttribute("form", new IdeeForm());
        return "client/nouvelle-idee";
    }

    @GetMapping("/client/profil")
    public String profil(Authentication authentication, Model model) {
        Utilisateur client = utilisateurService.getByEmail(authentication.getName());
        model.addAttribute("client", client);
        model.addAttribute("form", ProfilForm.from(client));
        return "client/profil";
    }

    @PostMapping("/client/profil")
    public String mettreAJourProfil(@Valid @ModelAttribute("form") ProfilForm form,
                                    BindingResult bindingResult,
                                    @RequestParam(required = false) MultipartFile photo,
                                    Authentication authentication,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        Utilisateur client = utilisateurService.getByEmail(authentication.getName());
        if (bindingResult.hasErrors()) {
            model.addAttribute("client", client);
            model.addAttribute("messageErreur", "Veuillez corriger les informations saisies.");
            return "client/profil";
        }
        try {
            utilisateurService.mettreAJourProfil(client, form.getNom(), form.getPrenom(), photo);
            redirectAttributes.addFlashAttribute("profilMessage", "Votre profil a été mis à jour.");
            return "redirect:/client/profil";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("client", client);
            model.addAttribute("messageErreur", "Profil impossible à mettre à jour avec ces informations.");
            return "client/profil";
        }
    }

    @PostMapping("/client/idees")
    public String creerIdee(@Valid @ModelAttribute("form") IdeeForm form,
                            BindingResult bindingResult,
                            Model model,
                            Authentication authentication) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categorieRepository.findAll());
            model.addAttribute("messageErreur", "Veuillez corriger les informations saisies.");
            return "client/nouvelle-idee";
        }
        Utilisateur client = utilisateurService.getByEmail(authentication.getName());
        ideeService.soumettreIdee(form.getTitre(), form.getDescription(), form.getCategorieId(), client);
        return "redirect:/client/dashboard";
    }

    private String destinationApresVote(VoteForm form) {
        if ("/idees".equals(form.getReturnTo())) {
            UriComponentsBuilder destination = UriComponentsBuilder.fromPath("/idees");
            if (form.getRecherche() != null && !form.getRecherche().isBlank()) {
                String recherche = form.getRecherche().trim();
                destination.queryParam("q", recherche.length() > 160 ? recherche.substring(0, 160) : recherche);
            }
            if ("votes".equals(form.getTri())) {
                destination.queryParam("tri", "votes");
            }
            if (form.getCategorieId() != null && form.getCategorieId() > 0) {
                destination.queryParam("categorie", form.getCategorieId());
            }
            return destination.toUriString();
        }
        return "/client/dashboard";
    }

    @PostMapping("/client/notifications/lire")
    public String marquerNotificationsCommeLues(Authentication authentication) {
        Utilisateur client = utilisateurService.getByEmail(authentication.getName());
        notificationService.marquerCommeLues(client);
        return "redirect:/client/dashboard";
    }

    @PostMapping("/client/idees/vote")
    public String voter(@Valid @ModelAttribute VoteForm form,
                        Authentication authentication,
                        RedirectAttributes redirectAttributes) {
        Utilisateur client = utilisateurService.getByEmail(authentication.getName());
        boolean voteAjoute = ideeService.basculerVote(form.getIdeeId(), client);
        redirectAttributes.addFlashAttribute("voteMessage", voteAjoute
                ? "Votre vote a été enregistré."
                : "Votre vote a été annulé.");
        return "redirect:" + destinationApresVote(form);
    }

    @Data
    public static class IdeeForm {
        @NotBlank
        @Size(max = 160)
        private String titre;

        @NotBlank
        @Size(max = 4000)
        private String description;

        @NotNull
        @Positive
        private Long categorieId;
    }

    @Data
    public static class VoteForm {
        @NotNull
        @Positive
        private Long ideeId;

        private String returnTo;

        private String recherche;

        private String tri;

        private Long categorieId;
    }

    @Data
    public static class ProfilForm {
        @NotBlank
        @Size(max = 120)
        private String nom;

        @Size(max = 80)
        private String prenom;

        static ProfilForm from(Utilisateur utilisateur) {
            ProfilForm form = new ProfilForm();
            form.setNom(utilisateur.getNom());
            form.setPrenom(utilisateur.getPrenom());
            return form;
        }
    }
}
