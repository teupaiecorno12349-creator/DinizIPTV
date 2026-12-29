# GoCine TV v4.89 — patch de anúncios zero (v2)

**Data:** 29/12/2026  
**Arquivo:** `GoCineTV-v4-89-zero-ads.apk`  
**SHA-256:** `535b8bfac85a027c56ea644d39c0d2badab4aa506fdd1ef7dfc5c003ab04fbaf`

## Alterações

A v2 mantém os 26 controles automáticos já desativados e adiciona 9 alterações direcionadas a anúncios recompensados e ao bloqueio por anúncio:

- Desativa os provedores recompensados Mintegral, Pangle e Unity no modelo Ads.
- Desativa os mesmos provedores no modelo Settings.
- Faz `getEnableAdsUnlock()` retornar 0.
- Faz `getWachAdsToUnlock()` e `getWachAdsToUnlockPlayer()` retornarem 0, retirando a quantidade obrigatória de anúncios para desbloqueio de episódios/conteúdo e reprodução.

Total: **35 métodos getters** alterados em `classes2.dex`.

## Validação estática

- Somente `classes2.dex` mudou entre os DEX; `classes.dex`, `classes3.dex` e `classes4.dex` permaneceram idênticos.
- Manifest, recursos e bibliotecas foram mantidos.
- Checksums SHA-1 e Adler-32 do DEX conferidos.
- Integridade ZIP aprovada.
- Assinatura JAR/v1 verificada.

## Limites

A build não foi executada em aparelho/TV nesta sessão. Portanto, a remoção da exigência de anúncio estática está aplicada, mas a navegação de cada fluxo de desbloqueio ainda precisa ser validada em runtime. Os SDKs continuam dentro do APK, embora os controles de ativação identificados estejam desligados.

O APK tem um certificado de teste novo porque a chave original não foi fornecida; uma atualização sobre a versão instalada pode exigir a desinstalação anterior e causar perda de dados locais.