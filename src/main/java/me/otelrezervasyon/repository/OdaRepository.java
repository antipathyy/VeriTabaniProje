package me.otelrezervasyon.repository;

import jakarta.persistence.LockModeType;
import me.otelrezervasyon.entity.Oda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OdaRepository extends JpaRepository<Oda, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Oda o WHERE o.id = :id")
    Optional<Oda> kilitleyerekGetir(Long id);
}
