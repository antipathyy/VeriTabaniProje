package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.EkHizmet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EkHizmetRepository extends JpaRepository<EkHizmet, Long> {
}