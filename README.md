# Stream Deck

Painel de botões para a live no **OBS Studio**, **StreamElements (SE.Live)** e **Streamlabs Desktop**: troca de tela com um toque, confere o microfone e remove o ruído.

Download e página do app: [mayaraandradeportfolio.com.br/downloads](https://mayaraandradeportfolio.com.br/downloads/)

## O que tem

- **Mudar tela:** cada cena vira um botão. A cena no ar aparece marcada como *AO VIVO*. Atalhos: teclas `1` a `9`, `←` e `→`.
- **Transmissão:** iniciar e encerrar a live, gravar.
- **Microfone:** escolhe qual microfone o OBS usa (sem abrir o OBS), medidor em dB, ganho, mudo (tecla `M`).
- **Efeitos sonoros (teclas `Q`–`P`, `0` para):** cada Fonte de mídia com arquivo de som (mp3, wav, ogg…) vira um botão que toca o som na live. Se o som não estiver na tela atual, o deck coloca ele lá.
- **Conferir microfone:** mede o ruído de fundo e a sua voz, diz se está baixo, estourando ou com ruído e sugere o ajuste do noise gate.
- **Kit anti‑ruído (tecla `N`):** cria no microfone a supressão de ruído (RNNoise), o noise gate, o compressor e o limitador.
- **Reconectar sozinho** quando o OBS fecha ou cai.

## Como usar

### No computador

Abra o `index.html` no navegador, ou use como dock dentro do OBS: `Docks → Docks personalizados do navegador` e cole o endereço da página.

### No celular (Android)

Baixe o APK na [página de downloads](https://mayaraandradeportfolio.com.br/downloads/) ou nas [Releases](../../releases) deste repositório. Deixe o celular no mesmo Wi‑Fi do PC: o app procura o PC sozinho e avisa quando tiver versão nova.

## Conectar

**Pelo QR code da tela do PC (app Android 1.3 ou mais novo)**
1. No PC, abra o Stream Deck (navegador ou dock do OBS) e conecte ao OBS ou ao Streamlabs.
2. Clique em **Conectar celular**: aparece um QR code.
3. No app, toque em **Ler QR code** e aponte para a tela. O celular conecta direto no WebSocket do OBS.

No OBS, o QR code usa o mesmo formato do WebSocket do próprio OBS (`obsws://IP:PORTA/SENHA`). Quando o PC não sabe o próprio IP, ou no Streamlabs, o QR é um link do Stream Deck: o app procura o PC na rede sozinho, e quem ler com a câmera comum, sem o app, cai na página de download.

O QR code leva a senha: não deixe ele aparecer na live.

**Pelo QR code do OBS ou do Streamlabs**
1. No PC, abra o QR code de conexão:
   - OBS: `Ferramentas → Configurações do servidor WebSocket`, marque *Ativar servidor WebSocket* e clique em *Mostrar informações de conexão*.
   - Streamlabs: `Configurações → Controle remoto`.
2. No app, toque em **Ler QR code** e aponte a câmera. O IP, a porta e a senha entram sozinhos.

O leitor é o do Google Play: o app não pede permissão de câmera.

**OBS Studio / StreamElements (sem QR code)**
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

O app Android (`android/`) abre esse mesmo `index.html` numa WebView e acrescenta o que a página sozinha não faz: procurar o PC na rede Wi‑Fi, ler o QR code e avisar quando tem versão nova (`window.DeckBridge`).

## Gerar o APK

O GitHub Actions gera o APK a cada envio para a `main` (em *Actions → Artifacts*). Ao criar uma tag `v*`, o APK entra na release dessa versão. A versão fica em `android/app/build.gradle` (`versionCode` e `versionName`).

Para o APK instalar por cima das versões anteriores, ele precisa ser assinado sempre com a mesma chave. Ela fica nos secrets do repositório: `KEYSTORE_B64` (o arquivo `.p12` em base64) e `KEYSTORE_PASSWORD`.

---

Feito por [Mayara Andrade](https://mayaraandradeportfolio.com.br).
