package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.Konaklama;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KonaklamaRepository extends JpaRepository<Konaklama, Long> {
    boolean existsByRezervasyonId(Long rezervasyonId);
    List<Konaklama> findByGercekCikisSaatiIsNullOrderByGercekGirisSaati();
    List<Konaklama> findByRezervasyonMisafirIdOrderByGercekGirisSaatiDesc(Long misafirId);
}
