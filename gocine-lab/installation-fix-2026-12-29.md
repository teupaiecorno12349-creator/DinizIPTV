# Correção de instalação — GoCine TV Zero Ads v2

APK gerado: `GoCineTV-v4-89-zero-ads-fixed.apk`

SHA-256: `670a6bc8daf40c6ffc1c818ea1ae1ce887025e0c969b419d8e7995ab2e13615b`

## Causas observadas no pacote anterior
- O original possuía bloco de assinatura Android v2; o APK modificado anterior estava assinado somente com JAR/v1.
- 736 entradas armazenadas estavam desalinhadas após o reempacotamento. O manifesto define `extractNativeLibs=false`.

## Correções nesta build
- Alinhadas 993 entradas armazenadas.
- Alinhadas as 20 bibliotecas nativas `.so` em limites de 4096 bytes, como no APK original.
- Adicionado bloco de assinatura v2; assinatura JAR/v1 mantida.
- Verificada assinatura RSA v2 e digest de conteúdo v2.
- Verificada assinatura JAR/v1 e CRC do ZIP.
- Manifest e resources preservados; classes.dex, classes3.dex e classes4.dex preservados. O patch permanece em classes2.dex.

## Limitação de atualização
O certificado é novo, não a chave privada do APK original. Android não permite atualizar uma instalação com certificado diferente. Se o original estiver instalado, é preciso removê-lo antes, com possível perda de dados locais. O pacote ainda precisa de teste em TV física.
