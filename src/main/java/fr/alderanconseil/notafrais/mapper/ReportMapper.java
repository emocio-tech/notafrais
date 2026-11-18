package fr.alderanconseil.notafrais.mapper;

import fr.alderanconseil.notafrais.dto.ReportLineDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Conversion des totaux du rapport mensuel en DTO.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ReportMapper {

    @Mapping(target = "employe", source = "employe")
    @Mapping(target = "totalTtc", source = "totalTtc")
    ReportLineDto toDto(String employe, double totalTtc);
}
