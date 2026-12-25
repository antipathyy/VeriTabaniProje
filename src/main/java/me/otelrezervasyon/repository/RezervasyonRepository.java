package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.Rezervasyon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Long> {
    List<Rezervasyon> findAllByOrderByGirisTarihiDesc();
    List<Rezervasyon> findByDurumOrderByGirisTarihiDesc(String durum);
    List<Rezervasyon> findByMisafirIdOrderByGirisTarihiDesc(Long misafirId);
}
