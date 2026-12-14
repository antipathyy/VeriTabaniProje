package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.TemizlikKaydi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TemizlikKaydiRepository extends JpaRepository<TemizlikKaydi, Long> {
}