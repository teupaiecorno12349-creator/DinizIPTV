#ifndef GTASA360_FRAME_CLOCK_H
#define GTASA360_FRAME_CLOCK_H

#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

#define GTASA_TARGET_FPS 30u
#define GTASA_CLOCK_UNITS_PER_SECOND 1000000u
#define GTASA_MAX_ELAPSED_US 250000u
#define GTASA_MAX_CATCH_UP_STEPS 4u

typedef struct {
    uint32_t phase_units;
    uint32_t simulation_ticks;
    uint32_t dropped_ticks;
} GtasaFrameClock;

void gtasa_frame_clock_reset(GtasaFrameClock *clock);

/*
 * Accumulate elapsed monotonic microseconds and return the number of fixed
 * 1/30-second simulation updates now due. The phase is measured in
 * microseconds * GTASA_TARGET_FPS, so one complete tick is exactly 1e9 units.
 *
 * Large elapsed values are clamped and catch-up is capped. Dropped whole
 * updates are counted in clock->dropped_ticks for diagnostics.
 *
 * This function has no platform timer, sleep, rendering, or game-data calls.
 */
uint32_t gtasa_frame_clock_advance(GtasaFrameClock *clock,
                                   uint32_t elapsed_us);

#ifdef __cplusplus
}
#endif

#endif
