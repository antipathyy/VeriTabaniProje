package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.SezonFiyati;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SezonFiyatiRepository extends JpaRepository<SezonFiyati, Long> {
}