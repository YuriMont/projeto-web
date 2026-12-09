package com.api.agenda.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "tarefas")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Tarefa da lista de afazeres")
public class Tarefa {

    @Schema(description = "Status da tarefa")
    public enum Status { PENDENTE, EM_ANDAMENTO, CONCLUIDA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único", accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank
    @Schema(description = "Título da tarefa", example = "Estudar Spring Boot")
    private String titulo;

    @Schema(description = "Descrição opcional", example = "Criar uma API REST")
    private String descricao;

    @Schema(description = "Data limite", example = "2026-12-15")
    private LocalDate prazo;

    @Enumerated(EnumType.STRING)
    @Schema(description = "Status atual", example = "PENDENTE")
    private Status status = Status.PENDENTE;
}
