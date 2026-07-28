package com.ram.voixclient.repository;

import com.ram.voixclient.entity.Idee;
import com.ram.voixclient.entity.StatutIdee;
import com.ram.voixclient.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IdeeRepository extends JpaRepository<Idee, Long> {
    List<Idee> findByStatutOrderByDateCreationDesc(StatutIdee statut);

    @Query("select idee from Idee idee left join fetch idee.categorie where idee.statut = :statut order by idee.dateCreation desc")
    List<Idee> findPublishedWithCategorie(@Param("statut") StatutIdee statut);

    @Query("""
            select idee from Idee idee
            left join fetch idee.categorie
            where idee.statut = :statut
              and idee.categorie.id = :categorieId
            order by idee.dateCreation desc
            """)
    List<Idee> findPublishedWithCategorieByCategorieId(@Param("statut") StatutIdee statut,
                                                       @Param("categorieId") Long categorieId);

    List<Idee> findByAuteurOrderByDateCreationDesc(Utilisateur auteur);

    List<Idee> findAllByOrderByDateCreationDesc();

    long countByStatut(StatutIdee statut);
}
