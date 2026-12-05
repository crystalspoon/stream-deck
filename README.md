# Stream Deck

Painel de botões para a live no **OBS Studio**, **StreamElements (SE.Live)** e **Streamlabs Desktop**: troca de tela com um toque, confere o microfone e remove o ruído.

Download e página do app: [mayaraandradeportfolio.com.br/downloads](https://mayaraandradeportfolio.com.br/downloads/)

## O que tem

- **Mudar tela:** cada cena vira um botão. A cena no ar aparece marcada como *AO VIVO*. Atalhos: teclas `1` a `9`, `←` e `→`.
- **Transmissão:** iniciar e encerrar a live, gravar.
- **Microfone:** medidor em dB, ganho, mudo (tecla `M`).
- **Conferir microfone:** mede o ruído de fundo e a sua voz, diz se está baixo, estourando ou com ruído e sugere o ajuste do noise gate.
- **Kit anti‑ruído (tecla `N`):** cria no microfone a supressão de ruído (RNNoise), o noise gate, o compressor e o limitador.
- **Reconectar sozinho** quando o OBS fecha ou cai.

## Como usar

### No computador

Abra o `index.html` no navegador, ou use como dock dentro do OBS: `Docks → Docks personalizados do navegador` e cole o endereço da página.

### No celular (Android)

Baixe o APK na [página de downloads](https://mayaraandradeportfolio.com.br/downloads/) ou nas [Releases](../../releases) deste repositório. Deixe o celular no mesmo Wi‑Fi do PC: o app procura o PC sozinho e avisa quando tiver versão nova.

## Conectar

**OBS Studio / StreamElements**
1. No OBS: `Ferramentas → Configurações do servidor WebSocket`.
2. Marque *Ativar servidor WebSocket* (porta `4455`).
3. Clique em *Mostrar informações de conexão*, copie a senha e cole no topo do Stream Deck.
4. Clique em **Conectar**.

**Streamlabs Desktop**
1. `Configurações → Controle remoto` e clique no código QR para *Mostrar detalhes*.
2. Copie o *Token da API* e cole no topo do Stream Deck (porta `59650`).
3. Clique em **Conectar**.

Se o Windows perguntar, libere o OBS ou o Streamlabs no firewall em *Redes privadas*.

## Como funciona

Um único arquivo HTML, sem dependências. Fala direto com o OBS pelo **obs-websocket v5** e com o Streamlabs pela **API de controle remoto** (JSON‑RPC). A senha fica salva só no navegador de quem usa (`localStorage`).

---

Feito por [Mayara Andrade](https://mayaraandradeportfolio.com.br).
