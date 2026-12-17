package me.otelrezervasyon.repository;

import me.otelrezervasyon.entity.Konaklama;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface KonaklamaRepository extends JpaRepository<Konaklama, Long> {

    @Modifying
    @Query(value = "CALL check_out_yap(:konaklamaId, :odemeTuru)", nativeQuery = true)
    void checkOutYap(@Param("konaklamaId") Long konaklamaId, @Param("odemeTuru") String odemeTuru);
}
