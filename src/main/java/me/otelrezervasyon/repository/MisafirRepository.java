package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.Misafir;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MisafirRepository extends JpaRepository<Misafir, Long> {
}