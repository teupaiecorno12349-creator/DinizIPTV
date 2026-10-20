/*
 * Minimal freestanding Xbox 360 entry-point smoke test.
 *
 * This is only to validate native PPC code generation, PE/XEX packaging,
 * and title entry. It is not a PS2 emulator and intentionally uses no imports.
 */
#include <stdint.h>

volatile uint32_t xenonps2_smoke_value = 0x58455832u;

__attribute__((noreturn)) void _start(void)
{
    xenonps2_smoke_value ^= 0x360u;
    for (;;) {
        xenonps2_smoke_value++;
        __asm__ volatile ("" ::: "memory");
    }
}
