#!/usr/bin/env python3
"""Patch the LKPlay APK resources/smali to route its original UI to Xtream Codes."""

from __future__ import annotations

import argparse
import xml.etree.ElementTree as ET
from pathlib import Path

ANDROID = "{http://schemas.android.com/apk/res/android}"
ET.register_namespace("android", "http://schemas.android.com/apk/res/android")
ET.register_namespace("app", "http://schemas.android.com/apk/res-auto")


def attr(name: str) -> str:
    return ANDROID + name


def patch_login_layout(decoded: Path) -> None:
    layouts = list((decoded / "res").rglob("activity_login.xml"))
    if not layouts:
        raise RuntimeError("activity_login.xml não foi encontrado no APK.")

    for path in layouts:
        tree = ET.parse(path)
        root = tree.getroot()
        nodes = list(root.iter())

        def by_id(resource_id: str):
            for node in nodes:
                if node.attrib.get(attr("id")) in (resource_id, "@+id/" + resource_id.split("/")[-1]):
                    return node
            return None

        list_field = by_id("@id/et_mac")
        username = by_id("@id/et_username")
        password = by_id("@id/et_password")
        connect = by_id("@id/buttonPanel")
        if list_field is None or username is None or password is None or connect is None:
            raise RuntimeError(f"Os campos originais do login não foram encontrados em {path}.")

        # The old MAC display row becomes the first editable field, keeping its
        # exact position in the original login layout.
        list_field.tag = "EditText"
        for key in ("text", "textAllCaps", "textAlignment"):
            list_field.attrib.pop(attr(key), None)
        list_field.set(attr("textColor"), "@color/lb_grey")
        list_field.set(attr("textColorHint"), "@color/lb_grey")
        list_field.set(attr("gravity"), "center")
        list_field.set(attr("background"), "@drawable/xplay_login_btn_selected")
        list_field.set(attr("padding"), "@dimen/_8sdp")
        list_field.set(attr("focusable"), "true")
        list_field.set(attr("nextFocusDown"), "@id/et_username")
        list_field.set(attr("layout_width"), "fill_parent")
        list_field.set(attr("layout_height"), "wrap_content")
        list_field.set(attr("layout_marginTop"), "@dimen/_5sdp")
        list_field.set(attr("hint"), "NOME DA LISTA")
        list_field.set(attr("singleLine"), "true")
        list_field.set(attr("imeOptions"), "actionNext")
        list_field.set(attr("inputType"), "textCapSentences")

        # Move the default focus to the first field.
        for child in list(username):
            if child.tag.endswith("requestFocus"):
                username.remove(child)
                list_field.append(child)

        username.set(attr("nextFocusUp"), "@id/et_mac")
        username.set(attr("nextFocusDown"), "@id/et_password")
        username.set(attr("imeOptions"), "actionNext")

        password.set(attr("nextFocusUp"), "@id/et_username")
        password.set(attr("nextFocusDown"), "@id/et_server")
        password.set(attr("imeOptions"), "actionNext")
        password.set(attr("inputType"), "textPassword")

        parent = None
        for candidate in root.iter():
            if username in list(candidate):
                parent = candidate
                break
        if parent is None:
            raise RuntimeError(f"Não foi possível localizar a coluna dos campos em {path}.")

        server = None
        for child in list(parent):
            if child.attrib.get(attr("id")) in ("@id/et_server", "@+id/et_server"):
                server = child
                break

        if server is None:
            server = ET.Element("EditText")
            username_index = list(parent).index(username)
            password_index = list(parent).index(password)
            insert_at = password_index + 1
            parent.insert(insert_at, server)

        server.attrib.clear()
        server.set(attr("textColor"), "@color/lb_grey")
        server.set(attr("textColorHint"), "@color/lb_grey")
        server.set(attr("gravity"), "center")
        server.set(attr("id"), "@+id/et_server")
        server.set(attr("tag"), "4")
        server.set(attr("background"), "@drawable/xplay_login_btn_selected")
        server.set(attr("padding"), "@dimen/_8sdp")
        server.set(attr("focusable"), "true")
        server.set(attr("nextFocusUp"), "@id/et_password")
        server.set(attr("nextFocusDown"), "@id/buttonPanel")
        server.set(attr("layout_width"), "fill_parent")
        server.set(attr("layout_height"), "wrap_content")
        server.set(attr("layout_marginTop"), "@dimen/_5sdp")
        server.set(attr("hint"), "SERVIDOR (COM OU SEM PORTA)")
        server.set(attr("singleLine"), "true")
        server.set(attr("imeOptions"), "actionGo")
        server.set(attr("inputType"), "textUri")

        connect.set(attr("nextFocusUp"), "@id/et_server")
        tree.write(path, encoding="utf-8", xml_declaration=True)


def patch_manifest(decoded: Path, application_id: str | None = None) -> None:
    path = decoded / "AndroidManifest.xml"
    tree = ET.parse(path)
    root = tree.getroot()
    application = root.find("application")
    if application is None:
        raise RuntimeError("Tag application não encontrada no AndroidManifest.xml.")

    for activity in application.findall("activity"):
        name = activity.attrib.get(attr("name"), "")
        if name == "com.lbpro.stream.MainActivity":
            activity.set(attr("exported"), "false")
            for item in list(activity):
                if item.tag == "intent-filter":
                    is_launcher = any(
                        child.tag == "action" and child.attrib.get(attr("name")) == "android.intent.action.MAIN"
                        for child in item
                    )
                    if is_launcher:
                        activity.remove(item)
        elif name == "com.lbpro.stream.login.LoginActivity":
            activity.set(attr("exported"), "false")

    helper_name = "com.lbpro.stream.login.XtreamLoginActivity"
    helper = None
    for activity in application.findall("activity"):
        if activity.attrib.get(attr("name")) == helper_name:
            helper = activity
            break

    if helper is None:
        helper = ET.Element("activity")
        application.insert(0, helper)

    helper.attrib.clear()
    helper.set(attr("name"), helper_name)
    helper.set(attr("exported"), "false")
    helper.set(attr("screenOrientation"), "landscape")
    helper.set(attr("theme"), "@style/Theme.AppCompat.NoActionBar.Translucent")
    for child in list(helper):
        helper.remove(child)

    # A atividade StartupActivity não desenha UI. Ela abre Home diretamente
    # quando existe uma única playlist salva e só abre o login na primeira vez.
    startup_name = "com.lbpro.stream.login.StartupActivity"
    startup = None
    for activity in application.findall("activity"):
        if activity.attrib.get(attr("name")) == startup_name:
            startup = activity
            break
    if startup is None:
        startup = ET.Element("activity")
        application.insert(0, startup)

    startup.attrib.clear()
    startup.set(attr("name"), startup_name)
    startup.set(attr("exported"), "true")
    startup.set(attr("screenOrientation"), "landscape")
    startup.set(attr("theme"), "@android:style/Theme.NoDisplay")
    for child in list(startup):
        startup.remove(child)

    intent_filter = ET.SubElement(startup, "intent-filter")
    ET.SubElement(intent_filter, "action", {attr("name"): "android.intent.action.MAIN"})
    ET.SubElement(intent_filter, "category", {attr("name"): "android.intent.category.LEANBACK_LAUNCHER"})
    ET.SubElement(intent_filter, "category", {attr("name"): "android.intent.category.LAUNCHER"})

    # Permissões de mídia para Android 13+ e armazenamento legado.
    manifest_permissions = {
        "android.permission.READ_MEDIA_IMAGES",
        "android.permission.READ_MEDIA_VIDEO",
        "android.permission.READ_MEDIA_AUDIO",
    }
    existing_permissions = {
        node.attrib.get(attr("name"))
        for node in root.findall("uses-permission")
    }
    app_index = list(root).index(application)
    for permission in sorted(manifest_permissions):
        if permission not in existing_permissions:
            root.insert(app_index, ET.Element("uses-permission", {attr("name"): permission}))
            app_index += 1

    # Uma segunda instalação precisa de applicationId próprio. Os nomes
    # das classes Java permanecem os originais para reaproveitar o app inteiro;
    # apenas a identidade Android e as authorities de providers são alteradas.
    if application_id:
        old_application_id = root.attrib.get("package", "")
        if not old_application_id:
            raise RuntimeError("Application ID original não encontrado no manifest.")
        if application_id == old_application_id:
            raise RuntimeError("O Application ID alternativo deve ser diferente do original.")
        root.set("package", application_id)
        for node in root.iter():
            authorities = node.attrib.get(attr("authorities"))
            if authorities:
                node.set(attr("authorities"), authorities.replace(old_application_id, application_id))

        # Mantém o nome LKPlay no pacote secundário, mas diferencia o ícone
        # na gaveta de aplicativos para o usuário reconhecer as duas cópias.
        application.set(attr("label"), "LKPlay 2")

    tree.write(path, encoding="utf-8", xml_declaration=True)


def patch_home_activity(decoded: Path) -> None:
    path = decoded / "smali/com/lbpro/stream/activities/HomeActivity.smali"
    text = path.read_text(encoding="utf-8")
    method_start = text.find(".method public final onCreate(Landroid/os/Bundle;)V")
    if method_start < 0:
        raise RuntimeError("HomeActivity.onCreate não encontrado.")
    method_end = text.find(".end method", method_start)
    if method_end < 0:
        raise RuntimeError("Fim de HomeActivity.onCreate não encontrado.")
    method = text[method_start:method_end]

    if "xtream_import_url" in method:
        return

    needle = (
        "    iget-object p1, p0, Lcom/lbpro/stream/activities/HomeActivity;->Y:Landroidx/constraintlayout/widget/ConstraintLayout;\n"
        "\n"
        "    invoke-virtual {p1}, Landroid/view/View;->requestFocus()Z\n"
        "\n"
        "    return-void\n"
    )
    insert = (
        "    iget-object p1, p0, Lcom/lbpro/stream/activities/HomeActivity;->Y:Landroidx/constraintlayout/widget/ConstraintLayout;\n"
        "\n"
        "    invoke-virtual {p1}, Landroid/view/View;->requestFocus()Z\n"
        "\n"
        "    # Importa a lista Xtream validada pela tela de login reaproveitada.\n"
        "    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;\n"
        "\n"
        "    move-result-object v0\n"
        "\n"
        "    const-string v1, \"xtream_import_url\"\n"
        "\n"
        "    invoke-virtual {v0, v1}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;\n"
        "\n"
        "    move-result-object v1\n"
        "\n"
        "    if-eqz v1, :xtream_import_done\n"
        "\n"
        "    iget-object v2, p0, Lcom/lbpro/stream/activities/HomeActivity;->o0:Lcom/lbpro/stream/models/WordModels;\n"
        "\n"
        "    iget-object v3, p0, Lcom/lbpro/stream/activities/HomeActivity;->r0:Lpl/droidsonroids/gif/GifImageView;\n"
        "\n"
        "    if-eqz v3, :xtream_import_start\n"
        "\n"
        "    const/4 v4, 0x0\n"
        "\n"
        "    invoke-virtual {v3, v4}, Landroid/view/View;->setVisibility(I)V\n"
        "\n"
        "    :xtream_import_start\n"
        "    invoke-virtual {p0, v1, v2}, Lm2/o;->P(Ljava/lang/String;Lcom/lbpro/stream/models/WordModels;)V\n"
        "\n"
        "    :xtream_import_done\n"
        "\n"
        "    return-void\n"
    )
    if needle not in method:
        raise RuntimeError("Ponto de entrada no fim de HomeActivity.onCreate mudou; patch abortado.")
    method = method.replace(needle, insert, 1)
    path.write_text(text[:method_start] + method + text[method_end:], encoding="utf-8")


def patch_signature_guard(decoded: Path) -> None:
    path = decoded / "smali_classes2/com/lbpro/stream/activities/HomeActivity$2.smali"
    text = path.read_text(encoding="utf-8")
    old_constructor = """.method public constructor <init>()V
    .locals 1

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-static {}, Lcom/lbpro/stream/apps/XplayConfig;->sha()Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lcom/lbpro/stream/activities/HomeActivity$2;->SHA:Ljava/lang/String;

    return-void
.end method"""
    new_constructor = """.method public constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method"""
    if old_constructor in text:
        text = text.replace(old_constructor, new_constructor, 1)

    old_check = """.method public check(Landroid/app/Activity;)V
    .locals 2

    invoke-virtual {p0, p1}, Lcom/lbpro/stream/activities/HomeActivity$2;->getSha(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v0

    iget-object v1, p0, Lcom/lbpro/stream/activities/HomeActivity$2;->SHA:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_0

    invoke-virtual {p0, p1}, Lcom/lbpro/stream/activities/HomeActivity$2;->end(Landroid/app/Activity;)V

    :cond_0
    return-void
.end method"""
    new_check = """.method public check(Landroid/app/Activity;)V
    .locals 0

    # A assinatura muda quando o APK do proprio desenvolvedor e recompilado.
    return-void
.end method"""
    if old_check not in text:
        raise RuntimeError("A verificação de assinatura de HomeActivity não foi reconhecida.")
    text = text.replace(old_check, new_check, 1)
    path.write_text(text, encoding="utf-8")


def patch_retrofit_base_url(decoded: Path) -> None:
    path = decoded / "smali_classes4/s2/f.smali"
    text = path.read_text(encoding="utf-8")
    needle = ".method public static a(Ljava/lang/String;)Ls2/a;\n    .locals 5\n"
    insertion = (
        ".method public static a(Ljava/lang/String;)Ls2/a;\n"
        "    .locals 5\n"
        "\n"
        "    # Retrofit exige que a URL-base termine em barra.\n"
        "    const-string v4, \"/\"\n"
        "    invoke-virtual {p0, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z\n"
        "    move-result v3\n"
        "    if-nez v3, :lkplay_base_ready\n"
        "    new-instance v3, Ljava/lang/StringBuilder;\n"
        "    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V\n"
        "    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;\n"
        "    move-result-object v3\n"
        "    const-string v4, \"/\"\n"
        "    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;\n"
        "    move-result-object v3\n"
        "    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;\n"
        "    move-result-object p0\n"
        "    :lkplay_base_ready\n"
    )
    if "lkplay_base_ready" in text:
        return
    if needle not in text:
        raise RuntimeError("C2502f / Retrofit baseUrl não encontrado.")
    path.write_text(text.replace(needle, insertion, 1), encoding="utf-8")


def patch_query_decoding(decoded: Path) -> None:
    path = decoded / "smali_classes2/m2/o.smali"
    text = path.read_text(encoding="utf-8")
    start = text.find(".method public final P(Ljava/lang/String;Lcom/lbpro/stream/models/WordModels;)V")
    end = text.find(".end method", start)
    if start < 0 or end < 0:
        raise RuntimeError("Importador Xtream original ActivityC2019o.P não encontrado.")
    method = text[start:end]

    old_user = (
        "    aget-object v3, v3, v4\n"
        "\n"
        "    iput-object v3, p0, Lm2/o;->H:Ljava/lang/String;\n"
    )
    new_user = (
        "    aget-object v3, v3, v4\n"
        "\n"
        "    const-string v5, \"UTF-8\"\n"
        "    invoke-static {v3, v5}, Ljava/net/URLDecoder;->decode(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;\n"
        "    move-result-object v3\n"
        "\n"
        "    iput-object v3, p0, Lm2/o;->H:Ljava/lang/String;\n"
    )
    old_pass = (
        "    aget-object v0, v0, v4\n"
        "\n"
        "    iput-object v0, p0, Lm2/o;->I:Ljava/lang/String;\n"
    )
    new_pass = (
        "    aget-object v0, v0, v4\n"
        "\n"
        "    const-string v5, \"UTF-8\"\n"
        "    invoke-static {v0, v5}, Ljava/net/URLDecoder;->decode(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;\n"
        "    move-result-object v0\n"
        "\n"
        "    iput-object v0, p0, Lm2/o;->I:Ljava/lang/String;\n"
    )
    if "URLDecoder;->decode" not in method:
        if old_user not in method or old_pass not in method:
            raise RuntimeError("Trecho do parser de usuário/senha mudou; patch abortado.")
        method = method.replace(old_user, new_user, 1)
        method = method.replace(old_pass, new_pass, 1)

    text = text[:start] + method + text[end:]
    path.write_text(text, encoding="utf-8")



def patch_cache_interval(decoded: Path) -> None:
    # O binário original usava 72.000 segundos (20 horas). O catálogo
    # deve permanecer válido durante 86.400 segundos (24 horas).
    targets = [
        decoded / "smali_classes2/m2/o.smali",
        decoded / "smali_classes2/m2/m.smali",
        decoded / "smali_classes2/m3/a.smali",
    ]
    total = 0
    for path in targets:
        if not path.is_file():
            raise RuntimeError(f"Arquivo de cache não encontrado: {path}")
        content = path.read_text(encoding="utf-8")
        count = content.count("0x11940")
        if count:
            content = content.replace("0x11940", "0x15180")
            path.write_text(content, encoding="utf-8")
            total += count
    if total < 7:
        raise RuntimeError(f"Somente {total} limites de cache foram atualizados; esperado pelo menos 7.")


def patch_vod_refresh(decoded: Path) -> None:
    # O callback antigo só substituía os filmes no Realm quando a quantidade
    # recebida mudava. Se a lista tivesse a mesma quantidade, extensões/IDs
    # antigos continuavam associados aos filmes e a reprodução podia falhar.
    path = decoded / "smali_classes2/m2/l.smali"
    content = path.read_text(encoding="utf-8")
    old = "    if-eq v1, v4, :cond_1"
    if content.count(old) == 1:
        content = content.replace(old, "    nop    # LKPLAY_ALWAYS_REFRESH_VOD", 1)
    elif content.count("    nop    # LKPLAY_ALWAYS_REFRESH_VOD") != 1:
        raise RuntimeError("A condição de atualização dos filmes não foi reconhecida.")
    path.write_text(content, encoding="utf-8")


def patch_movie_extension_fallback(decoded: Path) -> None:
    # Evita construir URLs terminadas em ".null" ou "." quando um provedor
    # deixa container_extension vazio; nesse caso o player tenta .mp4.
    path = decoded / "smali_classes4/p2/a.smali"
    content = path.read_text(encoding="utf-8")
    start = content.find(".method public static g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;")
    end = content.find(".end method", start)
    if start < 0 or end < 0:
        raise RuntimeError("Construtor de URL VOD C2241a.m5844g não encontrado.")
    method = content[start:end]
    if "lkplay_vod_extension_ready" not in method:
        needle = "    .locals 1\n\n    new-instance v0, Ljava/lang/StringBuilder;"
        replacement = """    .locals 1

    if-eqz p4, :lkplay_vod_default_extension
    invoke-virtual {p4}, Ljava/lang/String;->isEmpty()Z
    move-result v0
    if-nez v0, :lkplay_vod_default_extension
    const-string v0, "null"
    invoke-virtual {p4, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-nez v0, :lkplay_vod_default_extension
    const-string v0, "."
    invoke-virtual {p4, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :lkplay_vod_extension_ready
    const/4 v0, 0x1
    invoke-virtual {p4, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;
    move-result-object p4
    goto :lkplay_vod_extension_ready
    :lkplay_vod_default_extension
    const-string p4, "mp4"
    :lkplay_vod_extension_ready

    new-instance v0, Ljava/lang/StringBuilder;"""
        if needle not in method:
            raise RuntimeError("Ponto do construtor de URL VOD mudou.")
        method = method.replace(needle, replacement, 1)
        content = content[:start] + method + content[end:]
        path.write_text(content, encoding="utf-8")


def patch_playlist_navigation(decoded: Path) -> None:
    path = decoded / "smali/com/lbpro/stream/activities/ChangePlaylistActivity.smali"
    text = path.read_text(encoding="utf-8")
    text = text.replace(
        "Lcom/lbpro/stream/login/LoginActivity;",
        "Lcom/lbpro/stream/login/XtreamLoginActivity;"
    )
    text = text.replace(
        "Lcom/lbpro/stream/MainActivity;",
        "Lcom/lbpro/stream/login/XtreamLoginActivity;"
    )
    path.write_text(text, encoding="utf-8")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--decoded", required=True, type=Path)
    parser.add_argument("--application-id", default=None, help="Application ID Android alternativo para instalação paralela.")
    args = parser.parse_args()
    decoded = args.decoded.resolve()
    if not (decoded / "AndroidManifest.xml").is_file():
        raise SystemExit("Diretório de APK decodificado inválido.")

    patch_login_layout(decoded)
    patch_manifest(decoded, args.application_id)
    patch_home_activity(decoded)
    patch_signature_guard(decoded)
    patch_retrofit_base_url(decoded)
    patch_query_decoding(decoded)
    patch_cache_interval(decoded)
    patch_vod_refresh(decoded)
    patch_movie_extension_fallback(decoded)
    patch_playlist_navigation(decoded)

    report = decoded / "LKPLAY-XTREAM-PATCH.txt"
    report.write_text(
        "Login Xtream Codes adicionado usando activity_login original.\n"
        "Importação de catálogo reutiliza ActivityC2019o.P existente.\n"
        "Player e telas de conteúdo originais mantidos.\n"
        "URL-base Retrofit normalizada para terminar em barra.\n"
        "Parâmetros username/password decodificados antes das chamadas API.\n"
        "Catálogo preservado por 24 horas, sem limpeza em cada abertura.\n"
        "Lista de filmes substituída mesmo quando a contagem permanece igual.\n"
        "Extensão VOD ausente normalizada para mp4.\n"
        "Permissões de mídia Android 13+ declaradas e solicitadas no primeiro acesso.\n",
        encoding="utf-8",
    )
    print("LKPlay patch aplicado com sucesso.")


if __name__ == "__main__":
    main()
