package com.ramon.backendjava.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "mensagens")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mensagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "texto", nullable = false, length = 4000)
    private String texto;

    @Column(name = "enviada_pelo_bot")
    private boolean enviadaPeloBot;

    @Column(name = "horario")
    private LocalDateTime horario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversa_id", nullable = false)
    private Conversa conversa;

    @PrePersist
    public void prePersist() {
        this.horario = LocalDateTime.now();
    }
}