/*
 * GTA SA Xbox 360 foundation probe.
 *
 * This only proves the 30 Hz scheduler can be included in a native PowerPC
 * XEX. The synthetic time source is deliberately not a console timer.
 */
#include <stdint.h>

#include "frame_clock.h"

volatile uint32_t gtasa360_initialized_marker = 0x47544153u;
volatile uint32_t gtasa360_probe_simulation_ticks = 0;
volatile uint32_t gtasa360_probe_dropped_ticks = 0;
volatile uint32_t gtasa360_probe_phase_units = 0;

__attribute__((noreturn)) void _start(void)
{
    GtasaFrameClock clock;
    gtasa_frame_clock_reset(&clock);

    for (;;) {
        /* Two synthetic 60 Hz intervals produce one 30 Hz update. */
        const uint32_t steps =
            gtasa_frame_clock_advance(&clock, 16667u);

        gtasa360_initialized_marker ^= (steps + 1u);
        gtasa360_probe_simulation_ticks += steps;
        gtasa360_probe_dropped_ticks = (uint32_t)clock.dropped_ticks;
        gtasa360_probe_phase_units = clock.phase_units;
        __asm__ volatile ("" ::: "memory");
    }
}
