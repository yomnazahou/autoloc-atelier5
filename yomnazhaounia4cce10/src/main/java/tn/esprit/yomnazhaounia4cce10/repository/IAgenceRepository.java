package tn.esprit.yomnazhaounia4cce10.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.yomnazhaounia4cce10.domain.Agence;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    List<Agence> getByVilleAndAdresse(String ville, String adresse);

    List<Agence> findByVille(String ville);

    List<Agence> findAllByNom(String nom);

    Agence findByNom(String nom);
}