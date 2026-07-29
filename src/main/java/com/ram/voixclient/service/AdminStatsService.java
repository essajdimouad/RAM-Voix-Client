package com.ram.voixclient.service;

import com.ram.voixclient.entity.Role;
import com.ram.voixclient.entity.StatutIdee;
import com.ram.voixclient.entity.Idee;
import com.ram.voixclient.repository.CategorieRepository;
import com.ram.voixclient.repository.IdeeRepository;
import com.ram.voixclient.repository.MotInterditRepository;
import com.ram.voixclient.repository.UtilisateurRepository;
import com.ram.voixclient.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminStatsService {

    private final IdeeRepository ideeRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CategorieRepository categorieRepository;
    private final MotInterditRepository motInterditRepository;
    private final VoteRepository voteRepository;

    public Map<String, Object> statistiques() {
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalIdees", ideeRepository.count());
        stats.put("totalClients", utilisateurRepository.countByRole(Role.CLIENT));
        stats.put("totalCategories", categorieRepository.count());
        stats.put("totalMotsInterdits", motInterditRepository.count());

        Map<StatutIdee, Long> parStatut = new EnumMap<>(StatutIdee.class);
        for (StatutIdee statut : StatutIdee.values()) {
            parStatut.put(statut, ideeRepository.countByStatut(statut));
        }
        stats.put("parStatut", parStatut);
        stats.put("ideesPubliees", parStatut.get(StatutIdee.PUBLIEE));
        stats.put("ideesRefusees", parStatut.get(StatutIdee.REFUSEE));
        stats.put("statuts", parStatut.entrySet().stream()
                .map(entry -> new StatutStat(entry.getKey().name(), entry.getValue()))
                .toList());
        return stats;
    }

    public List<IdeeVoteStat> ideesLesPlusVotees() {
        return ideeRepository.findAllByOrderByDateCreationDesc().stream()
                .map(idee -> new IdeeVoteStat(idee, voteRepository.countByIdee(idee)))
                .sorted(Comparator.comparingLong(IdeeVoteStat::votes).reversed()
                        .thenComparing(stat -> stat.idee().getDateCreation(), Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .toList();
    }

    public record IdeeVoteStat(Idee idee, long votes) {
    }

    public record StatutStat(String libelle, long total) {
    }
}
