package com.ramon.backendjava.service;

import com.ramon.backendjava.dto.MensagemDTO;
import com.ramon.backendjava.dto.RespostaDTO;
import com.ramon.backendjava.model.Conversa;
import com.ramon.backendjava.model.Mensagem;
import com.ramon.backendjava.repository.ConversaRepository;
import com.ramon.backendjava.repository.MensagemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AtendimentoService {

    private final ConversaRepository conversaRepository;
    private final MensagemRepository mensagemRepository;

    @Transactional
    public RespostaDTO processarMensagem(MensagemDTO dto) {
        log.info("Processando mensagem de {}: {}", dto.getNumero(), dto.getMensagem());

        Conversa conversa = conversaRepository
                .findByNumeroCliente(dto.getNumero())
                .orElseGet(() -> criarNovaConversa(dto));

        salvarMensagem(conversa, dto.getMensagem(), false);
        String resposta = decidirResposta(conversa, dto.getMensagem());

        conversa.setUltimaMensagem(resposta);
        conversa.setUltimaInteracao(LocalDateTime.now());
        conversaRepository.save(conversa);

        if (resposta != null) {
            salvarMensagem(conversa, resposta, true);
        }

        log.info("Resposta: {}", resposta);
        return new RespostaDTO(resposta != null, resposta);
    }

    private Conversa criarNovaConversa(MensagemDTO dto) {
        Conversa c = Conversa.builder()
                .numeroCliente(dto.getNumero())
                .nomeCliente(dto.getNome())
                .status(Conversa.StatusConversa.NOVA)
                .build();
        return conversaRepository.save(c);
    }

    private void salvarMensagem(Conversa conversa, String texto, boolean doBot) {
        Mensagem m = Mensagem.builder()
                .conversa(conversa)
                .texto(texto)
                .enviadaPeloBot(doBot)
                .build();
        mensagemRepository.save(m);
    }

    private String decidirResposta(Conversa conversa, String mensagem) {
        String texto = mensagem.toLowerCase();

        if (texto.contains("reclamação") || texto.contains("reclamacao")
                || texto.contains("problema") || texto.contains("urgente")) {
            conversa.setStatus(Conversa.StatusConversa.AGUARDANDO_HUMANO);
            return "🚨 Entendi que é urgente. Um atendente vai te chamar em breve!";
        }

        if (texto.contains("atendente") || texto.contains("humano") || texto.contains("pessoa")) {
            conversa.setStatus(Conversa.StatusConversa.AGUARDANDO_HUMANO);
            return "👤 Estou encaminhando para um atendente humano. Aguarde...";
        }

        if (texto.contains("oi") || texto.contains("olá") || texto.contains("ola")
                || texto.contains("bom dia") || texto.contains("boa tarde") || texto.contains("boa noite")) {
            return "Olá! 👋 Bem-vindo ao atendimento. Como posso ajudar?\n\nDigite *ajuda* para ver as opções.";
        }

        if (texto.contains("horario") || texto.contains("horário") || texto.contains("funcionamento") || texto.contains("hora")) {
            return "⏰ Atendemos de segunda a sexta, das 9h às 18h.\nSábados das 9h às 12h.";
        }

        if (texto.contains("preço") || texto.contains("preco") || texto.contains("valor")
                || texto.contains("custa") || texto.contains("quanto")) {
            return "💰 Nossos serviços:\n• Consulta simples: R$ 50\n• Consulta completa: R$ 120\n\nQuer agendar? Digite *agendar*.";
        }

        if (texto.contains("endereço") || texto.contains("endereco") || texto.contains("onde") || texto.contains("local")) {
            return "📍 Rua das Flores, 123 - Centro\nSão Paulo/SP - CEP 01000-000";
        }

        if (texto.contains("ajuda") || texto.contains("help") || texto.contains("menu") || texto.contains("opções") || texto.contains("opcoes")) {
            return "🆘 *O que posso fazer:*\n\n• Ver *horário* de funcionamento\n• Consultar *preços*\n• Saber o *endereço*\n• Falar com *atendente*\n• *Agendar* consulta\n• Ver *contato*\n\nDigite uma das palavras em *negrito*!";
        }

        if (texto.contains("agendar") || texto.contains("marcar") || texto.contains("consulta")) {
            return "📅 Para agendar, me informe:\n1. Dia preferido\n2. Horário\n3. Tipo de consulta (simples/completa)\n\nOu ligue para (11) 99999-9999.";
        }

        if (texto.contains("contato") || texto.contains("telefone") || texto.contains("email") || texto.contains("falar")) {
            return "📞 (11) 99999-9999\n✉️ atendimento@exemplo.com";
        }

        return "❓ Não entendi bem. Digite *ajuda* para ver o que posso fazer!";
    }
}