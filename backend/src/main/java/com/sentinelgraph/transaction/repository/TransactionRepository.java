package com.sentinelgraph.transaction.repository;

import com.sentinelgraph.transaction.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {}