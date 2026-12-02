package com.lbpro.stream.login;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

/**
 * Inicializador sem interface: se já existe uma lista Xtream salva,
 * abre o HomeActivity diretamente. A tela original de login só aparece
 * na primeira configuração ou quando os dados salvos estão incompletos.
 */
public final class StartupActivity extends Activity {
    private static final String PREFS = "PREF";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String listName = prefs.getString("xtream_list_name", "").trim();
        String username = prefs.getString("user_name", "").trim();
        String password = prefs.getString("password", "");
        String rawServer = prefs.getString(
                "server_url",
                prefs.getString("xtream_server", "")
        );

        if (listName.isEmpty() || username.isEmpty() || password.isEmpty()
                || rawServer == null || rawServer.trim().isEmpty()) {
            openLogin();
            return;
        }

        try {
            String base = normalizeServer(rawServer);
            String apiUrl = buildApiUrl(base, username, password);

            // Regrava o armazenamento com apenas a lista selecionada.
            // Assim nenhum registro de playlist anterior pode ser escolhido
            // por playlist_position ou permanecer junto da lista atual.
            saveSinglePlaylist(prefs, listName, username, password, base, apiUrl);

            Intent home = new Intent();
            home.setClassName(
                    getPackageName(),
                    "com.lbpro.stream.activities.HomeActivity"
            );
            home.putExtra("xtream_import_url", apiUrl);
            home.putExtra("xtream_force_refresh", true);
            home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(home);
            overridePendingTransition(0, 0);
        } catch (Exception e) {
            openLogin();
        } finally {
            finish();
            overridePendingTransition(0, 0);
        }
    }

    private void openLogin() {
        Intent login = new Intent();
        login.setClassName(
                getPackageName(),
                "com.lbpro.stream.login.XtreamLoginActivity"
        );
        login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(login);
        overridePendingTransition(0, 0);
    }

    private String normalizeServer(String raw) throws Exception {
        String value = raw.trim().replaceAll("\\s+", "");
        if (value.isEmpty()) throw new IllegalArgumentException("Servidor vazio.");
        if (!value.contains("://")) value = "http://" + value;

        URI uri = new URI(value);
        String scheme = uri.getScheme();
        if (scheme == null || !("http".equalsIgnoreCase(scheme)
                || "https".equalsIgnoreCase(scheme))) {
            throw new IllegalArgumentException("Protocolo inválido.");
        }
        if (uri.getHost() == null || uri.getHost().isEmpty()
                || uri.getUserInfo() != null
                || uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw new IllegalArgumentException("Servidor inválido.");
        }

        String path = uri.getPath();
        if (path != null && !path.isEmpty() && !"/".equals(path)
                && !"/player_api.php".equalsIgnoreCase(path)) {
            throw new IllegalArgumentException("Informe somente o endereço-base.");
        }

        return scheme.toLowerCase(Locale.ROOT) + "://" + uri.getRawAuthority();
    }

    private String buildApiUrl(String base, String username, String password) {
        return Uri.parse(base).buildUpon()
                .appendPath("player_api.php")
                .appendQueryParameter("username", username)
                .appendQueryParameter("password", password)
                .build().toString();
    }

    private void saveSinglePlaylist(SharedPreferences prefs, String listName,
                                    String username, String password,
                                    String base, String apiUrl) throws Exception {
        String identity = UUID.nameUUIDFromBytes(
                (base + "|" + username).getBytes(StandardCharsets.UTF_8)
        ).toString();

        JSONObject row = new JSONObject();
        row.put("id", identity);
        row.put("name", listName);
        row.put("url", apiUrl);
        row.put("type", "xtream");
        row.put("is_protected", "0");

        JSONArray onlyPlaylist = new JSONArray();
        onlyPlaylist.put(row);

        JSONObject appInfo = new JSONObject();
        appInfo.put("theme", "theme_d");
        appInfo.put("expire_date", "2099-12-31");
        appInfo.put("is_trial", 2);
        appInfo.put("urls", onlyPlaylist);

        prefs.edit()
                .putString("APP_INFO_MODEL", appInfo.toString())
                .putString("xtream_list_name", listName)
                .putString("user_name", username)
                .putString("password", password)
                .putString("server_url", base)
                .putString("xtream_server", base)
                .putInt("playlist_position", 0)
                .putBoolean("is_m3u", false)
                .putLong("last_playlist_date", 0L)
                .apply();
    }
}
