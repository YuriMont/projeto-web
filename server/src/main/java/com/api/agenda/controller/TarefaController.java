package com.api.agenda.controller;

import com.api.agenda.model.Tarefa;
import com.api.agenda.repository.TarefaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tarefas")
@Tag(name = "Tarefas", description = "Gerenciamento de tarefas")
public class TarefaController {

    @Autowired 
    private TarefaRepository repository;

    @GetMapping
    @Operation(
            summary = "Listar tarefas",
            description = "Retorna todas as tarefas ou filtra por status ordenadas por prazo."
    )
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    public List<Tarefa> listar(
            @Parameter(description = "Filtrar por status")
            @RequestParam(required = false) Tarefa.Status status) {
        return status == null ? repository.findAll() : repository.findByStatusOrderByPrazoAsc(status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tarefa por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarefa encontrada"),
            @ApiResponse(responseCode = "404", description = "Tarefa não encontrada", content = @Content)
    })
    public ResponseEntity<Tarefa> buscar(@Parameter(description = "ID da tarefa") @PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Criar tarefa")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Tarefa criada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content)
    })
    public ResponseEntity<Tarefa> criar(@Valid @RequestBody Tarefa tarefa) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(tarefa));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar tarefa")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarefa atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Tarefa não encontrada", content = @Content)
    })
    public ResponseEntity<Tarefa> atualizar(
            @Parameter(description = "ID da tarefa") @PathVariable Long id,
            @Valid @RequestBody Tarefa dados) {
        return repository.findById(id).map(atual -> {
            atual.setTitulo(dados.getTitulo()); atual.setDescricao(dados.getDescricao());
            atual.setPrazo(dados.getPrazo()); atual.setStatus(dados.getStatus());
            return ResponseEntity.ok(repository.save(atual));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir tarefa")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Tarefa excluída", content = @Content),
            @ApiResponse(responseCode = "404", description = "Tarefa não encontrada", content = @Content)
    })
    public ResponseEntity<Void> excluir(@Parameter(description = "ID da tarefa") @PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
