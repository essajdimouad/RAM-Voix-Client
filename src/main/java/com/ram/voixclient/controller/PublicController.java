package com.ram.voixclient.controller;

import com.ram.voixclient.entity.Idee;
import com.ram.voixclient.entity.Utilisateur;
import com.ram.voixclient.repository.CategorieRepository;
import com.ram.voixclient.security.InputSecurity;
import com.ram.voixclient.service.IdeeService;
import com.ram.voixclient.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class PublicController {

    private final IdeeService ideeService;
    private final UtilisateurService utilisateurService;
    private final CategorieRepository categorieRepository;

    @GetMapping("/")
    public String index(Model model) {
        List<Idee> idees = ideeService.ideesPubliees();
        model.addAttribute("ideesRecentes", idees.stream().limit(3).toList());
        return "public/index";
    }

    @GetMapping("/idees")
    public String idees(@RequestParam(name = "q", required = false) String rechercheParam,
                        @RequestParam(name = "tri", required = false) String triParam,
                        @RequestParam(name = "categorie", required = false) Long categorieParam,
                        Authentication authentication,
                        Model model) {
        String recherche = normaliserRecherche(rechercheParam);
        String tri = "votes".equals(triParam) ? "votes" : "recent";
        Long categorieId = categorieParam != null && categorieParam > 0 ? categorieParam : null;

        List<Idee> idees = new ArrayList<>(categorieId == null
                ? ideeService.ideesPubliees()
                : ideeService.ideesPublieesParCategorie(categorieId));
        Map<Long, Long> voteCounts = idees.stream()
                .collect(Collectors.toMap(Idee::getId, ideeService::nombreVotes));
        if (!recherche.isBlank()) {
            idees.removeIf(idee -> !correspondALaRecherche(idee, recherche));
        }
        if ("votes".equals(tri)) {
            idees.sort(Comparator.comparingLong((Idee idee) -> voteCounts.getOrDefault(idee.getId(), 0L))
                    .reversed()
                    .thenComparing(Idee::getDateCreation, Comparator.nullsLast(Comparator.reverseOrder())));
        }

        model.addAttribute("idees", idees);
        model.addAttribute("voteCounts", voteCounts);
        model.addAttribute("votedIdeeIds", votesDuClientConnecte(authentication, idees));
        model.addAttribute("categories", categorieRepository.findAll(Sort.by(Sort.Direction.ASC, "nom")));
        model.addAttribute("recherche", recherche);
        model.addAttribute("tri", tri);
        model.addAttribute("categorieId", categorieId);
        return "public/idees";
    }

    private String normaliserRecherche(String recherche) {
        if (recherche == null) {
            return "";
        }
        String resultat = recherche.trim();
        return resultat.length() > 160 ? resultat.substring(0, 160) : resultat;
    }

    private boolean correspondALaRecherche(Idee idee, String recherche) {
        String rechercheNormalisee = InputSecurity.stripAccentsLower(recherche);
        return InputSecurity.stripAccentsLower(idee.getTitre()).contains(rechercheNormalisee)
                || InputSecurity.stripAccentsLower(idee.getDescription()).contains(rechercheNormalisee);
    }

    private Set<Long> votesDuClientConnecte(Authentication authentication, List<Idee> idees) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Set.of();
        }
        boolean client = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_CLIENT".equals(authority.getAuthority()));
        if (!client) {
            return Set.of();
        }
        Utilisateur utilisateur = utilisateurService.getByEmail(authentication.getName());
        return idees.stream()
                .filter(idee -> ideeService.aVote(utilisateur, idee))
                .map(Idee::getId)
                .collect(Collectors.toSet());
    }
}
