package com.servicewhale.agenthubmiddleware.repo;

import com.servicewhale.agenthubmiddleware.model.ContractorIdMap;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContractorIdMapRepository extends JpaRepository<ContractorIdMap, Long> {

    Optional<ContractorIdMap> findByContractorSwId(Long contractorSwId);

    Optional<ContractorIdMap> findByCwAccId(Long cwAccId);

    boolean existsByContractorSwId(Long contractorSwId);

    boolean existsByCwAccId(Long cwAccId);
}
