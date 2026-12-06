#include "frame_clock.h"

void gtasa_frame_clock_reset(GtasaFrameClock *clock)
{
    if (!clock) {
        return;
    }

    clock->phase_units = 0;
    clock->simulation_ticks = 0;
    clock->dropped_ticks = 0;
}

uint32_t gtasa_frame_clock_advance(GtasaFrameClock *clock,
                                   uint32_t elapsed_us)
{
    uint32_t steps = 0;
    const uint32_t tick_units = GTASA_CLOCK_UNITS_PER_SECOND;

    if (!clock) {
        return 0;
    }

    if (elapsed_us > GTASA_MAX_ELAPSED_US) {
        elapsed_us = GTASA_MAX_ELAPSED_US;
    }

    clock->phase_units += elapsed_us * GTASA_TARGET_FPS;

    while (clock->phase_units >= tick_units &&
           steps < GTASA_MAX_CATCH_UP_STEPS) {
        clock->phase_units -= tick_units;
        ++steps;
    }

    /* Discard overdue whole ticks beyond the catch-up cap, retaining phase. */
    while (clock->phase_units >= tick_units) {
        clock->phase_units -= tick_units;
        ++clock->dropped_ticks;
    }

    clock->simulation_ticks += steps;
    return steps;
}
