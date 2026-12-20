#!/usr/bin/env bash
set -Eeuo pipefail

fail() { printf '\n[ERRO] %s\n' "$*" >&2; exit 1; }
info() { printf '[DINIZ RETRO] %s\n' "$*"; }

[[ "$EUID" -eq 0 ]] || fail "Execute como root: sudo bash install.sh"
[[ "$(uname -m)" == "aarch64" ]] || fail "Este pacote exige Linux AArch64. Detectado: $(uname -m)."
[[ -r /etc/os-release ]] || fail "Não foi possível identificar o sistema."
. /etc/os-release
[[ "$ID" == "arch" ]] || fail "Sistema não identificado como Arch Linux ARM / MiniArch (ID=$ID)."

ROOT_SOURCE="$(findmnt -n -o SOURCE / 2>/dev/null || true)"
ROOT_FSTYPE="$(findmnt -n -o FSTYPE / 2>/dev/null || true)"
info "Raiz atual: ${ROOT_SOURCE:-desconhecida} (${ROOT_FSTYPE:-tipo desconhecido})"
printf '\nEste instalador deve ser executado somente depois de iniciar o Linux pelo microSD.\n'
printf 'Ele instala pacotes no sistema atualmente iniciado; não grava firmware nem copia o Linux para a eMMC.\n'
read -r -p 'Confirme que o Linux atual está rodando pelo CARTÃO microSD digitando CARTAO: ' CONFIRM
[[ "$CONFIRM" == "CARTAO" ]] || fail "Confirmação não recebida. Nada foi instalado."

command -v pacman >/dev/null 2>&1 || fail "pacman não encontrado."
command -v systemctl >/dev/null 2>&1 || fail "systemd não encontrado."

info "Instalando RetroArch, interface XMB e núcleos leves."
pacman -S --needed --noconfirm \
  retroarch \
  retroarch-assets-xmb \
  libretro-core-info \
  libretro-nestopia \
  libretro-snes9x \
  libretro-genesis-plus-gx \
  libretro-gambatte \
  libretro-mgba

if ! id diniz >/dev/null 2>&1; then
  useradd --create-home --shell /bin/bash diniz
fi
for group in video audio input storage; do
  getent group "$group" >/dev/null 2>&1 && usermod -aG "$group" diniz
done

install -d -o diniz -g diniz \
  /home/diniz/ROMs/NES \
  /home/diniz/ROMs/SNES \
  /home/diniz/ROMs/Mega-Drive \
  /home/diniz/ROMs/Game-Boy \
  /home/diniz/ROMs/Game-Boy-Color \
  /home/diniz/ROMs/Game-Boy-Advance \
  /home/diniz/Saves \
  /home/diniz/States \
  /home/diniz/.config/retroarch

install -m 0644 -o diniz -g diniz retroarch.cfg /home/diniz/.config/retroarch/retroarch.cfg

cat > /home/diniz/.bash_profile <<'PROFILE'
# Abre o console somente no login local do tty1. SSH e outros TTYs continuam normais.
if [[ -z "${SSH_TTY:-}" && -z "${DISPLAY:-}" && "$(tty 2>/dev/null || true)" == "/dev/tty1" ]]; then
  /usr/bin/retroarch --menu
fi
PROFILE
chown diniz:diniz /home/diniz/.bash_profile

AGETTY="$(command -v agetty || true)"
[[ -n "$AGETTY" ]] || fail "agetty não encontrado. Os pacotes foram instalados, mas o autologin não foi configurado."
install -d /etc/systemd/system/getty@tty1.service.d
cat > /etc/systemd/system/getty@tty1.service.d/diniz-retro.conf <<EOF
[Service]
ExecStart=
ExecStart=-$AGETTY --autologin diniz --noclear %I \$TERM
EOF

systemctl enable getty@tty1.service >/dev/null
chown -R diniz:diniz /home/diniz

info "Configuração instalada. Reinicie para abrir o RetroArch no tty1."
info "ROMs: /home/diniz/ROMs | Saves: /home/diniz/Saves | States: /home/diniz/States"
info "Este script não altera Android, eMMC ou bootloader."
