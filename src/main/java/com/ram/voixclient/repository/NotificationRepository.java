package com.ram.voixclient.repository;

import com.ram.voixclient.entity.Notification;
import com.ram.voixclient.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUtilisateurOrderByDateCreationDesc(Utilisateur utilisateur);

    List<Notification> findTop5ByUtilisateurOrderByDateCreationDesc(Utilisateur utilisateur);

    long countByUtilisateurAndLueFalse(Utilisateur utilisateur);
}
