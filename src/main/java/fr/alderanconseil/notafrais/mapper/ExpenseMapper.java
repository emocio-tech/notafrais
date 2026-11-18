package fr.alderanconseil.notafrais.mapper;

import fr.alderanconseil.notafrais.dto.ExpenseDto;
import fr.alderanconseil.notafrais.dto.SavedExpenseDto;
import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.SavedExpense;
import fr.alderanconseil.notafrais.service.VatService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * Conversion des notes de frais en DTO. Le TTC passe par {@link VatService#calculerTtc(Expense)} :
 * une indemnité kilométrique n'a pas de TVA.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = MileageAllowanceMapper.class)
public interface ExpenseMapper {

    @Mapping(target = "montantTtc", expression = "java(montantTtc(note))")
    @Mapping(target = "tva", expression = "java(tva(note))")
    ExpenseDto toDto(Expense note);

    List<ExpenseDto> toDtos(List<Expense> notes);

    SavedExpenseDto toDto(SavedExpense note);

    default double montantTtc(Expense note) {
        return VatService.calculerTtc(note);
    }

    /**
     * TVA de la note, arrondie au centime.
     */
    default double tva(Expense note) {
        return Math.round((VatService.calculerTtc(note) - note.montantHt()) * 100) / 100.0;
    }
}
