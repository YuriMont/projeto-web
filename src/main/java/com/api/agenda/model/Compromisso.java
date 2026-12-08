package com.api.agenda.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "compromissos")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Compromisso agendado")
public class Compromisso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único", accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank
    @Schema(description = "Título do compromisso", example = "Reunião de alinhamento")
    private String titulo;

    @Schema(description = "Descrição opcional", example = "Definir entregas da semana")
    private String descricao;

    @NotNull
    @Schema(description = "Data e hora de início", example = "2026-12-08T09:00:00")
    private LocalDateTime inicio;

    @Schema(description = "Data e hora de término", example = "2026-12-08T10:00:00")
    private LocalDateTime fim;

    @Schema(description = "Local ou link", example = "Sala 2")
    private String local;
}
