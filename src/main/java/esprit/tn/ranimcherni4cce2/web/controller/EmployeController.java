package esprit.tn.ranimcherni4cce2.web.controller;

import esprit.tn.ranimcherni4cce2.domain.Employe;
import esprit.tn.ranimcherni4cce2.services.IEmployeServices;
import esprit.tn.ranimcherni4cce2.web.dto.EmployeDto;
import esprit.tn.ranimcherni4cce2.web.dto.EmployeRequestDto;
import esprit.tn.ranimcherni4cce2.web.mapper.DtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Employe Controller - Ranim Cherni", description = "Gestion des employés - Ranim Cherni")
@RestController
@RequiredArgsConstructor
@RequestMapping("employes")
public class EmployeController {

    private final IEmployeServices employeServices;
    private final DtoMapper mapper;

    @Operation(summary = "Ajouter un employé")
    @PostMapping
    public EmployeDto addEmploye(@RequestBody EmployeRequestDto dto) {
        Employe employe = mapper.toEmploye(dto);
        return mapper.toEmployeDto(employeServices.addEmploye(employe));
    }

    @Operation(summary = "Obtenir un employé par son identifiant")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Employé trouvé"),
        @ApiResponse(responseCode = "404", description = "Employé introuvable")
    })
    @GetMapping("{id}")
    public EmployeDto getEmploye(@PathVariable Long id) {
        return mapper.toEmployeDto(employeServices.getEmploye(id));
    }

    @Operation(summary = "Lister tous les employés")
    @GetMapping
    public List<EmployeDto> getAllEmployes() {
        return mapper.toEmployeDto(employeServices.getAll());
    }

    @Operation(summary = "Supprimer un employé")
    @DeleteMapping("{id}")
    public void deleteEmploye(@PathVariable Long id) {
        employeServices.deleteEmploye(id);
    }
}
