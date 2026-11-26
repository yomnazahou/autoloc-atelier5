package tn.esprit.yomnazhaounia4cce10.Service;

import tn.esprit.yomnazhaounia4cce10.domain.CategorieVehicule;
import tn.esprit.yomnazhaounia4cce10.domain.StatutVehicule;
import tn.esprit.yomnazhaounia4cce10.domain.Vehicule;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.NbVehiculesAgenceDTO;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.VehiculeRequestDTO;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.VehiculeResponseDTO;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IVehiculeServices {
    Vehicule create(Vehicule vehicule);
    Vehicule findById(long id);
    List<VehiculeResumeDTO> findAll();
    VehiculeResponseDTO toDTO(Vehicule vehicule);
    void deleteById(long id);
    Vehicule update(long id, Vehicule vehicule);

    Vehicule save(Vehicule vehicule);
    Vehicule assignement(Long idVehicule, Long idAgence);
    Vehicule assignementEquipement(Long idVehicule, Long idEquipement);
    void unassignementEquipement(Long idVehicule, Long idEquipement);
    Vehicule addAndAssignAgence(Vehicule vehicule, Long idAgence);

    // ---------- DTO ----------
    VehiculeResponseDTO findDtoById(long id);
    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    // ---------- Keywords ----------
    List<VehiculeResumeDTO> findByMarque(String marque);
    List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);
    List<VehiculeResumeDTO> findByTarifEntre(BigDecimal min, BigDecimal max);
    List<VehiculeResumeDTO> rechercherParModele(String motCle);
    List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories);
    boolean immatriculationExiste(String immatriculation);
    long compterParStatut(StatutVehicule statut);
    List<VehiculeResumeDTO> troisMoinsChers();
    List<VehiculeResumeDTO> findByAgence(Long agenceId);
    List<VehiculeResumeDTO> findSansAgence();

    // ---------- Jointures ----------
    List<VehiculeResumeDTO> findByVilleAgence(String ville);
    List<VehiculeResumeDTO> findByEquipement(String libelle);
    List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n);
    List<VehiculeResumeDTO> findReservesParClient(Long clientId);
    List<VehiculeResumeDTO> findJamaisReserves();
    List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date);
    List<NbVehiculesAgenceDTO> compterParAgence();
}