package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.Konaklama;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KonaklamaRepository extends JpaRepository<Konaklama, Long> {
}