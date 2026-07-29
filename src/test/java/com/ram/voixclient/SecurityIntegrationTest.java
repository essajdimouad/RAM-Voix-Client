package com.ram.voixclient;

import com.ram.voixclient.entity.Categorie;
import com.ram.voixclient.entity.Idee;
import com.ram.voixclient.entity.Role;
import com.ram.voixclient.entity.StatutIdee;
import com.ram.voixclient.entity.Utilisateur;
import com.ram.voixclient.entity.Vote;
import com.ram.voixclient.repository.CategorieRepository;
import com.ram.voixclient.repository.IdeeRepository;
import com.ram.voixclient.repository.JournalModerationRepository;
import com.ram.voixclient.repository.NotificationRepository;
import com.ram.voixclient.repository.UtilisateurRepository;
import com.ram.voixclient.repository.VoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private IdeeRepository ideeRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private JournalModerationRepository journalModerationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        notificationRepository.deleteAll();
        journalModerationRepository.deleteAll();
        voteRepository.deleteAll();
        ideeRepository.deleteAll();
        categorieRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    void fiveFailedLoginAttemptsAreAllowedAndNextIsBlocked() throws Exception {
        String email = "missing-login@example.invalid";
        for (int attempt = 0; attempt < 5; attempt++) {
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .with(remoteAddr("10.10.0.1"))
                            .param("email", "  " + email.toUpperCase() + "  ")
                            .param("password", "wrong-password"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login?error"));
        }

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .with(remoteAddr("10.10.0.1"))
                        .param("email", email)
                        .param("password", "wrong-password"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string(HttpHeaders.RETRY_AFTER, matchesPattern("[1-9][0-9]*")))
                .andExpect(forwardedUrl("/error"))
                .andExpect(request().attribute("rateLimitMessage", "Trop de tentatives de connexion ont été effectuées. Veuillez patienter avant de réessayer."))
                .andExpect(request().attribute("retryAfterSeconds", notNullValue()));

        mockMvc.perform(get("/error")
                        .requestAttr("jakarta.servlet.error.status_code", 429)
                        .requestAttr("retryAfterSeconds", 45)
                        .requestAttr("rateLimitMessage", "Trop de tentatives de connexion ont été effectuées. Veuillez patienter avant de réessayer."))
                .andExpect(status().isTooManyRequests())
                .andExpect(content().string(containsString("Trop de tentatives")))
                .andExpect(content().string(containsString("Trop de tentatives de connexion ont été effectuées. Veuillez patienter avant de réessayer.")))
                .andExpect(content().string(containsString("Veuillez réessayer dans 45 secondes.")))
                .andExpect(content().string(containsString("Retour à la connexion")))
                .andExpect(content().string(not(containsString(email))))
                .andExpect(content().string(not(containsString("wrong-password"))))
                .andExpect(content().string(not(containsString("10.10.0.1"))))
                .andExpect(content().string(not(containsString("login:"))))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("StackTrace"))));
    }

    @Test
    void successfulLoginWorksAndClearsFailureCounter() throws Exception {
        createUser("client-login@example.invalid", "ValidPassword123!", Role.CLIENT);

        for (int attempt = 0; attempt < 4; attempt++) {
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .with(remoteAddr("10.10.0.2"))
                            .param("email", "CLIENT-LOGIN@EXAMPLE.INVALID")
                            .param("password", "wrong-password"))
                    .andExpect(status().is3xxRedirection());
        }

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .with(remoteAddr("10.10.0.2"))
                        .param("email", " client-login@example.invalid ")
                        .param("password", "ValidPassword123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/client/dashboard"));

        for (int attempt = 0; attempt < 5; attempt++) {
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .with(remoteAddr("10.10.0.2"))
                            .param("email", "client-login@example.invalid")
                            .param("password", "wrong-password"))
                    .andExpect(status().is3xxRedirection());
        }
    }

    @Test
    void clientCannotAccessAdminEndpoint() throws Exception {
        mockMvc.perform(get("/admin/dashboard")
                        .with(user("client@example.invalid").roles("CLIENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void csrfProtectionRejectsStateChangingRequestWithoutToken() throws Exception {
        mockMvc.perform(post("/register")
                        .with(remoteAddr("10.10.0.3"))
                        .param("nom", "Client Test")
                        .param("email", "csrf@example.invalid")
                        .param("password", "ValidPassword123!"))
                .andExpect(status().isForbidden());
    }

    @Test
    void publicHomePageRendersRecentPublishedIdeas() throws Exception {
        Utilisateur client = createUser("home-client@example.invalid", "ValidPassword123!", Role.CLIENT);
        Categorie categorie = categorieRepository.save(new Categorie("Experience client", "Ameliorer le parcours client."));
        Idee idee = new Idee();
        idee.setTitre("Suivi des bagages en temps reel");
        idee.setDescription("Permettre au client de suivre ses bagages depuis son espace.");
        idee.setAuteur(client);
        idee.setCategorie(categorie);
        idee.setStatut(StatutIdee.PUBLIEE);
        idee.setDateCreation(LocalDateTime.now());
        idee.setDateMiseAJour(LocalDateTime.now());
        ideeRepository.save(idee);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Proposez vos idées")))
                .andExpect(content().string(containsString("Suivi des bagages en temps reel")))
                .andExpect(content().string(containsString("Catégorie renseignée")));
    }

    @Test
    void publicIdeasSupportSearchAndCategoryFilter() throws Exception {
        Utilisateur client = createUser("filter-client@example.invalid", "ValidPassword123!", Role.CLIENT);
        Categorie bagages = categorieRepository.save(new Categorie("Bagages", "Services bagages"));
        Categorie digital = categorieRepository.save(new Categorie("Digital", "Services en ligne"));

        Idee ideeBagages = new Idee();
        ideeBagages.setTitre("Suivi des bagages en temps reel");
        ideeBagages.setDescription("Afficher la position des bagages apres l'arrivee.");
        ideeBagages.setAuteur(client);
        ideeBagages.setCategorie(bagages);
        ideeBagages.setStatut(StatutIdee.PUBLIEE);
        ideeBagages.setDateCreation(LocalDateTime.now());
        ideeBagages.setDateMiseAJour(LocalDateTime.now());
        ideeRepository.save(ideeBagages);

        Idee ideeDigital = new Idee();
        ideeDigital.setTitre("Ameliorer la connexion wifi");
        ideeDigital.setDescription("Simplifier l'acces au wifi a bord.");
        ideeDigital.setAuteur(client);
        ideeDigital.setCategorie(digital);
        ideeDigital.setStatut(StatutIdee.PUBLIEE);
        ideeDigital.setDateCreation(LocalDateTime.now().minusDays(1));
        ideeDigital.setDateMiseAJour(LocalDateTime.now().minusDays(1));
        ideeRepository.save(ideeDigital);

        mockMvc.perform(get("/idees")
                        .param("q", "bagages")
                        .param("categorie", bagages.getId().toString())
                        .param("tri", "votes"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Suivi des bagages en temps reel")))
                .andExpect(content().string(containsString("Bagages")))
                .andExpect(content().string(not(containsString("Ameliorer la connexion wifi"))));
    }

    @Test
    void protectedWriteEndpointIsRateLimited() throws Exception {
        Utilisateur utilisateur = createUser("writer@example.invalid", "ValidPassword123!", Role.CLIENT);
        Categorie categorie = categorieRepository.save(new Categorie("Digital", "Services en ligne"));
        Idee idee = new Idee();
        idee.setTitre("Ameliorer le parcours digital");
        idee.setDescription("Suggestion valide pour le parcours client.");
        idee.setAuteur(utilisateur);
        idee.setCategorie(categorie);
        idee.setStatut(StatutIdee.PUBLIEE);
        idee.setDateCreation(LocalDateTime.now());
        idee.setDateMiseAJour(LocalDateTime.now());
        idee = ideeRepository.save(idee);

        mockMvc.perform(post("/client/idees/vote")
                        .with(csrf())
                        .with(remoteAddr("10.10.0.4"))
                        .with(user("writer@example.invalid").roles("CLIENT"))
                        .param("ideeId", idee.getId().toString()))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/client/idees/vote")
                        .with(csrf())
                        .with(remoteAddr("10.10.0.4"))
                        .with(user("writer@example.invalid").roles("CLIENT"))
                        .param("ideeId", idee.getId().toString()))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string(HttpHeaders.RETRY_AFTER, notNullValue()))
                .andExpect(forwardedUrl("/error"))
                .andExpect(request().attribute("rateLimitMessage", "Trop de requêtes ont été effectuées. Veuillez patienter avant de réessayer."))
                .andExpect(request().attribute("retryAfterSeconds", notNullValue()));
    }

    @Test
    void clientDashboardRendersVoteStateAndCount() throws Exception {
        Utilisateur utilisateur = createUser("voter@example.invalid", "ValidPassword123!", Role.CLIENT);
        Categorie categorie = categorieRepository.save(new Categorie("Digital", "Services en ligne"));
        Idee idee = new Idee();
        idee.setTitre("Ameliorer le vote client");
        idee.setDescription("Afficher clairement le vote de l'utilisateur.");
        idee.setAuteur(utilisateur);
        idee.setCategorie(categorie);
        idee.setStatut(StatutIdee.PUBLIEE);
        idee.setDateCreation(LocalDateTime.now());
        idee.setDateMiseAJour(LocalDateTime.now());
        idee = ideeRepository.save(idee);
        voteRepository.save(new Vote(utilisateur, idee));

        mockMvc.perform(get("/client/dashboard")
                        .with(user("voter@example.invalid").roles("CLIENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ameliorer le vote client")))
                .andExpect(content().string(containsString("Annuler mon vote")))
                .andExpect(content().string(containsString("1")));
    }

    @Test
    void adminStatusChangeCreatesClientNotificationAndClientCanMarkItRead() throws Exception {
        Utilisateur client = createUser("notify-client@example.invalid", "ValidPassword123!", Role.CLIENT);
        createUser("notify-admin@example.invalid", "ValidPassword123!", Role.ADMIN);
        Categorie categorie = categorieRepository.save(new Categorie("Digital", "Services en ligne"));
        Idee idee = new Idee();
        idee.setTitre("Suivi notification");
        idee.setDescription("Informer le client quand le statut change.");
        idee.setAuteur(client);
        idee.setCategorie(categorie);
        idee.setStatut(StatutIdee.PUBLIEE);
        idee.setDateCreation(LocalDateTime.now());
        idee.setDateMiseAJour(LocalDateTime.now());
        idee = ideeRepository.save(idee);

        mockMvc.perform(post("/admin/idees/statut")
                        .with(csrf())
                        .with(user("notify-admin@example.invalid").roles("ADMIN"))
                        .param("ideeId", idee.getId().toString())
                        .param("statut", StatutIdee.ARCHIVEE.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        mockMvc.perform(get("/client/dashboard")
                        .with(user("notify-client@example.invalid").roles("CLIENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Notifications")))
                .andExpect(content().string(containsString("1 non lue(s)")))
                .andExpect(content().string(containsString("Le statut de votre idée")))
                .andExpect(content().string(containsString("ARCHIVEE")));

        mockMvc.perform(post("/client/notifications/lire")
                        .with(csrf())
                        .with(remoteAddr("10.10.0.8"))
                        .with(user("notify-client@example.invalid").roles("CLIENT")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/client/dashboard"));

        mockMvc.perform(get("/client/dashboard")
                        .with(user("notify-client@example.invalid").roles("CLIENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("1 non lue(s)"))));
    }

    @Test
    void clientCanUpdateProfileNameFirstnameAndPhoto() throws Exception {
        createUser("profile@example.invalid", "ValidPassword123!", Role.CLIENT);
        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "avatar.png",
                "image/png",
                new byte[]{1, 2, 3, 4});

        mockMvc.perform(get("/client/profil")
                        .with(user("profile@example.invalid").roles("CLIENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Modifier mes informations")));

        mockMvc.perform(multipart("/client/profil")
                        .file(photo)
                        .with(csrf())
                        .with(remoteAddr("10.10.0.9"))
                        .with(user("profile@example.invalid").roles("CLIENT"))
                        .param("nom", "Essajdi")
                        .param("prenom", "Mouad"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/client/profil"));

        mockMvc.perform(get("/client/dashboard")
                        .with(user("profile@example.invalid").roles("CLIENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bonjour, Mouad Essajdi")))
                .andExpect(content().string(containsString("data:image/png;base64")));
    }

    @Test
    void adminCanViewUsersPageAndClientCannot() throws Exception {
        createUser("admin-users@example.invalid", "ValidPassword123!", Role.ADMIN);
        createUser("client-users@example.invalid", "ValidPassword123!", Role.CLIENT);

        mockMvc.perform(get("/admin/utilisateurs")
                        .with(user("admin-users@example.invalid").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Utilisateurs")))
                .andExpect(content().string(containsString("admin-users@example.invalid")))
                .andExpect(content().string(containsString("client-users@example.invalid")));

        mockMvc.perform(get("/admin/utilisateurs")
                        .with(user("client-users@example.invalid").roles("CLIENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminStatisticsPageRenders() throws Exception {
        Utilisateur client = createUser("stats-client@example.invalid", "ValidPassword123!", Role.CLIENT);
        createUser("stats-admin@example.invalid", "ValidPassword123!", Role.ADMIN);
        Categorie categorie = categorieRepository.save(new Categorie("Digital", "Services en ligne"));
        Idee idee = new Idee();
        idee.setTitre("Statistiques des idees");
        idee.setDescription("Verifier que la page statistiques s'affiche correctement.");
        idee.setAuteur(client);
        idee.setCategorie(categorie);
        idee.setStatut(StatutIdee.PUBLIEE);
        idee.setDateCreation(LocalDateTime.now());
        idee.setDateMiseAJour(LocalDateTime.now());
        idee = ideeRepository.save(idee);
        voteRepository.save(new Vote(client, idee));

        mockMvc.perform(get("/admin/statistiques")
                        .with(user("stats-admin@example.invalid").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Statistiques")))
                .andExpect(content().string(containsString("Statistiques des idees")))
                .andExpect(content().string(containsString("PUBLIEE")))
                .andExpect(content().string(containsString("1 vote(s)")));
    }

    @Test
    void ordinaryTooManyRequestsPageWorksWithoutRemainingDuration() throws Exception {
        mockMvc.perform(get("/error")
                        .requestAttr("jakarta.servlet.error.status_code", 429))
                .andExpect(status().isTooManyRequests())
                .andExpect(content().string(containsString("Trop de tentatives")))
                .andExpect(content().string(containsString("Vous avez effectué trop de tentatives. Pour des raisons de sécurité, votre accès est temporairement bloqué.")))
                .andExpect(content().string(containsString("Veuillez patienter quelques instants avant de réessayer.")))
                .andExpect(content().string(containsString("Retour à la connexion")))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("StackTrace"))))
                .andExpect(content().string(not(containsString("login:"))));
    }

    private Utilisateur createUser(String email, String password, Role role) {
        Utilisateur utilisateur = Utilisateur.builder()
                .nom("Client Test")
                .email(email)
                .motDePasse(passwordEncoder.encode(password))
                .role(role)
                .actif(true)
                .dateCreation(LocalDateTime.now())
                .build();
        return utilisateurRepository.save(utilisateur);
    }

    private RequestPostProcessor remoteAddr(String remoteAddr) {
        return request -> {
            request.setRemoteAddr(remoteAddr);
            return request;
        };
    }
}
