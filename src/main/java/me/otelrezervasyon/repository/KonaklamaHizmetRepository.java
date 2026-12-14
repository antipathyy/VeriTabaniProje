package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.KonaklamaHizmet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KonaklamaHizmetRepository extends JpaRepository<KonaklamaHizmet, Long> {
}