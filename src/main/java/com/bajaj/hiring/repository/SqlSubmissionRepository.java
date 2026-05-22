package com.bajaj.hiring.repository;

import com.bajaj.hiring.entity.SqlSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SqlSubmissionRepository extends JpaRepository<SqlSubmission, Long> {
}
