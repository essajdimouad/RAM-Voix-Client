package com.ram.voixclient.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String nom;

    @Size(max = 80)
    @Column(length = 80)
    private String prenom;

    @Email
    @NotBlank
    @Size(max = 254)
    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private boolean actif;

    private LocalDateTime dateCreation;

    // A data URL is text. @Lob maps String to PostgreSQL OID, which requires a transaction to read.
    @Column(columnDefinition = "TEXT")
    private String photoDataUrl;

    @OneToMany(mappedBy = "auteur")
    @Builder.Default
    private List<Idee> idees = new ArrayList<>();

    public String getNomAffichage() {
        if (prenom == null || prenom.isBlank()) {
            return nom;
        }
        return prenom + " " + nom;
    }
}
