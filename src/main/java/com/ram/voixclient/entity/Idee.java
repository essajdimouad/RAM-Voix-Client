package com.ram.voixclient.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Idee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 160)
    @Column(nullable = false)
    private String titre;

    @NotBlank
    @Size(max = 4000)
    @Column(nullable = false, length = 4000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutIdee statut;

    private LocalDateTime dateCreation;

    private LocalDateTime dateMiseAJour;

    @ManyToOne(fetch = FetchType.LAZY)
    private Utilisateur auteur;

    @ManyToOne(fetch = FetchType.LAZY)
    private Categorie categorie;

    @OneToMany(mappedBy = "idee")
    private List<Vote> votes = new ArrayList<>();

    @OneToMany(mappedBy = "idee")
    private List<Avis> avis = new ArrayList<>();

    public int getNombreVotes() {
        return votes == null ? 0 : votes.size();
    }
}
