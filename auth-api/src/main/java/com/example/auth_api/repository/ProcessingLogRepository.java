package com.example.auth_api.repository;

import com.example.auth_api.model.ProcessingLog;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessingLogRepository extends JpaRepository<ProcessingLog, UUID> {

}