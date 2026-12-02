package com.lbpro.stream.login;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

/**
 * Inicializador sem interface: solicita acesso à mídia quando necessário e,
 * depois, abre HomeActivity com a lista Xtream já salva.
 */
public final class StartupActivity extends Activity {
    private static final String PREFS = "PREF";
    private static final int STORAGE_PERMISSION_REQUEST = 7001;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (requestStoragePermissionIfNeeded()) {
            return;
        }
        continueStartup();
    }

    private boolean requestStoragePermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return false;
        }

        String[] permissions;
        if (Build.VERSION.SDK_INT >= 33) {
            permissions = new String[] {
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO
            };
        } else if (Build.VERSION.SDK_INT <= 28) {
            permissions = new String[] {
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
            };
        } else {
            permissions = new String[] {
                    Manifest.permission.READ_EXTERNAL_STORAGE
            };
        }

        boolean missing = false;
        for (String permission : permissions) {
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                missing = true;
                break;
            }
        }

        if (missing) {
            requestPermissions(permissions, STORAGE_PERMISSION_REQUEST);
            return true;
        }
        return false;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_REQUEST) {
            // A reprodução via rede continua disponível mesmo se a pessoa negar.
            continueStartup();
        }
    }

    private void continueStartup() {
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
            finishWithoutAnimation();
            return;
        }

        try {
            String base = normalizeServer(rawServer);
            String apiUrl = buildApiUrl(base, username, password);

            // Mantém uma única playlist, mas não zera a data do catálogo.
            // O importador original decide sozinho se já passaram 24 horas.
            saveSinglePlaylist(prefs, listName, username, password, base, apiUrl);

            Intent home = new Intent();
            home.setClassName(
                    getPackageName(),
                    "com.lbpro.stream.activities.HomeActivity"
            );
            home.putExtra("xtream_import_url", apiUrl);
            home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(home);
            finishWithoutAnimation();
        } catch (Exception e) {
            openLogin();
            finishWithoutAnimation();
        }
    }

    private void finishWithoutAnimation() {
        finish();
        overridePendingTransition(0, 0);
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
                .apply();
    }
}
