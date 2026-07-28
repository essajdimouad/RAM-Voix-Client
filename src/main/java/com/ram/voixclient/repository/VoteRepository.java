package com.ram.voixclient.repository;

import com.ram.voixclient.entity.Idee;
import com.ram.voixclient.entity.Utilisateur;
import com.ram.voixclient.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    Optional<Vote> findByUtilisateurAndIdee(Utilisateur utilisateur, Idee idee);

    boolean existsByUtilisateurAndIdee(Utilisateur utilisateur, Idee idee);

    long countByIdee(Idee idee);
}
