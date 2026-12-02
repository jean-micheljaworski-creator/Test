package com.freschesolutions.custordmng.service.distributor;

import java.util.List;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.freschesolutions.custordmng.dto.distributor.DistributorDto;
import com.freschesolutions.custordmng.dto.distributor.DistributorPagedListDto;
import com.freschesolutions.custordmng.entity.DistsEntity;
import com.freschesolutions.custordmng.exception.business.BusinessRuleException;
import com.freschesolutions.custordmng.mapper.distributor.DistributorMapper;
import com.freschesolutions.custordmng.repository.DistsRepository;

@Service
@Transactional
public class DistributorServiceImpl implements DistributorService {

    // Original program name
    private static final String PROGRAM_NAME = "DISTSSEL";

    private static final Logger log = LoggerFactory.getLogger(DistributorServiceImpl.class);

    private final DistsRepository distsRepository;
    private final DistributorMapper distributorMapper;

    public DistributorServiceImpl(DistsRepository distsRepository, DistributorMapper distributorMapper) {
        this.distsRepository = distsRepository;
        this.distributorMapper = distributorMapper;
    }

    @Override
    public DistributorDto getDistributor(String distributionCode) {
        DistsEntity entity = distsRepository
                .findById(distributionCode)
                .orElseThrow(() -> new BusinessRuleException("Distributor not found"));
        return distributorMapper.toDto(entity);
    }

    @Override
    public DistributorPagedListDto listDistributors(Integer page, Integer size, String sort) {
        Sort sortOrder = buildSort(sort);
        Pageable pageable = PageRequest.of(page, size, sortOrder);
        Page<DistsEntity> entityPage = distsRepository.findAllDistributors(pageable);

        List<DistributorDto> items =
                entityPage.getContent().stream().map(distributorMapper::toDto).collect(Collectors.toList());

        DistributorPagedListDto result = new DistributorPagedListDto();
        result.setItems(items);
        result.setTotalElements(entityPage.getTotalElements());
        result.setTotalPages(entityPage.getTotalPages());
        result.setPage(page);
        result.setSize(size);
        return result;
    }

    private Sort buildSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.ASC, "distributionCode");
        }
        String[] parts = sort.split(",");
        String property = parts[0].trim();
        Sort.Direction direction = Sort.Direction.ASC;
        if (parts.length > 1 && parts[1].trim().equalsIgnoreCase("desc")) {
            direction = Sort.Direction.DESC;
        }
        return Sort.by(direction, property);
    }
}
