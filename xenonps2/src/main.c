/*
 * XenonPS2 bootstrap test for Xbox 360.
 *
 * This is only a toolchain/import smoke test, not an emulator.
 * XamShowMessageBoxUI is exported by xam.xex at ordinal 714 in OpenXeChain's
 * xecorelib definition file.
 */
#include <stdint.h>

typedef uint16_t xenon_wchar;
typedef uint32_t xenon_dword;

#ifdef __cplusplus
extern "C" {
#endif

xenon_dword XamShowMessageBoxUI(
    xenon_dword user_index,
    const xenon_wchar *title,
    const xenon_wchar *text,
    xenon_dword button_count,
    const xenon_wchar *const *buttons,
    xenon_dword focused_button,
    xenon_dword *result,
    void *overlapped);

#ifdef __cplusplus
}
#endif

int main(void)
{
    static const xenon_wchar title[] = {
        'X','e','n','o','n','P','S','2',' ','-',' ','T','e','s','t','e',0
    };
    static const xenon_wchar message[] = {
        'X','E','X',' ','d','e',' ','t','e','s','t','e',' ','c','o','m','p','i','l','a','d','o','.',' ',
        'E','s','t','a',' ','a','p','l','i','c','a','c','a','o',' ','a','i','n','d','a',' ',
        'n','a','o',' ','e',' ','u','m',' ','e','m','u','l','a','d','o','r',' ','P','S','2','.',' ',
        'P','r','o','x','i','m','a',' ','e','t','a','p','a',':',' ','v','a','l','i','d','a','r',' ',
        'o',' ','t','o','o','l','c','h','a','i','n','.',' ',0
    };
    static const xenon_wchar close_label[] = {
        'F','e','c','h','a','r',0
    };
    static const xenon_wchar *buttons[] = { close_label };
    xenon_dword result = 0;

    /* NULL overlapped requests the synchronous form where supported. */
    XamShowMessageBoxUI(
        0,
        title,
        message,
        1,
        buttons,
        0,
        &result,
        0
    );

    return 0;
}
