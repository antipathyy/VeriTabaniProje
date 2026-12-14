package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.Oda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OdaRepository extends JpaRepository<Oda, Long> {
}