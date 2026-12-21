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
- O Device Info HW identifica Hynix H8G4a; isso corresponde ao modelo da eMMC de 8 GB, não identifica o tipo de DRAM. A capacidade de 7.82 GB decimais (7.28 GiB) confirma essa associação. A RAM disponível é 1 GB, mas seu tipo/timings continuam desconhecidos.
- O chip Wi-Fi exato também precisa ser confirmado; `SSV6XXX_SDIO` é o nome do driver reportado, não prova sozinho o modelo do módulo.



## ADB sem root — resultados da unidade (20/12/2026)

ADB pela rede está conectado e comandos de consulta funcionam, mas `/proc/cmdline` retornou `Permission denied`. Não tentar contornar permissões nem obter root nesta etapa.

Propriedades reportadas pelo usuário:
- `ro.build.version.release`: `12.1` (valor falsificado pela ROM).
- `ro.build.version.sdk`: `29`, que corresponde oficialmente ao Android 10.
- `ro.hardware`: `sun50iw9p1`.
- `ro.product.board`: `exdroid` (identificador genérico de BSP/board Android; não identifica a PCB com precisão).
- `ro.boot.hardware`: `sun50iw9p1`.
- `uname -a`: Linux `localhost`, kernel `4.9.170`, compilado com `SMP PREEMPT` em 13/08/2022; arquitetura aparece na foto como `armv8l`/texto semelhante, confirmar via `uname -m` e `getprop ro.product.cpu.abi*`.
- Build observado na tela: `t1tan_p1-userdebug 10 QP1A.191105.004 eng.akrd2.20220813.152424 test-keys`.

Interpretação: SDK 29 é API 29 = Android 10. A string release `12.1` não é confiável nessa ROM, pois contradiz o SDK e o Build ID Android 10. `sun50iw9p1` é um identificador de plataforma usado em documentação H616; relatos técnicos também o associam a variantes H313/H616. Portanto ele não basta sozinho para distinguir o chip exato. A tela Device Info HW rotula o hardware como H313-based, mas a identidade SoC precisa de confirmação independente.

### Partições observadas em `/proc/partitions`

- `mmcblk1`: 7,634,944 blocos de 1 KiB (aprox. 7.28 GiB), consistente com eMMC anunciada como 8 GB decimal.
- Partições `mmcblk1p1` a `mmcblk1p17`.
- `mmcblk1boot0` e `mmcblk1boot1`: áreas de boot do dispositivo eMMC.
- `mmcblk1rpmb`: área RPMB da eMMC.
- `zram0`: bloco comprimido em RAM; não é armazenamento flash.

Essas entradas confirmam a presença de eMMC e de áreas de boot/RPMB. **Não identificam ainda os nomes/propósitos das partições Android** (boot, recovery, vendor, system, userdata etc.).

### Próximos comandos somente de leitura (ADB shell)

Executar e enviar o resultado:
```powershell
.\adb.exe shell uname -m
.\adb.exe shell getprop ro.product.cpu.abi
.\adb.exe shell getprop ro.product.cpu.abilist
.\adb.exe shell ls -l /dev/block/by-name
.\adb.exe shell ls -l /dev/block/platform
```
Se `/dev/block/by-name` não existir ou negar acesso, apenas registrar o erro. Não executar `dd`, `su`, `mount`, `chmod`, `remount`, nem comandos de escrita ou flash.

## Android original — dados das telas de Sobre o dispositivo (20/12/2026)

- A interface exibe versão `12.1`, mas o Device Info HW informa `10 (fake 12.1)`.
- O número de compilação mostrado é `t1tan_p1-userdebug 10 QP1A.191105.004 eng.akrd2.20220813.152424 test-keys`.
- O AOSP associa `QP1A.191105.004` ao Android 10.0.0_r11; a letra Q corresponde ao Android 10. A data embutida no ID é 2019-11-05, não a data em que o firmware customizado desta box foi compilado.
- A string incremental `eng.akrd2.20220813.152424` e a linha do kernel indicam uma compilação do fabricante em 13/08/2022.
- Kernel: `4.9.170`.
- Patch de segurança exibido pela interface: 05/12/2019.
- Variante de build: `userdebug`; tags: `test-keys`. Isto sugere uma build de engenharia/teste, mas não prova que `adbd` aceite root.
- A tela de número de série foi recebida; o identificador foi omitido deste documento por não ser necessário ao trabalho.

Para verificar sem depender apenas das telas, quando ADB estiver disponível, executar leituras somente:
`adb shell getprop ro.build.version.release`
`adb shell getprop ro.build.version.sdk`
`adb shell getprop ro.build.version.incremental`
`adb shell getprop ro.build.type`
`adb shell getprop ro.build.tags`
`adb shell uname -a`
Não executar `su`, não remount, não escrever em partições e não usar comandos de flash nesta etapa.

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

A primeira tela do Device Info HW já identifica Hynix H8G4a, 1 GB RAM e 8 GB flash, mas não mostra explicitamente o tipo/timings da DRAM. Há relatos de placas IK316 com LPDDR3, porém isso não prova a configuração desta V4.0. O caminho técnico é extrair o boot0 original da eMMC (normalmente a partição /dev/mmcblk0boot0, com acesso root) e inspecioná-lo com sunxi-fw; alternativa: capturar o log UART em RX/TX/GND com adaptador USB-TTL de 3,3 V. Nunca conecte 5 V nesses pads.


## Pesquisa adicional — foco estrito na V4.0

- Um tópico Armbian documenta uma IK316-EMCP V4.0 com 1 GB que não iniciou a imagem MiniArch H616 Tanix TX6S.
- No mesmo tópico, um build comunitário IK316 de outubro de 2026 foi sugerido; outro usuário V4.0 relatou que o SPL repetia `DRAM: This DRAM setup is currently not supported`. O mantenedor respondeu que a placa poderia ter uma configuração DRAM diferente.
- Há um relato brasileiro recente identificando uma IK316-EMCP V4.0 (220714) com Wi-Fi SV6256P. Isso é uma pista para identificar o módulo de rede, mas o relato sobre firmware de recuperação não comprova boot Linux pelo microSD.
- Ferramenta de investigação recomendada: `sunxi-fw`, que consegue identificar e extrair componentes de imagens Allwinner, incluindo boot0. Repositório: https://github.com/apritzel/sunxi-fw
- Fonte técnica sobre a dificuldade V4.0/DRAM: https://forum.armbian.com/topic/29824-tvbox-m4xq-with-ik316-emcp-10/page/4/
- Fonte sobre a placa V4.0 e Wi-Fi SV6256P: https://eletronicabr.com/forums/topic/463358-tv-box-mxq-pro-4k-5g-placa-ik316_emcp_v40-220714-wi-fi-sv6256p/

### Próxima ação necessária

Não testar imagens V4.1 ou X96Q aleatórias. Primeiro obter o boot0/firmware original e extrair a configuração DRAM. A leitura de `/dev/mmcblk0boot0` normalmente exige root; se não houver root, investigar pacote oficial de atualização ou log UART sem escrever na eMMC.


## ADB: arquitetura e mapa lógico de partições (20/12/2026)

Resultados fornecidos pelo usuário:
- `uname -m`: `armv8l`.
- `ro.product.cpu.abi`: `armeabi-v7a`.
- `ro.product.cpu.abilist`: `armeabi-v7a,armeabi`.
- `ro.hardware` e `ro.boot.hardware`: `sun50iw9p1`.
- `ro.product.board`: `exdroid`.
- `/dev/block/by-name` lista: `Reserved0`, `UDISK`, `boot`, `bootloader`, `cache`, `empty`, `env`, `frp`, `media_data`, `metadata`, `misc`, `mmcblk0`, `mmcblk0boot0`, `mmcblk0boot1`, `mmcblk0rpmb`, `private`, `recovery`, `super`, `vbmeta`, `vbmeta_system`, `vbmeta_vendor`.

Interpretação:
- `armv8l` indica que o kernel/sistema em execução está no modo ARM de 32 bits, apesar da família Cortex-A53 ser capaz de executar ARMv8-A de 64 bits. O ABI `armeabi-v7a` e a lista sem `arm64-v8a` confirmam que este firmware Android expõe apenas ABI de aplicativos 32-bit.
- Isso não significa que o SoC físico seja incapaz de 64 bits; apenas que o firmware atual é 32-bit.
- `exdroid` é um identificador genérico do BSP/board Android e não substitui a identificação física IK316-EMCP V4.0.
- A presença de `super` e `vbmeta*` sugere particionamento Android moderno com partições dinâmicas e verificação de boot; ainda não foi mapeado o destino de cada link simbólico.
- A foto mostra os nomes no diretório, mas não os destinos dos symlinks. Não deduzir qual `mmcblk` é a eMMC nem tamanhos de partições só pelo nome.

Próximo comando de consulta:
` .\adb.exe shell ls -l /dev/block/by-name `
(remover o espaço inicial antes do ponto ao copiar).
Também consultar `getprop ro.product.cpu.abilist64` e `getprop ro.zygote` para confirmar se o Android tem suporte a processos 64-bit. Registrar qualquer `Permission denied` sem tentar contornar.

Nunca ler nem gravar os dispositivos `bootloader`, `mmcblk0boot0`, `mmcblk0boot1`, `env`, `vbmeta` ou `super` nesta etapa. Não executar comandos de escrita/flash.


## ADB: Zygote e ABI de 64 bits (20/12/2026)

Resultados adicionais fornecidos:
- `ro.zygote`: `zygote32`.
- `ro.product.cpu.abilist64`: vazio.
- O usuário repetiu que `ls -l /dev/block/by-name` mostrou novamente apenas a lista de nomes, sem destinos visíveis na foto/saída.

Interpretação: o Android usa runtime de processos de 32 bits, coerente com `armeabi-v7a` e `armv8l`. O kernel atualmente em execução também está no modo de 32 bits. Isso caracteriza o firmware instalado; não prova, por si só, que o hardware ARM Cortex-A53 não possa inicializar um Linux de 64 bits.

A última página do tópico Armbian sobre IK316 (consultada em 20/12/2026) contém um relato de 21 de outubro de 2026: um usuário com IK316-EMCP V4.0 tentou dois builds IK316 e encontrou repetidamente `DRAM: This DRAM setup is currently not supported`. Portanto, mesmo o build mais específico disponível não está validado para todas as V4.0. Não recomendar gravação experimental sem log serial e plano de recuperação.
Fonte: https://forum.armbian.com/topic/29824-tvbox-m4xq-with-ik316-emcp-10/page/4/

Outro tópico comunitário recente identifica uma placa IK316-EMCP V4.0 (22.07.14) com Wi-Fi SV6256P e um SoC comercializado como IK316-H/H313-H616 family. O post relata uma ROM Android de outra revisão; isso **não é evidência de compatibilidade de boot Linux pelo SD**.
Fonte: https://eletronicabr.com/forums/topic/463358-tv-box-mxq-pro-4k-5g-placa-ik316_emcp_v40-220714-wi-fi-sv6256p/

### Próxima leitura ADB focalizada (somente metadados de symlinks)

Para que a resposta seja curta e mostre os destinos em uma linha por partição, executar:
```powershell
.\adb.exe shell ls -l /dev/block/by-name/boot /dev/block/by-name/recovery /dev/block/by-name/super /dev/block/by-name/vbmeta /dev/block/by-name/bootloader
```
Se o Android responder apenas com os nomes, testar individualmente:
```powershell
.\adb.exe shell readlink /dev/block/by-name/boot
.\adb.exe shell readlink /dev/block/by-name/super
.\adb.exe shell readlink /dev/block/by-name/vbmeta
```
Não executar leituras brutas dos nós de bloco. Não acessar `mmcblk1boot0`, `mmcblk1boot1`, `bootloader`, `env`, `vbmeta` ou `super` com `dd`, root ou comandos de escrita.


## ADB: destinos reportados dos links by-name (20/12/2026)

O usuário executou `readlink` e informou:
- `/dev/block/by-name/boot` → `mmcblk0p3`
- `/dev/block/by-name/super` → `mmcblk0p4`
- `/dev/block/by-name/vbmeta` → `mmcblk0p8`

**Inconsistência pendente:** a fotografia anterior de `/proc/partitions` mostra o disco de 7.6 GB e as partições como `mmcblk1` (`mmcblk1p1`...); os destinos de by-name foram relatados como `mmcblk0pN`. Não assumir que são o mesmo dispositivo sem verificar os nós de dispositivo e sysfs. A lista de /dev/block/by-name também contém os nomes dos nós de boot0/boot1/RPMB, o que é normal para eMMC.

Próxima coleta ADB somente de leitura:
```powershell
.\adb.exe shell ls -l /dev/block/mmcblk0 /dev/block/mmcblk0p3 /dev/block/mmcblk0p4 /dev/block/mmcblk0p8
.\adb.exe shell ls -l /dev/block/mmcblk1 /dev/block/mmcblk1p3 /dev/block/mmcblk1p4 /dev/block/mmcblk1p8
.\adb.exe shell cat /sys/block/mmcblk0/size
.\adb.exe shell cat /sys/block/mmcblk1/size
.\adb.exe shell cat /sys/block/mmcblk0/device/type
.\adb.exe shell cat /sys/block/mmcblk1/device/type
```
Enviar os resultados tal como aparecem. Se algum caminho não existir ou negar acesso, apenas registrar. Não fazer `dd`, não ler conteúdo bruto de partições e não executar comandos de escrita/flash.



## ADB: capacidade e tipo MMC (resultado relatado em 20/12/2026)

O usuário informou:
- `/sys/block/mmcblk1/size` = `15269888`.
- `/sys/block/mmcblk0/device/type` = `MMC`.
- As demais consultas que tentou responderam `No such file or directory`.

Linux expõe `/sys/block/<disco>/size` em unidades de setores de 512 bytes. Portanto 15,269,888 setores correspondem a 7,818,182,656 bytes, aproximadamente 7.82 GB decimais / 7.28 GiB. Isso é compatível com uma unidade comercializada como 8 GB. A origem exata ainda não foi confirmada.

`device/type = MMC` indica que o cartão/controlador anunciado pelo sysfs é do tipo MMC (a eMMC interna normalmente se apresenta assim). Em conjunto com os links `/dev/block/by-name/boot -> mmcblk0p3`, `super -> mmcblk0p4` e `vbmeta -> mmcblk0p8`, há uma boa indicação de que as partições Android nomeadas apontam para `mmcblk0`. Porém, o `/proc/partitions` fotografado antes listou `mmcblk1` com 7,634,944 blocos de 1 KiB, exatamente a mesma capacidade de 7,818,182,656 bytes. Essa divergência de numeração precisa ser resolvida; não afirmar ainda que mmcblk1 e mmcblk0 são a mesma unidade ou que o disco de 8 GB está mapeado de forma definitiva.

### Próxima leitura para resolver a numeração (somente metadados)

Executar exatamente:
```powershell
.\adb.exe shell ls -l /sys/block
.\adb.exe shell ls -l /sys/class/block
.\adb.exe shell readlink -f /dev/block/by-name/boot
.\adb.exe shell readlink -f /dev/block/by-name/super
.\adb.exe shell readlink -f /dev/block/by-name/vbmeta
.\adb.exe shell cat /sys/class/block/mmcblk0/size
.\adb.exe shell cat /sys/class/block/mmcblk1/size
```
Se algum caminho não existir, informar o erro completo. Não usar `dd`, `cat` em nós de bloco, root, remount ou gravação. Também confirmar se há algum cartão microSD inserido na TV Box durante os testes, pois ele pode criar um segundo `mmcblkN`.



## ADB: listagens de /sys/block e /sys/class/block (20/12/2026)

As fotografias mais recentes mostram:
- `/sys/block`: `dm-0` a `dm-2`, `loop0` a `loop7`, `mmcblk0`, `mmcblk0boot0`, `mmcblk0boot1`, `mmcblk0rpmb`, `ram0` a `ram15`, e `zram0`.
- `/sys/class/block`: as partições `mmcblk0p1` a `mmcblk0p17), junto dos dispositivos acima.
- Não aparece `mmcblk1) nessas duas listagens.
- `ram0)–`ram15) são dispositivos de bloco RAM; `zram0) é bloco comprimido em RAM. Não são cartões/armazenamento flash.
- `dm-0)–`dm-2) são dispositivos do device-mapper, coerentes com partições dinâmicas Android mapeadas a partir de `super).
- `loop0)–`loop7) são dispositivos loop, não armazenamento físico.

Isso torna provável que `mmcblk0) seja a eMMC física que contém as partições nomeadas Android, e confirma `mmcblk0p1)–`p17). O valor informado anteriormente para `/sys/block/mmcblk1/size` (15269888) está em conflito com as listagens atuais e precisa ser repetido; pode ter havido troca de comando/nome ao copiar. Não assumir um segundo dispositivo físico sem nova evidência.

Próxima confirmação, somente leitura:
```powershell
.\adb.exe shell cat /sys/block/mmcblk0/size
.\adb.exe shell cat /sys/block/mmcblk0/device/type
.\adb.exe shell readlink -f /dev/block/by-name/boot
.\adb.exe shell readlink -f /dev/block/by-name/super
.\adb.exe shell readlink -f /dev/block/by-name/vbmeta
```
Não acessar o conteúdo de partições; não usar `dd`, root, remount ou comandos de gravação.


## ADB: eMMC e destinos finais confirmados (20/12/2026)

O usuário confirmou:
- `/sys/block/mmcblk0/device/type` → `MMC`.
- `/sys/block/mmcblk0/size` → `15269888` setores.
- `readlink -f /dev/block/by-name/boot` → `/dev/block/mmcblk0p3`.
- `readlink -f /dev/block/by-name/super` → `/dev/block/mmcblk0p4`.
- `readlink -f /dev/block/by-name/vbmeta` → `/dev/block/mmcblk0p8`.

O tamanho em sysfs usa setores de 512 bytes: 15,269,888 × 512 = 7,818,182,656 bytes ≈ 7.82 GB decimais / 7.28 GiB. Isso corresponde a armazenamento anunciado como 8 GB. A listagem anterior de `/proc/partitions` mostrava a mesma quantidade em blocos de 1 KiB, porém sob `mmcblk1`; as listagens posteriores de `/sys/block` e `/sys/class/block` exibem apenas `mmcblk0`. A hipótese mais provável é erro de leitura/transcrição do nome anterior, e o alvo físico atual está confirmado como `mmcblk0`.

Não há indicação de um segundo armazenamento físico `mmcblk1` nesta unidade, pelas listagens atuais.

### Próximo mapeamento seguro (somente metadados)

Para identificar a tabela de partições sem ler dados brutos, coletar tamanhos e nomes das partições:
```powershell
.\adb.exe shell cat /sys/class/block/mmcblk0p1/size
.\adb.exe shell cat /sys/class/block/mmcblk0p2/size
.\adb.exe shell cat /sys/class/block/mmcblk0p3/size
.\adb.exe shell cat /sys/class/block/mmcblk0p4/size
.\adb.exe shell cat /sys/class/block/mmcblk0p5/size
.\adb.exe shell cat /sys/class/block/mmcblk0p6/size
.\adb.exe shell cat /sys/class/block/mmcblk0p7/size
.\adb.exe shell cat /sys/class/block/mmcblk0p8/size
```
Também pode consultar:
```powershell
.\adb.exe shell ls -l /sys/firmware/devicetree/base
.\adb.exe shell cat /sys/firmware/devicetree/base/model
.\adb.exe shell cat /sys/firmware/devicetree/base/compatible
```
Os caminhos do Device Tree podem estar bloqueados ou em formato binário/NUL; não tentar contornar permissões. A saída de `compatible` pode aparecer com caracteres estranhos por conter strings terminadas em NUL.

Não ler conteúdo raw das partições, não usar `dd`, nem tocar em bootloader/eMMC com escrita. O bootloader original deve permanecer intacto.



## ADB: tamanhos de partições e Device Tree (20/12/2026)

O usuário confirmou os tamanhos de `/sys/class/block`:
- `mmcblk0p3` (boot): 65,536 setores × 512 bytes = 33,554,432 bytes = 32 MiB.
- `mmcblk0p4` (super): 4,194,304 setores × 512 bytes = 2,147,483,648 bytes = 2 GiB.
- `mmcblk0p8` (vbmeta): 32,768 setores × 512 bytes = 16,777,216 bytes = 16 MiB.

Device Tree reportado:
- `/sys/firmware/devicetree/base/model`: `sun50iw9`.
- `/sys/firmware/devicetree/base/compatible`: strings reportadas como `Allwinner,h616arm` e `sun50iw9p1`.

A combinação `sun50iw9p1` / `allwinner,h616...` não distingue, por si só, H313 de H616: um relato técnico comunitário cita H313, H616 e H618 com identificadores DTB equivalentes. Portanto, manter como evidência conflitante: Device Info HW rotula o aparelho como H313-based; DT vendor usa compatibilidade H616/sun50iw9p1; a placa IK316 pode usar SoC rebatizado IK316-H. Não mudar o SoC confirmado sem identificação física/documental adicional.
Fonte comunitária: https://4pda.to/forum/index.php?showtopic=995370&st=16540 (mensagens 16558–16559).

### Correção técnica: Hynix H8G4a é o eMMC, não a DRAM

A identificação H8G4a aparece em material de reparo de memória como nome de produto eMMC Hynix. Um registro de programador relaciona H8G4a a uma User Partition de 7,818,182,656 bytes (7.28 GiB), exatamente o tamanho informado nesta unidade: 15,269,888 setores de 512 bytes. Logo, H8G4a identifica o armazenamento eMMC de 8 GB. Isso **não informa** se o 1 GB de RAM é DDR3 ou LPDDR3.
Fonte de referência técnica/reparo: https://kenotrontv.ru/files/file/8754-kivi-32h600gr-v320bj6-q01-emmc-h8g4a/ (nome eMMC H8G4a e tamanho User Partition).

O bootloader H616 tem opções de suporte para DRAM DDR3, LPDDR3, DDR4 e LPDDR4; selecionar a opção errada causa falha de treinamento. Os valores de timing precisam vir do boot0/firmware original ou de documentação exata da placa, não podem ser inferidos pelo nome H8G4a.
Fonte: https://www.mail-archive.com/u-boot@lists.denx.de/msg475720.html

### Estado atualizado

- [x] eMMC física identificada como `mmcblk0`, tipo MMC, 15,269,888 setores.
- [x] Hynix H8G4a associado ao eMMC de 8 GB, não à DRAM.
- [x] `boot` → `mmcblk0p3` (32 MiB).
- [x] `super` → `mmcblk0p4` (2 GiB).
- [x] `vbmeta` → `mmcblk0p8` (16 MiB).
- [x] DT model/compatible coletados; identificadores não diferenciam conclusivamente H313/H616.
- [ ] Confirmar o part number da DRAM e seus timings.
- [ ] Validar a cadeia de boot SD/U-Boot para a PCB V4.0 sem alterar a eMMC.



## ADB root confirmado pelo usuário (20/12/2026)

O usuário executou `adb root`, reconectou a TV Box pela rede e confirmou que `adb shell id` exibe:
`uid=0(root) gid=0(root)`.
A captura de tela não foi preservada, mas o usuário confirmou diretamente a saída. Tratar como root ADB ativo até nova evidência em contrário.

Próximas verificações devem ser estritamente de leitura:
```powershell
.\adb.exe shell id
.\adb.exe shell ls -l /dev/block/mmcblk0boot0 /dev/block/mmcblk0boot1
.\adb.exe shell cat /sys/class/block/mmcblk0boot0/size
.\adb.exe shell cat /sys/class/block/mmcblk0boot1/size
.\adb.exe shell cat /sys/class/block/mmcblk0boot0/force_ro
.\adb.exe shell cat /sys/class/block/mmcblk0boot1/force_ro
```
Ainda não copiar nem alterar os boot partitions. Depois de validar existência, tamanho e permissões, decidir se a extração binária somente de leitura do boot0 para /sdcard é necessária para analisar a configuração DRAM. Nunca escrever em `mmcblk0boot0`, `mmcblk0boot1`, `bootloader`, `env` ou partições Android.
