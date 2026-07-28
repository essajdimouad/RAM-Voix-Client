package com.ram.voixclient.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class JournalModeration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private StatutIdee ancienStatut;

    @Enumerated(EnumType.STRING)
    private StatutIdee nouveauStatut;

    @Size(max = 500)
    private String commentaire;

    private LocalDateTime dateAction;

    @ManyToOne(fetch = FetchType.LAZY)
    private Utilisateur admin;

    @ManyToOne(fetch = FetchType.LAZY)
    private Idee idee;
}
