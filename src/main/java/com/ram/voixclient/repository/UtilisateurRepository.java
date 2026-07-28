package com.ram.voixclient.repository;

import com.ram.voixclient.entity.Role;
import com.ram.voixclient.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);

    List<Utilisateur> findByRole(Role role);
}
