#!/bin/bash
# DINIZ PS2 — primeira configuração após a montagem da partição SHARE.
# Executado pelo Batocera como /boot/postshare.sh.
# Mantém as escolhas do usuário após a configuração inicial.

set -eu

USERDATA="/userdata"
SYSTEM_DIR="$USERDATA/system"
CONF="$SYSTEM_DIR/batocera.conf"
MARKER="$SYSTEM_DIR/.diniz-ps2-firstboot-done"

[ -d "$USERDATA" ] || exit 0
[ -f "$MARKER" ] && exit 0

mkdir -p \
  "$USERDATA/roms/ps2" \
  "$USERDATA/bios" \
  "$SYSTEM_DIR/configs/PCSX2" \
  "$SYSTEM_DIR/saves/PCSX2"

touch "$CONF"
TMP_CONF="$(mktemp)"
# Replace only the settings owned by this first-boot profile.
grep -vE '^(system\.language|ps2\.gfxbackend|ps2\.internal_resolution|ps2\.fullboot|ps2\.anisotropic_filtering|ps2\.vsync)=' "$CONF" > "$TMP_CONF" || true
cat "$TMP_CONF" > "$CONF"
rm -f "$TMP_CONF"

cat >> "$CONF" <<'EOF'
# DINIZ PS2 — initial profile. You can change these later in the Batocera menus.
system.language=pt_BR
ps2.gfxbackend=12
ps2.internal_resolution=1
ps2.fullboot=0
ps2.anisotropic_filtering=0
ps2.vsync=0
EOF

touch "$MARKER"
sync
exit 0
