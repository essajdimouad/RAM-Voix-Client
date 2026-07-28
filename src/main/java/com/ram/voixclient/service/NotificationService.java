package com.ram.voixclient.service;

import com.ram.voixclient.entity.Notification;
import com.ram.voixclient.entity.Utilisateur;
import com.ram.voixclient.repository.NotificationRepository;
import com.ram.voixclient.security.InputSecurity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public List<Notification> notificationsDuClient(Utilisateur utilisateur) {
        return notificationRepository.findTop5ByUtilisateurOrderByDateCreationDesc(utilisateur);
    }

    public long nombreNonLues(Utilisateur utilisateur) {
        return notificationRepository.countByUtilisateurAndLueFalse(utilisateur);
    }

    @Transactional
    public void notifier(Utilisateur utilisateur, String message) {
        if (utilisateur == null) {
            return;
        }

        Notification notification = new Notification();
        notification.setUtilisateur(utilisateur);
        notification.setMessage(InputSecurity.requireText(message, "Notification", 500));
        notification.setLue(false);
        notification.setDateCreation(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    @Transactional
    public void marquerCommeLues(Utilisateur utilisateur) {
        notificationRepository.findByUtilisateurOrderByDateCreationDesc(utilisateur).forEach(notification -> {
            if (!notification.isLue()) {
                notification.setLue(true);
                notificationRepository.save(notification);
            }
        });
    }
}
