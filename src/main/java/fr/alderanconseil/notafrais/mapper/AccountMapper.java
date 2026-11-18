package fr.alderanconseil.notafrais.mapper;

import fr.alderanconseil.notafrais.dto.AccountDto;
import fr.alderanconseil.notafrais.dto.CurrentUserDto;
import fr.alderanconseil.notafrais.dto.RoleDto;
import fr.alderanconseil.notafrais.model.Role;
import fr.alderanconseil.notafrais.repository.projection.AccountSummary;
import fr.alderanconseil.notafrais.security.CurrentUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * Conversion des comptes, des rôles et de l'utilisateur connecté en DTO.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, imports = Role.class)
public interface AccountMapper {

    @Mapping(target = "role", expression = "java(compte.getRole().name())")
    @Mapping(target = "roleLibelle", expression = "java(compte.getRole().getLibelle())")
    AccountDto toDto(AccountSummary compte);

    List<AccountDto> toDtos(List<AccountSummary> comptes);

    @Mapping(target = "code", expression = "java(role.name())")
    @Mapping(target = "libelle", expression = "java(role.getLibelle())")
    RoleDto toDto(Role role);

    List<RoleDto> toRoleDtos(List<Role> roles);

    /**
     * Utilisateur connecté pour les pages.
     *
     * @param rhNom         nom du RH qui valide ses notes, ou {@code null}
     * @param notesAValider notes de son équipe en attente de décision (RH)
     */
    @Mapping(target = "nom", source = "utilisateur.nomComplet")
    @Mapping(target = "email", source = "utilisateur.email")
    @Mapping(target = "role", expression = "java(utilisateur.role().name())")
    @Mapping(target = "roleLibelle", expression = "java(utilisateur.role().getLibelle())")
    @Mapping(target = "admin", expression = "java(utilisateur.estAdmin())")
    @Mapping(target = "rh", expression = "java(utilisateur.aAuMoins(Role.ROLE_RH))")
    @Mapping(target = "employe", expression = "java(utilisateur.aAuMoins(Role.ROLE_EMPLOYEE))")
    @Mapping(target = "employeId", source = "utilisateur.employeId")
    @Mapping(target = "rhNom", source = "rhNom")
    @Mapping(target = "notesAValider", source = "notesAValider")
    CurrentUserDto toDto(CurrentUser utilisateur, String rhNom, long notesAValider);
}
