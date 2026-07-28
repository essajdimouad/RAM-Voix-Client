package com.ram.voixclient.config;

import com.ram.voixclient.entity.Categorie;
import com.ram.voixclient.entity.MotInterdit;
import com.ram.voixclient.entity.Role;
import com.ram.voixclient.entity.Utilisateur;
import com.ram.voixclient.repository.CategorieRepository;
import com.ram.voixclient.repository.MotInterditRepository;
import com.ram.voixclient.repository.UtilisateurRepository;
import com.ram.voixclient.security.InputSecurity;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final CategorieRepository categorieRepository;
    private final MotInterditRepository motInterditRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminInitializationProperties adminProperties;

    @Override
    public void run(String... args) {
        creerAdmin();
        creerCategoriesInitiales();
        creerMotsInterditsInitiaux();
    }

    private void creerAdmin() {
        if (!adminProperties.initializationEnabled()) {
            return;
        }

        String adminEmail = InputSecurity.normalizeEmail(adminProperties.email());
        String initialPassword = adminProperties.initialPassword();
        if (initialPassword == null || initialPassword.length() < 12 || initialPassword.isBlank()) {
            throw new IllegalStateException("ADMIN_INITIAL_PASSWORD doit etre defini avec une valeur forte.");
        }

        if (utilisateurRepository.existsByEmail(adminEmail)) {
            log.info("Initial admin account already exists; leaving password unchanged.");
            return;
        }

        Utilisateur admin = Utilisateur.builder()
                .nom("Administrateur RAM")
                .email(adminEmail)
                .motDePasse(passwordEncoder.encode(initialPassword))
                .role(Role.ADMIN)
                .actif(true)
                .dateCreation(LocalDateTime.now())
                .build();
        utilisateurRepository.save(admin);
        log.info("Initial admin account created from environment configuration.");
    }

    private void creerCategoriesInitiales() {
        List<Categorie> categories = List.of(
                new Categorie("Experience aeroport", "Parcours client dans les aeroports."),
                new Categorie("Experience a bord", "Confort, service et equipage."),
                new Categorie("Digital", "Site web, application mobile et services en ligne."),
                new Categorie("Bagages", "Gestion et suivi des bagages.")
        );

        categories.stream()
                .filter(categorie -> !categorieRepository.existsByNomIgnoreCase(categorie.getNom()))
                .forEach(categorieRepository::save);
    }

    private void creerMotsInterditsInitiaux() {
        List.of("insulte", "haine", "violence").stream()
                .filter(mot -> !motInterditRepository.existsByMotIgnoreCase(mot))
                .map(MotInterdit::new)
                .forEach(motInterditRepository::save);
    }
}
