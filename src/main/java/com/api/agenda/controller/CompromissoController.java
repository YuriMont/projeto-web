package com.api.agenda.controller;

import com.api.agenda.model.Compromisso;
import com.api.agenda.repository.CompromissoRepository;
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

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/compromissos")
@Tag(name = "Compromissos", description = "Gerenciamento de compromissos")
public class CompromissoController {
    
    @Autowired 
    private CompromissoRepository repository;

    @GetMapping
    @Operation(
            summary = "Listar compromissos",
            description = "Retorna todos os compromissos ou filtra por período quando inicio e fim são informados."
    )
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    public List<Compromisso> listar(
            @Parameter(description = "Início do período (ISO-8601)", example = "2026-12-08T08:00:00")
            @RequestParam(required = false) LocalDateTime inicio,
            @Parameter(description = "Fim do período (ISO-8601)", example = "2026-12-08T18:00:00")
            @RequestParam(required = false) LocalDateTime fim) {
        if (inicio != null && fim != null) return repository.findByInicioBetweenOrderByInicioAsc(inicio, fim);
        return repository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar compromisso por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Compromisso encontrado"),
            @ApiResponse(responseCode = "404", description = "Compromisso não encontrado", content = @Content)
    })
    public ResponseEntity<Compromisso> buscar(@Parameter(description = "ID do compromisso") @PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Criar compromisso")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Compromisso criado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content)
    })
    public ResponseEntity<Compromisso> criar(@Valid @RequestBody Compromisso compromisso) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(compromisso));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar compromisso")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Compromisso atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Compromisso não encontrado", content = @Content)
    })
    public ResponseEntity<Compromisso> atualizar(
            @Parameter(description = "ID do compromisso") @PathVariable Long id,
            @Valid @RequestBody Compromisso dados) {
        return repository.findById(id).map(atual -> {
            atual.setTitulo(dados.getTitulo()); atual.setDescricao(dados.getDescricao());
            atual.setInicio(dados.getInicio()); atual.setFim(dados.getFim()); atual.setLocal(dados.getLocal());
            return ResponseEntity.ok(repository.save(atual));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir compromisso")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Compromisso excluído", content = @Content),
            @ApiResponse(responseCode = "404", description = "Compromisso não encontrado", content = @Content)
    })
    public ResponseEntity<Void> excluir(@Parameter(description = "ID do compromisso") @PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
