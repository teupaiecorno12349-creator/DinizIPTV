#include "frame_clock.h"

#include <assert.h>
#include <stdio.h>

static void test_sixty_hz_input_produces_thirty_hz_updates(void)
{
    GtasaFrameClock clock;
    uint32_t updates = 0;
    unsigned i;

    gtasa_frame_clock_reset(&clock);
    for (i = 0; i < 60; ++i) {
        updates += gtasa_frame_clock_advance(&clock, 16666667ULL);
    }

    assert(updates == 30);
    assert(clock.simulation_ticks == 30);
    assert(clock.dropped_ticks == 0);
    assert(clock.phase_units < GTASA_CLOCK_UNITS_PER_SECOND);
}

static void test_jitter_still_produces_one_update(void)
{
    GtasaFrameClock clock;
    uint32_t updates;

    gtasa_frame_clock_reset(&clock);
    updates = gtasa_frame_clock_advance(&clock, 10000000ULL);
    assert(updates == 0);

    updates = gtasa_frame_clock_advance(&clock, 23333334ULL);
    assert(updates == 1);
    assert(clock.simulation_ticks == 1);
    assert(clock.dropped_ticks == 0);
    assert(clock.phase_units == 20ULL);
}

static void test_catch_up_is_bounded_and_counted(void)
{
    GtasaFrameClock clock;
    uint32_t updates;

    gtasa_frame_clock_reset(&clock);
    updates = gtasa_frame_clock_advance(&clock, 1000000000ULL);

    assert(updates == GTASA_MAX_CATCH_UP_STEPS);
    assert(clock.simulation_ticks == GTASA_MAX_CATCH_UP_STEPS);
    assert(clock.dropped_ticks == 3);
    assert(clock.phase_units == 500000000ULL);
}

static void test_null_and_reset(void)
{
    GtasaFrameClock clock;

    assert(gtasa_frame_clock_advance(0, 16666667ULL) == 0);
    gtasa_frame_clock_reset(&clock);
    (void)gtasa_frame_clock_advance(&clock, 33333334ULL);
    assert(clock.simulation_ticks == 1);

    gtasa_frame_clock_reset(&clock);
    assert(clock.phase_units == 0);
    assert(clock.simulation_ticks == 0);
    assert(clock.dropped_ticks == 0);
}

int main(void)
{
    test_sixty_hz_input_produces_thirty_hz_updates();
    test_jitter_still_produces_one_update();
    test_catch_up_is_bounded_and_counted();
    test_null_and_reset();

    puts("GTA SA 30 Hz frame-clock tests passed");
    return 0;
}
