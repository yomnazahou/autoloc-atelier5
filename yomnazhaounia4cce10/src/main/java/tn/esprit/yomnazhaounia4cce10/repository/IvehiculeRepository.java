package tn.esprit.yomnazhaounia4cce10.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.yomnazhaounia4cce10.domain.CategorieVehicule;
import tn.esprit.yomnazhaounia4cce10.domain.StatutVehicule;
import tn.esprit.yomnazhaounia4cce10.domain.Vehicule;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.NbVehiculesAgenceDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IvehiculeRepository extends JpaRepository<Vehicule, Long> {

    // ---------- Keywords ----------
    // K1
    List<Vehicule> findByMarque(String marque);

    // K2
    List<Vehicule> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    // K3
    List<Vehicule> findByTarifJournalierBetweenOrderByTarifJournalierAsc(BigDecimal min, BigDecimal max);

    // K4
    List<Vehicule> findByModeleContainingIgnoreCase(String motCle);

    // K5
    List<Vehicule> findByCategorieIn(List<CategorieVehicule> categories);

    // K6
    boolean existsByImmatriculation(String immatriculation);

    // K7
    long countByStatut(StatutVehicule statut);

    // K8
    List<Vehicule> findTop3ByOrderByTarifJournalierAsc();

    // K9
    List<Vehicule> findByAgence_IdAgence(Long agenceId);

    // K10
    List<Vehicule> findByAgenceIsNull();

    // ---------- Jointures ----------
    // J1 — véhicules des agences d'une ville
    @Query("SELECT v FROM Vehicule v JOIN v.agence a WHERE a.ville = :ville")
    List<Vehicule> findByVilleAgence(@Param("ville") String ville);

    // J2 — véhicules possédant un équipement donné
    @Query("SELECT DISTINCT v FROM Vehicule v JOIN v.equipements e WHERE e.libelle = :libelle")
    List<Vehicule> findByEquipement(@Param("libelle") String libelle);

    // J3 — véhicules possédant au moins N équipements
    @Query("""
           SELECT v FROM Vehicule v JOIN v.equipements e
           GROUP BY v
           HAVING COUNT(e) >= :n
           """)
    List<Vehicule> findAvecAuMoinsNEquipements(@Param("n") long n);

    // J4 — véhicules déjà réservés par un client (Vehicule -> Reservation -> Client)
    @Query("""
           SELECT DISTINCT r.vehicule FROM Reservation r
           WHERE r.client.idClient = :clientId
           """)
    List<Vehicule> findReservesParClient(@Param("clientId") Long clientId);

    // J5 — véhicules jamais réservés
    @Query("""
           SELECT v FROM Vehicule v
           WHERE NOT EXISTS (SELECT r FROM Reservation r WHERE r.vehicule = v)
           """)
    List<Vehicule> findJamaisReserves();

    // J6 — véhicules en maintenance à une date
    @Query("""
           SELECT DISTINCT m.vehicule FROM Maintenance m
           WHERE m.dateDebut <= :date
             AND (m.dateFin IS NULL OR m.dateFin >= :date)
           """)
    List<Vehicule> findEnMaintenanceLe(@Param("date") LocalDate date);

    // J7 — un véhicule avec son agence et ses équipements en une seule requête
    @Query("""
           SELECT DISTINCT v FROM Vehicule v
           LEFT JOIN FETCH v.agence
           LEFT JOIN FETCH v.equipements
           WHERE v.idVehicule = :id
           """)
    Optional<Vehicule> findByIdAvecEquipements(@Param("id") Long id);

    // J8 — nombre de véhicules par agence, directement en DTO
    @Query("""
           SELECT new tn.esprit.yomnazhaounia4cce10.web.controller.DTO.NbVehiculesAgenceDTO(a.nom, COUNT(v))
           FROM Agence a LEFT JOIN a.vehicules v
           GROUP BY a.idAgence, a.nom
           """)
    List<NbVehiculesAgenceDTO> compterParAgence();
}