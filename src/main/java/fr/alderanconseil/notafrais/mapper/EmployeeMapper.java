package fr.alderanconseil.notafrais.mapper;

import fr.alderanconseil.notafrais.dto.EmployeeDto;
import fr.alderanconseil.notafrais.dto.EmployeeFormDto;
import fr.alderanconseil.notafrais.model.MileageAllowance;
import fr.alderanconseil.notafrais.repository.projection.EmployeeSummary;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * Conversion des employés en DTO pour les listes de choix et le formulaire de saisie.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EmployeeMapper {

    EmployeeDto toDto(EmployeeSummary employe);

    List<EmployeeDto> toDtos(List<EmployeeSummary> employes);

    /**
     * Employé du formulaire de saisie, avec le barème de son véhicule.
     *
     * @param bareme barème kilométrique applicable, ou {@code null} si aucun véhicule n'est déclaré
     */
    @Mapping(target = "id", source = "employe.id")
    @Mapping(target = "libelle", source = "employe.libelle")
    @Mapping(target = "puissanceFiscale", source = "employe.puissanceFiscale")
    @Mapping(target = "puissanceRetenue", source = "bareme.puissanceRetenue")
    @Mapping(target = "tauxKm", source = "bareme.tauxKm")
    EmployeeFormDto toFormDto(EmployeeSummary employe, MileageAllowance bareme);
}
