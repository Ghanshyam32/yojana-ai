package com.ghanshyam.govt_scheme_project.repository;

import com.ghanshyam.govt_scheme_project.model.Scheme;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SchemeRepository extends JpaRepository<Scheme, Long> {
    List<Scheme> findByIsActiveTrue();
    List<Scheme> findByIsActiveTrueAndCategory(String category);
}