# DINIZ PS2 — sistema de jogos inicializável pelo pendrive

**Não é um programa portátil do Windows.** É uma imagem de sistema operacional Linux baseada no Batocera 44. O computador inicia diretamente pelo pendrive e abre uma interface de videogame; o Windows instalado no HD não precisa ser iniciado e não é alterado.

## Hardware-alvo

- Intel Core i3-3220 (Ivy Bridge, 2 núcleos / 4 threads, 3,30 GHz)
- 16 GB DDR3 1600 MHz em dual channel
- NVIDIA GeForce GTX 550 Ti 2 GB (Fermi)
- PC x86-64 antigo, Windows 10 no disco interno

A imagem usa a variante **x86_64 normal/PC antigo**, não a variante x86_64-v3 (Haswell+). O perfil de inicialização seleciona o driver NVIDIA legado 390, que inclui a GeForce GTX 550 Ti, e define o PCSX2 em OpenGL e resolução interna nativa 1x.

## O que o sistema prepara

- EmulationStation como interface de console, com controle e navegação por teclado.
- PCSX2 para jogos de PlayStation 2.
- Idioma inicial: português do Brasil.
- Renderização PS2: OpenGL.
- Resolução interna PS2: 1x / nativa.
- Pastas de ROMs PS2, BIOS, configurações e saves.
- Inicialização pelo USB, sem instalar no HD interno.

## Como gravar o pendrive

1. Baixe o artefato **Diniz-PS2-Boot-USB** na execução concluída do GitHub Actions (arquivo .img.gz dentro do ZIP do artefato).
2. Extraia o .img.gz do ZIP. Descompacte também o .img.gz para obter o arquivo .img.
3. Grave o .img inteiro no pendrive usando Raspberry Pi Imager (Use custom), balenaEtcher ou outro gravador de imagens. **A gravação apaga tudo que estiver no pendrive.**
4. Use um pendrive de pelo menos 16 GB; um de 32 GB ou mais é recomendado. USB 3.0 é preferível.
5. Conecte o pendrive ao PC e ligue. Abra o menu de boot da placa-mãe (normalmente F8, F11 ou F12) e selecione o USB. Em UEFI, desative Secure Boot caso impeça a inicialização.
6. Na primeira inicialização, aguarde a criação/expansão da partição de dados. Não desligue o computador nesse processo.

## BIOS e jogos

O sistema **não inclui BIOS nem jogos comerciais**.

- Copie uma BIOS obtida do seu próprio PlayStation 2 para a pasta bios da partição de dados do Batocera.
- Copie imagens dos jogos que você possui para roms/ps2. Formatos comuns: ISO, CHD, CSO e CUE/BIN.
- Reinicie a interface ou use Atualizar lista de jogos.
- Configure o controle em Configurações de Controle.

A pasta de dados do Batocera é chamada SHARE ou userdata dependendo de como for exibida. A partição de dados padrão é ext4 e não fica normalmente acessível pelo Explorador de Arquivos do Windows. É possível copiar ROMs pela rede (compartilhamento Batocera) ou por Linux.

## Desempenho esperado: importante

O PCSX2 lista como mínimo CPU x86-64 com SSE4.1, dois núcleos físicos com SMT, GPU compatível com OpenGL 3.3/Vulkan 1.1 e 8 GB de RAM. O i3-3220 e os 16 GB atendem à parte mínima de CPU/RAM, mas o processador não tem AVX2 e fica abaixo do perfil moderado recomendado (4 núcleos e AVX2). Portanto, **não é correto prometer todos os jogos a 100%**.

Comece com resolução 1x. Jogos leves podem rodar bem; títulos exigentes (por exemplo, jogos 3D pesados) podem apresentar lentidão. O modo de renderização OpenGL e o driver legado são selecionados por compatibilidade com a GTX 550 Ti, mas a experiência ainda depende do driver, do jogo e da placa-mãe.

## Recuperação e segurança

- Retirar o pendrive e ligar novamente deve iniciar o Windows como antes, desde que a ordem de boot volte ao disco interno.
- Não escolha a opção de instalar Batocera no disco interno.
- Não retire o pendrive durante jogo, gravação de save ou desligamento.
- A imagem é uma personalização de configuração sobre a distribuição Batocera; o projeto original e suas licenças pertencem aos seus autores.

## Fontes oficiais

- Batocera 44: https://www.batocera.org/
- Guia de instalação: https://wiki.batocera.org/install_batocera
- Hardware NVIDIA: https://wiki.batocera.org/supported_pc_hardware
- Sistema PS2: https://wiki.batocera.org/systems:ps2
- Requisitos PCSX2: https://pcsx2.net/docs/setup/requirements/
