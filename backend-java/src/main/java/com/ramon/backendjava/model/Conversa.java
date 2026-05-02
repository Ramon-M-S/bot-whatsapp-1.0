package com.ramon.backendjava.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "conversas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Conversa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_cliente", nullable = false, unique = true)
    private String numeroCliente;

    @Column(name = "nome_cliente")
    private String nomeCliente;

    @Column(name = "ultima_mensagem")
    private String ultimaMensagem;

    @Column(name = "ultima_interacao")
    private LocalDateTime ultimaInteracao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StatusConversa status;

    @OneToMany(mappedBy = "conversa", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("horario DESC")
    private List<Mensagem> mensagens = new ArrayList<>();

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    @PrePersist
    public void prePersist() {
        this.criadoEm = LocalDateTime.now();
        this.ultimaInteracao = LocalDateTime.now();
        if (this.status == null) {
            this.status = StatusConversa.NOVA;
        }
    }

    public enum StatusConversa {
        NOVA, AGUARDANDO, RESOLVIDA, AGUARDANDO_HUMANO
    }
}