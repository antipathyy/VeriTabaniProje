package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.Misafir;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MisafirRepository extends JpaRepository<Misafir, Long> {
    Optional<Misafir> findByEpostaIgnoreCase(String eposta);
    Optional<Misafir> findByAdIgnoreCase(String ad);
    boolean existsByTcPasaportNo(String tcPasaportNo);
}
