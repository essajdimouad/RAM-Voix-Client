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
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class InformationVol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 12)
    @Pattern(regexp = "^[A-Z0-9 -]*$")
    @Column(length = 12)
    private String numeroVol;

    @Size(max = 80)
    @Column(length = 80)
    private String aeroportDepart;

    @Size(max = 80)
    @Column(length = 80)
    private String aeroportArrivee;

    @PastOrPresent
    private LocalDate dateVol;

    @Enumerated(EnumType.STRING)
    private ClasseVoyage classeVoyage;

    @ManyToOne(fetch = FetchType.LAZY)
    private Idee idee;
}
