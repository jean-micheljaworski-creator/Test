package com.freschesolutions.custordmng.service.salesperson;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.freschesolutions.custordmng.dto.salesperson.SalespersonDto;
import com.freschesolutions.custordmng.dto.salesperson.SalespersonPagedListDto;
import com.freschesolutions.custordmng.entity.SlmenEntity;
import com.freschesolutions.custordmng.exception.business.BusinessRuleException;
import com.freschesolutions.custordmng.mapper.salesperson.SalespersonDtoMapper;
import com.freschesolutions.custordmng.repository.SlmenRepository;

@Service
@Transactional
public class SalespersonServiceImpl implements SalespersonService {

    // Original program name
    private static final String PROGRAM_NAME = "SLMENSEL";

    private static final Logger log = LoggerFactory.getLogger(SalespersonServiceImpl.class);

    private final SlmenRepository slmenRepository;
    private final SalespersonDtoMapper salespersonDtoMapper;

    public SalespersonServiceImpl(SlmenRepository slmenRepository, SalespersonDtoMapper salespersonDtoMapper) {
        this.slmenRepository = slmenRepository;
        this.salespersonDtoMapper = salespersonDtoMapper;
    }

    /**
     * Returns a paginated list of all salespersons in ascending personId order.
     * Mirrors SLMENSEL ZBUILD: reads every SLMEN record from *LOVAL forward, no filter.
     */
    @Override
    public SalespersonPagedListDto listSalespersons(Integer page, Integer size, String sort) {
        int effectivePage = (page != null) ? page : 0;
        int effectiveSize = (size != null) ? size : 20;

        Sort resolvedSort = buildSort(sort);
        Pageable pageable = PageRequest.of(effectivePage, effectiveSize, resolvedSort);

        Page<SlmenEntity> entityPage = slmenRepository.findAllSalespersons(pageable);

        List<SalespersonDto> items = entityPage.getContent().stream()
                .map(salespersonDtoMapper::toDto)
                .collect(Collectors.toList());

        SalespersonPagedListDto result = new SalespersonPagedListDto();
        result.setItems(items);
        result.setTotalElements(entityPage.getTotalElements());
        result.setTotalPages(entityPage.getTotalPages());
        result.setPage(entityPage.getNumber());
        result.setSize(entityPage.getSize());
        return result;
    }

    /**
     * Retrieves a single salesperson by code.
     * Mirrors SLMENSEL READC/MOVEL path: return PERSON + PNAME for the selected row,
     * or throw BusinessRuleException (HTTP 422) when the code does not exist.
     */
    @Override
    public SalespersonDto getSalesperson(String personId) {
        Optional<SlmenEntity> found = slmenRepository.findById(personId);
        if (found.isEmpty()) {
            throw new BusinessRuleException("Salesperson not found: " + personId);
        }
        return salespersonDtoMapper.toDto(found.get());
    }

    /**
     * Parses the sort query parameter (format: "property[,asc|desc]") into a Sort object.
     * Defaults to ascending personId order when sort is null, blank, or unrecognised —
     * matching the legacy SETLL *LOVAL sequential read order of the SLMEN file keyed on PERSON.
     */
    private Sort buildSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.ASC, "personId");
        }
        String[] parts = sort.split(",");
        String property = parts[0].trim();
        Sort.Direction direction = (parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim()))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        String entityField = mapSortField(property);
        return Sort.by(direction, entityField);
    }

    /**
     * Maps a frontend sort property name to the corresponding SlmenEntity field name.
     * Falls back to "personId" for any unrecognised property.
     */
    private String mapSortField(String property) {
        return switch (property) {
            case "fullName" -> "fullName";
            default -> "personId";
        };
    }
}
