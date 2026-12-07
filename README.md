# Nexus Keymapper

Aplicativo Android em desenvolvimento para configurar controles de teclado e gestos de toque em jogos.

## Estado atual — 0.1.0 (base inicial)

- Projeto Android nativo em Kotlin.
- Interface inicial escura com destaque neon verde.
- Leitura de eventos de teclado enquanto a tela do aplicativo está aberta (pressionar e soltar).
- Estrutura inicial de serviço de acessibilidade para gestos de toque.
- Solicitação da permissão de sobreposição e atalho para as configurações de acessibilidade.
- GitHub Actions para compilar o APK de depuração e anexá-lo a Releases quando uma tag `v*` for enviada.

## Compilar

O workflow de GitHub Actions compila `app/build/outputs/apk/debug/app-debug.apk` em cada push para `main`. O APK também fica disponível como artefato da execução.

Para publicar uma versão, crie e envie uma tag, por exemplo:

```bash
git tag v0.1.0
git push origin v0.1.0
```

A execução compila o APK e o anexa automaticamente à Release correspondente.

## Permissões e compatibilidade

O usuário precisa ativar manualmente o serviço de acessibilidade para permitir gestos, e conceder sobreposição para recursos flutuantes. O Android e alguns jogos podem bloquear sobreposições ou gestos simulados. Portanto, compatibilidade universal não é garantida.

Alterar a resolução global ou DPI pode exigir ADB ou permissões especiais; o app não altera essas configurações silenciosamente.

## Próximas etapas

1. Editor visual de HUD com arrastar/redimensionar.
2. Perfis de controles por jogo e persistência local.
3. Captura global de teclas com serviço de acessibilidade habilitado.
4. Menu flutuante funcional.
5. Gestos configuráveis (toque, pressionar, alternar e repetição).
6. Ferramentas de resolução com confirmação e restauração.

Este repositório ainda é uma base inicial, não um mapeador universal completo.


## Build status

A compilação Android foi validada com sucesso no GitHub Actions. A versão `v0.1.0` é uma prévia técnica: a interface e a base Android estão presentes, mas o editor completo de HUD, o mapeamento global de teclas e a resolução personalizada ainda estão em desenvolvimento.
