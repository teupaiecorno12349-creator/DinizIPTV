# XenonPS2 — bootstrap XEX

Este diretório é um experimento isolado para validar uma cadeia de compilação homebrew de Xbox 360, usando a toolchain aberta OpenXeChain.

## Objetivo desta etapa

1. Compilar um pequeno executável PowerPC direcionado ao Xbox 360.
2. Linkar uma importação XAM mínima.
3. Converter o PE gerado em XEX2 com SynthXEX.
4. Guardar o arquivo e os logs como artefatos da execução do GitHub Actions.

**Este projeto ainda não é um emulador de PlayStation 2.** Também não é possível afirmar que o primeiro XEX será compatível com o console até a compilação e o teste real no Xbox.

## Ferramentas externas

- OpenXeChain/buildscript: https://github.com/OpenXeChain/buildscript
- OpenXeChain/SynthXEX: https://github.com/OpenXeChain/SynthXEX
- OpenXeChain/xecorelib: https://github.com/OpenXeChain/xecorelib

A toolchain é compilada durante a execução. Ela não distribui ferramentas ou arquivos do SDK proprietário da Microsoft.

## Obter o binário

Quando a automação terminar, abra **Actions → XenonPS2 XEX bootstrap**, selecione a execução e baixe o artefato **XenonPS2-XEX**. Se a compilação falhar, consulte **XenonPS2-build-logs** para ver o erro original.

O teste usa uma janela de mensagem do XAM como sinal de execução. Recomenda-se testar primeiro em ambiente controlado e não substituir arquivos do sistema ou do jogo.

A automação reescreve os URLs SSH dos submódulos públicos para HTTPS antes da clonagem, sem usar credenciais do XDK ou chaves SSH.

Para reduzir o tempo da primeira compilação, os submódulos são clonados superficialmente (`--depth 1`); o código da revisão fixada pelo repositório principal é preservado.
