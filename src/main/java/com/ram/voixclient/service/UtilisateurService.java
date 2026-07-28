package com.ram.voixclient.service;

import com.ram.voixclient.entity.Role;
import com.ram.voixclient.entity.Utilisateur;
import com.ram.voixclient.repository.UtilisateurRepository;
import com.ram.voixclient.security.InputSecurity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private static final long MAX_PHOTO_SIZE_BYTES = 512 * 1024;
    private static final Set<String> ALLOWED_PHOTO_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public Utilisateur inscrireClient(String nom, String email, String motDePasse) {
        String nomNormalise = InputSecurity.requireText(nom, "Nom", 120);
        String emailNormalise = InputSecurity.normalizeEmail(email);
        if (motDePasse == null || motDePasse.length() < 8 || motDePasse.length() > 128) {
            throw new IllegalArgumentException("Inscription impossible avec les informations fournies.");
        }
        if (utilisateurRepository.existsByEmail(emailNormalise)) {
            throw new IllegalArgumentException("Inscription impossible avec les informations fournies.");
        }

        Utilisateur utilisateur = Utilisateur.builder()
                .nom(nomNormalise)
                .email(emailNormalise)
                .motDePasse(passwordEncoder.encode(motDePasse))
                .role(Role.CLIENT)
                .actif(true)
                .dateCreation(LocalDateTime.now())
                .build();

        return utilisateurRepository.save(utilisateur);
    }

    public Utilisateur getByEmail(String email) {
        return utilisateurRepository.findByEmail(InputSecurity.normalizeEmail(email))
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
    }

    public List<Utilisateur> tousLesUtilisateurs() {
        return utilisateurRepository.findAll(Sort.by(Sort.Direction.DESC, "dateCreation"));
    }

    @Transactional
    public void changerActivationClient(Long utilisateurId, boolean actif) {
        Utilisateur utilisateur = utilisateurRepository.findById(InputSecurity.requirePositiveId(utilisateurId, "Utilisateur"))
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        if (utilisateur.getRole() != Role.CLIENT) {
            throw new IllegalArgumentException("Seuls les comptes clients peuvent etre bannis depuis cet ecran.");
        }

        utilisateur.setActif(actif);
        utilisateurRepository.save(utilisateur);
    }

    @Transactional
    public Utilisateur mettreAJourProfil(Utilisateur utilisateur, String nom, String prenom, MultipartFile photo) {
        utilisateur.setNom(InputSecurity.requireText(nom, "Nom", 120));
        utilisateur.setPrenom(InputSecurity.trimToNull(prenom));
        if (utilisateur.getPrenom() != null && utilisateur.getPrenom().length() > 80) {
            throw new IllegalArgumentException("Prenom invalide.");
        }

        if (photo != null && !photo.isEmpty()) {
            utilisateur.setPhotoDataUrl(toDataUrl(photo));
        }

        return utilisateurRepository.save(utilisateur);
    }

    private String toDataUrl(MultipartFile photo) {
        String contentType = photo.getContentType();
        if (contentType == null || !ALLOWED_PHOTO_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Photo invalide.");
        }
        if (photo.getSize() > MAX_PHOTO_SIZE_BYTES) {
            throw new IllegalArgumentException("Photo trop volumineuse.");
        }
        try {
            return "data:%s;base64,%s".formatted(contentType, Base64.getEncoder().encodeToString(photo.getBytes()));
        } catch (IOException exception) {
            throw new IllegalArgumentException("Photo invalide.");
        }
    }
}
