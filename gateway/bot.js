const { Client, LocalAuth } = require('whatsapp-web.js');
const qrcode = require('qrcode-terminal');
const express = require('express');
const axios = require('axios');
const fs = require('fs');
const path = require('path');

// ============================================
// CONFIGURAÇÕES
// ============================================
const JAVA_URL = 'http://localhost:8080/api/mensagens';
const PORTA_GATEWAY = 3000;

// Carrega respostas do JSON
const respostasPath = path.join(__dirname, '..', 'respostas.json');
let respostas = {};

try {
    const dados = fs.readFileSync(respostasPath, 'utf8');
    respostas = JSON.parse(dados);
    console.log('✅ Respostas carregadas do JSON');
} catch (err) {
    console.log('⚠️ Não conseguiu carregar respostas.json:', err.message);
}

// ============================================
// CLIENTE WHATSAPP
// ============================================
const client = new Client({
    authStrategy: new LocalAuth({ 
        dataPath: './sessao' 
    }),
    puppeteer: {
        headless: true,
        args: ['--no-sandbox', '--disable-setuid-sandbox']
    }
});

// Evento QR Code
client.on('qr', (qr) => {
    console.log('\n📱 Escaneie o QR Code abaixo com seu WhatsApp:\n');
    qrcode.generate(qr, { small: true });
});

// Evento pronto
client.on('ready', () => {
    console.log('✅ Bot conectado e pronto!');
    console.log(`📡 Gateway rodando em http://localhost:${PORTA_GATEWAY}`);
    console.log('🤖 Aguardando mensagens...\n');
});

// Evento autenticado
client.on('authenticated', () => {
    console.log('🔐 Sessão autenticada!');
});

// Evento desconectado
client.on('disconnected', (reason) => {
    console.log('❌ Desconectado:', reason);
    client.initialize();
});

// ============================================
// PROCESSAMENTO DE MENSAGENS
// ============================================

// Busca resposta no JSON local
function buscarRespostaLocal(mensagem) {
    const texto = mensagem.toLowerCase().trim();
    
    for (const categoria of Object.values(respostas)) {
        for (const palavra of categoria.palavras) {
            if (texto.includes(palavra.toLowerCase())) {
                return categoria.resposta;
            }
        }
    }
    return null;
}

// Processa mensagem recebida
async function processarMensagem(msg) {
    // Ignora status e mensagens de grupo (opcional)
    if (msg.from === 'status@broadcast') return;
    if (msg.from.endsWith('@g.us')) return; // ignora grupos

    const numero = msg.from.replace('@c.us', '');
    const textoOriginal = msg.body;
    
    console.log(`\n📩 Mensagem de ${msg._data.notifyName || numero}:`);
    console.log(`   "${textoOriginal}"`);

    // Tenta Java primeiro (se estiver rodando)
    let resposta = null;
    let usouJava = false;

    try {
        const respostaJava = await axios.post(`${JAVA_URL}/receber`, {
            numero: numero,
            nome: msg._data.notifyName || 'Desconhecido',
            mensagem: textoOriginal,
            horario: new Date().toISOString()
        }, { timeout: 5000 });

        if (respostaJava.data && respostaJava.data.responder) {
            resposta = respostaJava.data.texto;
            usouJava = true;
            console.log('   🤖 Resposta do Java');
        }
    } catch (err) {
        // Java não está rodando, usa resposta local
        console.log('   ⚠️ Java indisponível, usando resposta local');
    }

    // Se Java não respondeu, busca no JSON local
    if (!resposta) {
        resposta = buscarRespostaLocal(textoOriginal);
    }

    // Se não achou nada, resposta padrão
    if (!resposta) {
        resposta = '❓ Não entendi bem. Digite *ajuda* para ver o que posso fazer!';
    }

    // Envia resposta
    try {
        await msg.reply(resposta);
        console.log('   ✅ Resposta enviada');
        
        if (!usouJava) {
            console.log('   📦 (resposta do JSON local)');
        }
    } catch (err) {
        console.error('   ❌ Erro ao enviar:', err.message);
    }
}

// Listener de mensagens
client.on('message', processarMensagem);

// ============================================
// API EXPRESS (para Java chamar de volta)
// ============================================
const app = express();
app.use(express.json());

// Health check
app.get('/', (req, res) => {
    res.json({ 
        status: 'online', 
        conectado: client.info ? true : false 
    });
});

// Enviar mensagem proativa (Java chama aqui)
app.post('/enviar', async (req, res) => {
    const { numero, mensagem } = req.body;
    
    if (!numero || !mensagem) {
        return res.status(400).json({ erro: 'Número e mensagem são obrigatórios' });
    }

    const chatId = numero.includes('@c.us') ? numero : `${numero}@c.us`;
    
    try {
        await client.sendMessage(chatId, mensagem);
        console.log(`\n📤 Mensagem proativa para ${numero}: "${mensagem}"`);
        res.json({ enviado: true, para: numero });
    } catch (err) {
        console.error('❌ Erro ao enviar proativa:', err.message);
        res.status(500).json({ erro: err.message });
    }
});

// Recarregar respostas sem reiniciar
app.post('/recarregar', (req, res) => {
    try {
        const dados = fs.readFileSync(respostasPath, 'utf8');
        respostas = JSON.parse(dados);
        res.json({ recarregado: true, categorias: Object.keys(respostas).length });
    } catch (err) {
        res.status(500).json({ erro: err.message });
    }
});

// ============================================
// INICIALIZAÇÃO
// ============================================
client.initialize();
app.listen(PORTA_GATEWAY, () => {
    console.log('\n🚀 Iniciando WhatsApp Gateway...\n');
});