/*
 * Native Xbox 360 platform probe for the TLOU360 research workspace.
 *
 * This validates PPC code generation and XEX packaging only. It is not
 * The Last of Us code, an asset loader, or a playable game.
 */
#include <stdint.h>

volatile uint32_t tlou360_probe_marker = 0x544C4F55u;
volatile uint32_t tlou360_probe_ticks = 0;

__attribute__((noreturn)) void _start(void)
{
    tlou360_probe_marker ^= 0x333630u;
    for (;;) {
        ++tlou360_probe_ticks;
        __asm__ volatile ("" ::: "memory");
    }
}
