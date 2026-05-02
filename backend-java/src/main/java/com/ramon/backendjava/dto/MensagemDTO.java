package com.ramon.backendjava.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MensagemDTO {
    private String numero;
    private String nome;
    private String mensagem;
    private String horario;
}