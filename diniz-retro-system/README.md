# Diniz Retro System — H313 (primeira etapa)

Este projeto prepara a camada de jogos para um Linux independente, iniciado pelo microSD, com RetroArch em tela cheia. O Android não fica em execução quando a TV Box inicia pelo Linux.

## Estado real do projeto

- Projeto isolado na branch `diniz-retro-system`; a branch principal do DinizIPTV não foi alterada.
- Base candidata: MiniArch / Arch Linux ARM AArch64.
- Instalador inicial do RetroArch e núcleos leves incluído.
- Ainda falta identificar a placa-mãe, confirmar a memória DDR3/LPDDR3, validar o boot por microSD e testar vídeo/áudio/controle na TV Box real.

**Este pacote ainda não é uma imagem SD inicializável.** O instalador configura o RetroArch em uma instalação MiniArch que já tenha iniciado corretamente pelo microSD. Não grave uma imagem X96Q na box só porque ela tem H313.

## Hardware conhecido

O Device Info HW mostra Allwinner H313 / `sun50iw9p1`, Cortex-A53, Mali-G31 MC1, 1 GB de RAM e 8 GB de armazenamento interno. O nome `sun50iw9p1` identifica a família do SoC, não o modelo da placa.

Há imagens MiniArch para H313 X96Q em variantes DDR3 e LPDDR3. Também existe um relato comunitário de uma box com H313, 1 GB, 8 GB e `sun50iw9p1`, cuja placa era IK316Q-EMCP_V4.1 e que iniciou uma imagem específica X96Q. Isso não confirma que esta TV Box tenha a mesma placa.

## O que precisamos identificar antes da imagem

1. Código/revisão impresso na placa (por exemplo, `IK316Q-EMCP_V4.1`).
2. Código do chip de memória e tipo DDR3 ou LPDDR3.
3. Chip Wi-Fi, para verificar se há driver Linux.

Uma foto nítida dos dois lados da placa, com a box desligada da tomada, é o melhor caminho.

## Base Linux

MiniArch é uma distribuição Arch Linux ARM mínima com imagens SD específicas para placas SBC/TV Box:
https://github.com/warpme/miniarch

A documentação do MiniArch orienta inicializar o keyring, atualizar o sistema, reiniciar, expandir a partição e atualizar os artefatos MiniArch. Faça isso somente depois de validar que a imagem correta iniciou pelo cartão.

**Não selecione a opção de transferir o sistema para eMMC.** A meta é manter o Android na memória interna e usar o microSD para o Linux. Ao retirar o cartão, o Android original deve continuar disponível, desde que o bootloader permaneça intacto.

## Configuração do RetroArch

Depois que MiniArch já estiver funcionando pelo microSD:

1. Siga o Quick Start do MiniArch.
2. Não transfira o sistema para eMMC.
3. Copie este diretório para a box e execute como root: `bash install.sh`.
4. Reinicie. O usuário local `diniz` fará login automático no tty1 e abrirá o RetroArch.

O instalador precisa de internet para baixar os pacotes. Não inclui ROMs nem BIOS. Use apenas conteúdo que você tenha direito de usar.

## Perfil inicial de desempenho

A primeira versão prioriza NES, Game Boy / Game Boy Color, Game Boy Advance, Mega Drive e SNES. PS1 será avaliado depois dos testes. Dreamcast, PSP e PS2 não são metas desta primeira versão com 1 GB de RAM.

## Segurança

- O instalador exige Linux AArch64 e Arch Linux.
- Pede confirmação de que o sistema atual está rodando pelo microSD.
- Não contém comandos de flash, gravação de bootloader ou cópia para eMMC.
- O Android da memória interna não é modificado pelo instalador.
