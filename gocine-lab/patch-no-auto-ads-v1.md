# GoCine TV v4.89 — patch próprio de anúncios automáticos

**Data:** 29/12/2026  
**Entrada:** `GoCineTV-v4-89.apk`  
**Saída:** `GoCineTV-v4-89-sem-anuncios.apk`

## Alteração aplicada

Foram alterados 26 métodos de configuração em `classes2.dex`. Os getters de ativação dos espaços automáticos de publicidade passam a retornar falso/zero, incluindo:

- anúncios de abertura (app-open);
- banners e banners personalizados;
- anúncios nativos;
- intersticiais;
- ofertas promocionais ligadas aos espaços de anúncio.

Os SDKs e as declarações do Manifest não foram removidos. A alteração atua nos controles internos de ativação, para evitar interferência desnecessária no restante do app.

## Preservado

Login/autenticação, catálogo, navegação e reprodução não foram modificados diretamente. Os fluxos de anúncios recompensados iniciados voluntariamente para desbloqueio de conteúdo foram preservados nesta primeira versão.

## Validação

- 26 métodos alterados e conferidos quanto à classe, assinatura e tamanho do corpo DEX.
- Apenas `classes2.dex` foi alterado no conteúdo funcional do pacote.
- SHA-1 e Adler-32 do DEX recalculados e validados.
- Integridade ZIP aprovada.
- Assinatura APK/JAR v1 verificada.

## Limitações importantes

- Não houve teste de execução em dispositivo Android ou emulador nesta sessão. A validação foi estática.
- Esta versão remove os anúncios automáticos e promocionais; anúncios recompensados acionados explicitamente continuam preservados para não quebrar o fluxo de desbloqueio.
- Como a chave privada original de assinatura não estava disponível, esta compilação recebeu um certificado novo. Para instalar como substituição do app original, o Android pode exigir a desinstalação da versão anterior, com possível perda de dados locais.
- O APK deve ser tratado como versão de teste até ser instalado e validado na TV.
