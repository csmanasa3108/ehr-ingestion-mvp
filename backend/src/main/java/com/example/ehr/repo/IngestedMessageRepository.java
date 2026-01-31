package com.example.ehr.repo;

import com.example.ehr.domain.IngestedMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngestedMessageRepository extends JpaRepository<IngestedMessageEntity, String> {}
