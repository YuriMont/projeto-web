package com.api.agenda.repository;

import com.api.agenda.model.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository 
public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
    List<Tarefa> findByStatusOrderByPrazoAsc(Tarefa.Status status);
}
