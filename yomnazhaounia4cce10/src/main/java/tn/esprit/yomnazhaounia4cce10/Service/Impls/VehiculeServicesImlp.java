package tn.esprit.yomnazhaounia4cce10.Service.Impls;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.yomnazhaounia4cce10.Service.IVehiculeServices;
import tn.esprit.yomnazhaounia4cce10.domain.Agence;
import tn.esprit.yomnazhaounia4cce10.domain.CategorieVehicule;
import tn.esprit.yomnazhaounia4cce10.domain.Equipement;
import tn.esprit.yomnazhaounia4cce10.domain.StatutVehicule;
import tn.esprit.yomnazhaounia4cce10.domain.Vehicule;
import tn.esprit.yomnazhaounia4cce10.exception.ResourceNotFoundException;
import tn.esprit.yomnazhaounia4cce10.mapper.VehiculeMapper;
import tn.esprit.yomnazhaounia4cce10.repository.IAgenceRepository;
import tn.esprit.yomnazhaounia4cce10.repository.IEquipementRepository;
import tn.esprit.yomnazhaounia4cce10.repository.IvehiculeRepository;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.NbVehiculesAgenceDTO;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.VehiculeRequestDTO;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.VehiculeResponseDTO;
import tn.esprit.yomnazhaounia4cce10.web.controller.DTO.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServicesImlp implements IVehiculeServices {

    private final IvehiculeRepository ivehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public Vehicule create(Vehicule vehicule) {
        if (vehicule.getIdVehicule() != null) {
            throw new IllegalArgumentException("Un nouvel élément ne doit pas avoir d'identifiant");
        }
        verifier(vehicule);
        vehicule.setAgence(resoudreAgence(vehicule.getAgence()));
        vehicule.setEquipements(resoudreEquipements(vehicule.getEquipements()));
        return ivehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule findById(long id) {
        return ivehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'identifiant " + id));
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findAll());
    }

    @Override
    @Transactional
    public VehiculeResponseDTO toDTO(Vehicule vehicule) {
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    public void deleteById(long id) {
        if (!ivehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Véhicule introuvable avec l'identifiant " + id);
        }
        ivehiculeRepository.deleteById(id);
    }

    @Override
    public Vehicule update(long id, Vehicule vehicule) {
        verifier(vehicule);
        Vehicule existant = findById(id);

        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());
        // associations modifiées seulement si elles sont fournies dans le corps
        if (vehicule.getAgence() != null) {
            existant.setAgence(resoudreAgence(vehicule.getAgence()));
        }
        if (vehicule.getEquipements() != null) {
            existant.setEquipements(resoudreEquipements(vehicule.getEquipements()));
        }

        return ivehiculeRepository.save(existant);
    }

    @Override
    public Vehicule save(Vehicule vehicule) {
        return ivehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule assignement(Long idVehicule, Long idAgence) {
        Vehicule vehicule = findById(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agence introuvable avec l'identifiant " + idAgence));

        vehicule.setAgence(agence);
        return ivehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule assignementEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findById(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Équipement introuvable avec l'identifiant " + idEquipement));

        vehicule.getEquipements().add(equipement);
        return ivehiculeRepository.save(vehicule);
    }

    private void verifier(Vehicule v) {
        if (v.getTarifJournalier() != null && v.getTarifJournalier().signum() < 0) {
            throw new IllegalArgumentException("Le tarif journalier ne peut pas être négatif");
        }
    }

    private Agence resoudreAgence(Agence agence) {
        if (agence == null) {
            return null;
        }
        if (agence.getIdAgence() == null) {
            throw new IllegalArgumentException("agence.idAgence est obligatoire");
        }
        return agenceRepository.findById(agence.getIdAgence())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Agence introuvable avec l'identifiant " + agence.getIdAgence()));
    }

    private List<Equipement> resoudreEquipements(List<Equipement> equipements) {
        if (equipements == null) {
            return null;
        }
        List<Equipement> resultat = new ArrayList<>();
        for (Equipement e : equipements) {
            if (e == null || e.getIdEquipement() == null) {
                throw new IllegalArgumentException("equipements[].idEquipement est obligatoire");
            }
            resultat.add(equipementRepository.findById(e.getIdEquipement())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Équipement introuvable avec l'identifiant " + e.getIdEquipement())));
        }
        return resultat;
    }

    @Override
    public void unassignementEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findById(idVehicule);

        boolean retire = vehicule.getEquipements() != null
                && vehicule.getEquipements().removeIf(
                e -> idEquipement.equals(e.getIdEquipement()));

        if (!retire) {
            throw new ResourceNotFoundException("L'équipement " + idEquipement
                    + " n'est pas associé au véhicule " + idVehicule);
        }
        ivehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule addAndAssignAgence(Vehicule vehicule, Long idAgence) {
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agence introuvable avec l'identifiant " + idAgence));

        vehicule.setAgence(agence);
        return ivehiculeRepository.save(vehicule);
    }

    // =====================================================================
    //  DTO
    // =====================================================================

    @Override
    @Transactional
    public VehiculeResponseDTO findDtoById(long id) {
        // J7 : véhicule + agence + équipements en une seule requête
        Vehicule vehicule = ivehiculeRepository.findByIdAvecEquipements(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'identifiant " + id));
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {
        // K6 : immatriculation déjà utilisée
        if (ivehiculeRepository.existsByImmatriculation(dto.immatriculation())) {
            throw new IllegalArgumentException(
                    "L'immatriculation " + dto.immatriculation() + " existe déjà");
        }
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        Agence agence = agenceRepository.findById(dto.agenceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agence introuvable avec l'identifiant " + dto.agenceId()));
        vehicule.setAgence(agence);
        return vehiculeMapper.toDto(ivehiculeRepository.save(vehicule));
    }

    // =====================================================================
    //  Keywords
    // =====================================================================

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findByMarque(String marque) {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findByMarque(marque));
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut) {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findByCategorieAndStatut(categorie, statut));
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findByTarifEntre(BigDecimal min, BigDecimal max) {
        return vehiculeMapper.toResumeDtoList(
                ivehiculeRepository.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max));
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> rechercherParModele(String motCle) {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findByModeleContainingIgnoreCase(motCle));
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories) {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findByCategorieIn(categories));
    }

    @Override
    public boolean immatriculationExiste(String immatriculation) {
        return ivehiculeRepository.existsByImmatriculation(immatriculation);
    }

    @Override
    public long compterParStatut(StatutVehicule statut) {
        return ivehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> troisMoinsChers() {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findTop3ByOrderByTarifJournalierAsc());
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findByAgence(Long agenceId) {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findByAgence_IdAgence(agenceId));
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findByAgenceIsNull());
    }

    // =====================================================================
    //  Jointures
    // =====================================================================

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findByVilleAgence(String ville) {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findByVilleAgence(ville));
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findByEquipement(String libelle) {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findByEquipement(libelle));
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n) {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findAvecAuMoinsNEquipements(n));
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findReservesParClient(Long clientId) {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findReservesParClient(clientId));
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findJamaisReserves());
    }

    @Override
    @Transactional
    public List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date) {
        return vehiculeMapper.toResumeDtoList(ivehiculeRepository.findEnMaintenanceLe(date));
    }

    @Override
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return ivehiculeRepository.compterParAgence();
    }
}