package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.KonaklamaHizmet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KonaklamaHizmetRepository extends JpaRepository<KonaklamaHizmet, Long> {
    List<KonaklamaHizmet> findByKonaklamaId(Long konaklamaId);
}
