package com.ram.voixclient.service;

import com.ram.voixclient.entity.Categorie;
import com.ram.voixclient.entity.Idee;
import com.ram.voixclient.entity.JournalModeration;
import com.ram.voixclient.entity.MotInterdit;
import com.ram.voixclient.entity.StatutIdee;
import com.ram.voixclient.entity.Utilisateur;
import com.ram.voixclient.entity.Vote;
import com.ram.voixclient.repository.CategorieRepository;
import com.ram.voixclient.repository.IdeeRepository;
import com.ram.voixclient.repository.JournalModerationRepository;
import com.ram.voixclient.repository.MotInterditRepository;
import com.ram.voixclient.repository.VoteRepository;
import com.ram.voixclient.security.InputSecurity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IdeeService {

    private final IdeeRepository ideeRepository;
    private final CategorieRepository categorieRepository;
    private final MotInterditRepository motInterditRepository;
    private final VoteRepository voteRepository;
    private final JournalModerationRepository journalModerationRepository;
    private final NotificationService notificationService;

    public List<Idee> ideesPubliees() {
        return ideeRepository.findPublishedWithCategorie(StatutIdee.PUBLIEE);
    }

    public List<Idee> ideesPublieesParCategorie(Long categorieId) {
        Long id = InputSecurity.requirePositiveId(categorieId, "Categorie");
        return ideeRepository.findPublishedWithCategorieByCategorieId(StatutIdee.PUBLIEE, id);
    }

    public List<Idee> toutesLesIdees() {
        return ideeRepository.findAllByOrderByDateCreationDesc();
    }

    public List<Idee> ideesDuClient(Utilisateur utilisateur) {
        return ideeRepository.findByAuteurOrderByDateCreationDesc(utilisateur);
    }

    @Transactional
    public Idee soumettreIdee(String titre, String description, Long categorieId, Utilisateur auteur) {
        String titreValide = InputSecurity.requireText(titre, "Titre", 160);
        String descriptionValide = InputSecurity.requireText(description, "Description", 4000);
        Categorie categorie = categorieRepository.findById(InputSecurity.requirePositiveId(categorieId, "Categorie"))
                .orElseThrow(() -> new IllegalArgumentException("Categorie introuvable."));

        Idee idee = new Idee();
        idee.setTitre(titreValide);
        idee.setDescription(descriptionValide);
        idee.setAuteur(auteur);
        idee.setCategorie(categorie);
        idee.setDateCreation(LocalDateTime.now());
        idee.setDateMiseAJour(LocalDateTime.now());
        idee.setStatut(contientMotInterdit(titreValide + " " + descriptionValide)
                ? StatutIdee.BLOQUEE_AUTOMATIQUE
                : StatutIdee.PUBLIEE);

        Idee ideeEnregistree = ideeRepository.save(idee);
        notificationService.notifier(auteur, ideeEnregistree.getStatut() == StatutIdee.PUBLIEE
                ? "Votre idée \"" + titreValide + "\" a été publiée."
                : "Votre idée \"" + titreValide + "\" est en attente de vérification.");
        return ideeEnregistree;
    }

    @Transactional
    public void changerStatut(Long ideeId, StatutIdee nouveauStatut, Utilisateur admin) {
        if (nouveauStatut == null) {
            throw new IllegalArgumentException("Statut invalide.");
        }
        Idee idee = ideeRepository.findById(InputSecurity.requirePositiveId(ideeId, "Idee"))
                .orElseThrow(() -> new IllegalArgumentException("Idee introuvable."));

        StatutIdee ancienStatut = idee.getStatut();
        idee.setStatut(nouveauStatut);
        idee.setDateMiseAJour(LocalDateTime.now());
        ideeRepository.save(idee);

        JournalModeration journal = new JournalModeration();
        journal.setIdee(idee);
        journal.setAdmin(admin);
        journal.setAncienStatut(ancienStatut);
        journal.setNouveauStatut(nouveauStatut);
        journal.setCommentaire("Changement de statut par administrateur.");
        journal.setDateAction(LocalDateTime.now());
        journalModerationRepository.save(journal);

        if (idee.getAuteur() != null && ancienStatut != nouveauStatut) {
            notificationService.notifier(idee.getAuteur(),
                    "Le statut de votre idée \"" + idee.getTitre() + "\" est maintenant : " + nouveauStatut + ".");
        }
    }

    @Transactional
    public boolean basculerVote(Long ideeId, Utilisateur utilisateur) {
        Idee idee = ideeRepository.findById(InputSecurity.requirePositiveId(ideeId, "Idee"))
                .orElseThrow(() -> new IllegalArgumentException("Idee introuvable."));
        if (idee.getStatut() != StatutIdee.PUBLIEE) {
            throw new IllegalArgumentException("Vote non autorise pour cette idee.");
        }

        return voteRepository.findByUtilisateurAndIdee(utilisateur, idee)
                .map(vote -> {
                    voteRepository.delete(vote);
                    return false;
                })
                .orElseGet(() -> {
                    voteRepository.save(new Vote(utilisateur, idee));
                    return true;
                });
    }

    public boolean aVote(Utilisateur utilisateur, Idee idee) {
        return voteRepository.existsByUtilisateurAndIdee(utilisateur, idee);
    }

    public long nombreVotes(Idee idee) {
        return voteRepository.countByIdee(idee);
    }

    private boolean contientMotInterdit(String texte) {
        String normalise = InputSecurity.stripAccentsLower(texte);
        return motInterditRepository.findAll().stream()
                .map(MotInterdit::getMot)
                .map(InputSecurity::stripAccentsLower)
                .filter(mot -> !mot.isBlank())
                .anyMatch(normalise::contains);
    }
}
