package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.OdaTipi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OdaTipiRepository extends JpaRepository<OdaTipi, Long> {
}