package tn.esprit.yomnazhaounia4cce10.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.yomnazhaounia4cce10.Service.IVehiculeServices;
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

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicules", description = "Gestion des véhicules")
public class VehiculeController {

    private final IVehiculeServices vehiculeServices;

    @Operation(summary = "Lister les véhicules (format résumé)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules")
    @GetMapping
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeServices.findAll();
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @GetMapping("/{id}")
    public VehiculeResponseDTO findById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return vehiculeServices.findDtoById(id);
    }

    @Operation(summary = "Créer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")
    })
    @PostMapping
    public ResponseEntity<VehiculeResponseDTO> create(@Valid @RequestBody VehiculeRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeServices.create(dto));
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule modifié"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PutMapping("/{id}")
    public Vehicule update(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id,
                           @RequestBody Vehicule vehicule) {
        return vehiculeServices.update(id, vehicule);
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Véhicule supprimé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        vehiculeServices.deleteById(id);
    }
    @PutMapping("/{idVehicule}/agence/{idAgence}")
    public Vehicule assignement(@PathVariable Long idVehicule,
                                @PathVariable Long idAgence) {
        return vehiculeServices.assignement(idVehicule, idAgence);
    }
    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public Vehicule assignEquipement(@PathVariable Long idVehicule,
                                     @PathVariable Long idEquipement) {
        return vehiculeServices.assignementEquipement(idVehicule, idEquipement);
    }
    @DeleteMapping("/{idVehicule}/equipements/{idEquipement}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unassignEquipement(@PathVariable Long idVehicule,
                                   @PathVariable Long idEquipement) {
        vehiculeServices.unassignementEquipement(idVehicule, idEquipement);
    }
    @PostMapping("/agence/{idAgence}")

    public Vehicule addAndAssignAgence(@RequestBody Vehicule vehicule,
                                       @PathVariable Long idAgence) {
        return vehiculeServices.addAndAssignAgence(vehicule, idAgence);
    }

    // =====================================================================
    //  Keywords (K1 à K10)
    // =====================================================================

    @Operation(summary = "K1 - Véhicules d'une marque")
    @GetMapping("/recherche/marque/{marque}")
    public List<VehiculeResumeDTO> findByMarque(@PathVariable String marque) {
        return vehiculeServices.findByMarque(marque);
    }

    @Operation(summary = "K2 - Véhicules d'une catégorie et d'un statut")
    @GetMapping("/recherche/categorie/{categorie}/statut/{statut}")
    public List<VehiculeResumeDTO> findByCategorieAndStatut(@PathVariable CategorieVehicule categorie,
                                                            @PathVariable StatutVehicule statut) {
        return vehiculeServices.findByCategorieAndStatut(categorie, statut);
    }

    @Operation(summary = "K3 - Véhicules dont le tarif est entre min et max (tri croissant)")
    @GetMapping("/recherche/tarif/{min}/{max}")
    public List<VehiculeResumeDTO> findByTarif(@PathVariable BigDecimal min, @PathVariable BigDecimal max) {
        return vehiculeServices.findByTarifEntre(min, max);
    }

    @Operation(summary = "K4 - Véhicules dont le modèle contient un mot-clé")
    @GetMapping("/recherche/modele/{motCle}")
    public List<VehiculeResumeDTO> rechercherParModele(@PathVariable String motCle) {
        return vehiculeServices.rechercherParModele(motCle);
    }

    @Operation(summary = "K5 - Véhicules d'une liste de catégories (séparées par des virgules)")
    @GetMapping("/recherche/categories/{categories}")
    public List<VehiculeResumeDTO> findByCategories(@PathVariable List<CategorieVehicule> categories) {
        return vehiculeServices.findByCategories(categories);
    }

    @Operation(summary = "K6 - Une immatriculation existe-t-elle déjà ?")
    @GetMapping("/recherche/existe/{immatriculation}")
    public boolean immatriculationExiste(@PathVariable String immatriculation) {
        return vehiculeServices.immatriculationExiste(immatriculation);
    }

    @Operation(summary = "K7 - Nombre de véhicules dans un statut")
    @GetMapping("/recherche/compte/{statut}")
    public long compterParStatut(@PathVariable StatutVehicule statut) {
        return vehiculeServices.compterParStatut(statut);
    }

    @Operation(summary = "K8 - Les 3 véhicules les moins chers")
    @GetMapping("/recherche/moins-chers")
    public List<VehiculeResumeDTO> troisMoinsChers() {
        return vehiculeServices.troisMoinsChers();
    }

    @Operation(summary = "K9 - Véhicules d'une agence")
    @GetMapping("/recherche/agence/{agenceId}")
    public List<VehiculeResumeDTO> findByAgence(@PathVariable Long agenceId) {
        return vehiculeServices.findByAgence(agenceId);
    }

    @Operation(summary = "K10 - Véhicules sans agence")
    @GetMapping("/recherche/sans-agence")
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeServices.findSansAgence();
    }

    // =====================================================================
    //  Jointures (J1 à J8)
    // =====================================================================

    @Operation(summary = "J1 - Véhicules des agences d'une ville")
    @GetMapping("/ville/{ville}")
    public List<VehiculeResumeDTO> findByVilleAgence(@PathVariable String ville) {
        return vehiculeServices.findByVilleAgence(ville);
    }

    @Operation(summary = "J2 - Véhicules possédant un équipement donné")
    @GetMapping("/equipement/{libelle}")
    public List<VehiculeResumeDTO> findByEquipement(@PathVariable String libelle) {
        return vehiculeServices.findByEquipement(libelle);
    }

    @Operation(summary = "J3 - Véhicules possédant au moins N équipements")
    @GetMapping("/equipements/min/{n}")
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(@PathVariable long n) {
        return vehiculeServices.findAvecAuMoinsNEquipements(n);
    }

    @Operation(summary = "J4 - Véhicules déjà réservés par un client")
    @GetMapping("/client/{clientId}")
    public List<VehiculeResumeDTO> findReservesParClient(@PathVariable Long clientId) {
        return vehiculeServices.findReservesParClient(clientId);
    }

    @Operation(summary = "J5 - Véhicules jamais réservés")
    @GetMapping("/jamais-reserves")
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return vehiculeServices.findJamaisReserves();
    }

    @Operation(summary = "J6 - Véhicules en maintenance à une date (format yyyy-MM-dd)")
    @GetMapping("/maintenance/{date}")
    public List<VehiculeResumeDTO> findEnMaintenanceLe(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return vehiculeServices.findEnMaintenanceLe(date);
    }

    @Operation(summary = "J8 - Nombre de véhicules par agence")
    @GetMapping("/stats/par-agence")
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return vehiculeServices.compterParAgence();
    }
}