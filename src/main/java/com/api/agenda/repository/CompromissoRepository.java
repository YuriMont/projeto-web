package com.api.agenda.repository;

import com.api.agenda.model.Compromisso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository 
public interface CompromissoRepository extends JpaRepository<Compromisso, Long> {
    List<Compromisso> findByInicioBetweenOrderByInicioAsc(LocalDateTime inicio, LocalDateTime fim);
}
