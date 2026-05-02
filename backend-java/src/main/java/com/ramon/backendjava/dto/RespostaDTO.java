package com.ramon.backendjava.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RespostaDTO {
    private boolean responder;
    private String texto;
}