# Diniz Retro System — alvo IK316-EMCP V4.0

A meta é iniciar um Linux independente pelo microSD, sem carregar o Android, e abrir uma interface de console com RetroArch. O Android deve permanecer na eMMC e continuar disponível quando o cartão for removido.

## Identificação confirmada pelas fotos e pelo Device Info HW

- Serigrafia da PCB: `IK316-EMCP_V4.0`.
- Data/código impresso: `220714` (aparenta indicar 14/07/2022).
- SoC reportado pelo Android: Allwinner H313, plataforma `sun50iw9p1`.
- CPU: 4 × Cortex-A53.
- GPU: Mali-G31 MC1.
- RAM reportada: 1 GB.
- Armazenamento interno reportado: 8 GB.
- O Device Info HW identifica a memória como Hynix H8G4a. Esse ID é associado a um pacote eMCP Hynix com eMMC + LPDDR3, com 1 GiB de RAM; a tela também informa 8 GB de flash.
- O chip Wi-Fi exato também precisa ser confirmado; `SSV6XXX_SDIO` é o nome do driver reportado, não prova sozinho o modelo do módulo.

## Descoberta importante: existe suporte comunitário específico para IK316

Foi localizada a branch e a release comunitária [jkandasa/armbian-build — IK316 MXQ 2026-10-10](https://github.com/jkandasa/armbian-build/releases/tag/ik316_mxq_2026-10-10).

A documentação desse projeto descreve uma placa de referência IK316 eMCP com 1 GiB LPDDR3, 8 GiB eMMC e Wi-Fi iComm SV6256P. Ela tem configuração própria de U-Boot, treinamento DRAM e árvore de dispositivo; não é simplesmente uma imagem genérica H313/X96Q.

**Atenção: ainda não está validado para esta PCB V4.0.** A documentação da branch mostra fotos/identificação de uma revisão V4.1, enquanto esta unidade é V4.0. No fórum Armbian, um usuário de IK316-EMCP V4.0 relatou que imagens genéricas MiniArch/Tanix TX6S não iniciaram. Outro usuário V4.0 que testou os builds IK316 relatou o erro `DRAM: This DRAM setup is currently not supported`. O mantenedor observou que a placa poderia ter uma configuração DRAM diferente.

Portanto:
- Não gravar uma imagem MiniArch de Tanix TX6S ou X96Q por semelhança de SoC.
- Não assumir que a imagem IK316 para a revisão V4.1 inicializará a V4.0.
- Não gravar nada na eMMC.
- Antes de indicar um arquivo para o cartão, identificar a memória/treinamento DRAM da V4.0 ou obter uma imagem especificamente validada para esta revisão.

## Referências técnicas

- [Armbian: discussão IK316-EMCP V4.0 e V4.1](https://forum.armbian.com/topic/29824-tvbox-m4xq-with-ik316-emcp-10/page/4/)
- [Armbian: H313 IK316Q-EMCP V4.1 LPDDR3 — relato de boot](https://forum.armbian.com/topic/57353-help-no-boot-on-allwinner-h313-tv-box-board-ik316q-emcp_v41-lpddr3/)
- [Documentação técnica da branch IK316](https://github.com/jkandasa/armbian-build/tree/ik316/docs/ik316)
- [Release comunitária IK316](https://github.com/jkandasa/armbian-build/releases/tag/ik316_mxq_2026-10-10)

## Estado do projeto Diniz

- [x] Branch isolada `diniz-retro-system` criada no repositório DinizIPTV; a branch principal não foi alterada.
- [x] Primeira estrutura e workflow de empacotamento do projeto adicionados.
- [x] GitHub Actions validou a sintaxe inicial do instalador e criou o pacote de fontes.
- [x] PCB identificada como IK316-EMCP V4.0 pelas fotos.
- [ ] Confirmar a configuração DRAM específica da V4.0.
- [ ] Validar inicialização real por microSD sem alterar a eMMC.
- [ ] Validar HDMI, áudio, Ethernet, Wi-Fi e controle remoto.
- [ ] Adaptar a camada RetroArch ao Armbian/Debian escolhido e gerar a interface final de console.

## Aviso sobre os arquivos atuais do projeto

O `install.sh` inicial foi escrito para Arch Linux/MiniArch. O caminho de investigação agora é o Armbian com alvo IK316, baseado em Debian. **Não execute o instalador atual na TV Box**: ele ainda não foi adaptado nem validado para a imagem IK316. O workflow atual apenas verifica e empacota os arquivos; não produz uma imagem de sistema inicializável.

## Próximo passo técnico

A primeira tela do Device Info HW já identifica Hynix H8G4a e 1 GB RAM; o ID é associado a eMCP Hynix com LPDDR3 e eMMC. Portanto, não precisamos pedir outra foto apenas para descobrir o tipo de DRAM. O que ainda falta é confirmar os timings/treinamento específicos da placa V4.0, usando o firmware/boot0 original ou log UART RX/TX/GND com adaptador USB-TTL de 3,3 V. Nunca conecte 5 V nesses pads.
