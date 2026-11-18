package fr.alderanconseil.notafrais.mapper;

import fr.alderanconseil.notafrais.dto.MileageAllowanceDto;
import fr.alderanconseil.notafrais.model.MileageAllowance;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Conversion du calcul d'indemnité kilométrique en DTO.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MileageAllowanceMapper {

    MileageAllowanceDto toDto(MileageAllowance indemnite);
}
