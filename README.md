# Nexus Keymapper

Mapeador Android inicial de teclado e botões físicos para toques na tela. Está em desenvolvimento; ainda não oferece editor visual de HUD nem mira contínua pelo movimento do mouse.

## O que funciona

- Captura global de teclas e botões de mouse compatíveis por serviço de acessibilidade.
- Associação de uma tecla a um toque em coordenadas percentuais da tela.
- Persistência local dos mapeamentos, com um vínculo por tecla.
- Filtro de repetições e dimensões da tela em cache para reduzir trabalho no caminho de cada tecla.
- Gestos curtos para reduzir o tempo do toque injetado.

O atraso real depende do Android, do dispositivo e do jogo. A injeção de toques pela API de acessibilidade não equivale à entrada nativa do jogo e não garante latência zero nem compatibilidade universal.

## Como usar

1. Abra o app, conecte o teclado ou mouse e toque em **Capturar próxima tecla**.
2. Pressione a tecla ou o botão desejado. Informe X e Y como porcentagens da tela, de 0 a 100, e salve.
3. Repita para outras teclas. Para alterar uma tecla salva, capture-a novamente e salve outra posição.
4. Em **Acessibilidade**, ative o serviço Nexus Keymapper.
5. Volte ao jogo. Enquanto o serviço estiver ativo, cada tecla mapeada gera um toque na posição configurada, inclusive fora do app.

O mapeamento é global e pode acionar essa coordenada em outros apps também. Desative o serviço de acessibilidade para parar os toques. O app não solicita acesso à rede nem altera resolução/DPI.

## Compilar

O workflow de GitHub Actions compila `app/build/outputs/apk/debug/app-debug.apk` em pushes para `main` e em tags `v*`. O APK fica disponível como artefato da execução e é anexado à Release ao publicar uma tag.

Para publicar uma nova versão, incremente `versionCode` e `versionName`, crie uma tag correspondente e envie-a, por exemplo:

```bash
git tag v0.2.0
git push origin v0.2.0
```

## Limitações conhecidas

- Ainda não há editor de HUD para posicionar controles arrastando na tela.
- O movimento do mouse ainda não controla a mira; botões físicos mapeados geram toques isolados.
- Não há perfis por jogo, toque contínuo para WASD, macros ou suporte universal a dispositivos.
- Alguns jogos ou versões do Android podem bloquear teclas filtradas ou gestos simulados.
- O Android exige que o usuário ative manualmente o serviço de acessibilidade.
