package dev.nomena.gopace.run;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RunRepository extends JpaRepository<Run, Long> {

    @Query("select r from Run r left join fetch r.laps where r.id = :id")
    public Optional<Run> findWithLapsById(@Param("id") Long id);
}
