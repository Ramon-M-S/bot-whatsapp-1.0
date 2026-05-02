package com.ramon.backendjava.controller;

import com.ramon.backendjava.dto.MensagemDTO;
import com.ramon.backendjava.dto.RespostaDTO;
import com.ramon.backendjava.service.AtendimentoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mensagens")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MensagemController {

    private final AtendimentoService atendimentoService;

    @PostMapping("/receber")
    public ResponseEntity<RespostaDTO> receberMensagem(@RequestBody MensagemDTO dto) {
        log.info("Recebida mensagem de {}: {}", dto.getNumero(), dto.getMensagem());
        RespostaDTO resposta = atendimentoService.processarMensagem(dto);
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Backend Java rodando! ☕");
    }
}