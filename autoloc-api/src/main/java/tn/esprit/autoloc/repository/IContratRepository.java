package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    @Query("select c from Contrat c where c.dateSignature between :debut and :fin")
    List<Contrat> chercherSignesEntre(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}