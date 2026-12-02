package com.lbpro.stream.login;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Login Xtream Codes plugado à tela activity_login original do LKPlay.
 * O fluxo de catálogo e o player continuam sendo os componentes originais do app.
 */
public final class XtreamLoginActivity extends Activity {
    private static final String PREFS = "PREF";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private EditText listField;
    private EditText userField;
    private EditText passwordField;
    private EditText serverField;
    private Button connectButton;
    private String originalButtonText = "CONECTAR";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        int layoutId = getResources().getIdentifier("activity_login", "layout", getPackageName());
        if (layoutId == 0) {
            Toast.makeText(this, "Não foi possível abrir a tela de acesso original.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        setContentView(layoutId);

        listField = field("et_mac");
        userField = field("et_username");
        passwordField = field("et_password");
        serverField = field("et_server");
        connectButton = (Button) findViewById(id("buttonPanel"));

        if (listField == null || userField == null || passwordField == null
                || serverField == null || connectButton == null) {
            Toast.makeText(this, "A tela de acesso não contém todos os campos necessários.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        passwordField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        originalButtonText = String.valueOf(connectButton.getText());
        prefill();
        connectButton.setOnClickListener(v -> submitLogin());
        listField.requestFocus();
        String loginError = getIntent().getStringExtra("login_error");
        if (loginError != null && !loginError.trim().isEmpty()) {
            Toast.makeText(this, loginError, Toast.LENGTH_LONG).show();
        }
    }

    private int id(String name) {
        return getResources().getIdentifier(name, "id", getPackageName());
    }

    private EditText field(String name) {
        View view = findViewById(id(name));
        return view instanceof EditText ? (EditText) view : null;
    }

    private boolean prefill() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        listField.setText(prefs.getString("xtream_list_name", ""));
        serverField.setText(prefs.getString("server_url", prefs.getString("xtream_server", "")));
        userField.setText(prefs.getString("user_name", ""));
        passwordField.setText(prefs.getString("password", ""));

        return !listField.getText().toString().trim().isEmpty()
                && !userField.getText().toString().trim().isEmpty()
                && !passwordField.getText().toString().isEmpty()
                && !serverField.getText().toString().trim().isEmpty();
    }

    private void submitLogin() {
        final String listName = listField.getText().toString().trim();
        final String username = userField.getText().toString().trim();
        final String password = passwordField.getText().toString();
        final String rawServer = serverField.getText().toString().trim();

        if (listName.isEmpty() || username.isEmpty() || password.isEmpty() || rawServer.isEmpty()) {
            Toast.makeText(this, "Preencha nome da lista, usuário, senha e servidor.", Toast.LENGTH_LONG).show();
            return;
        }

        final String base;
        final String apiUrl;
        try {
            base = normalizeServer(rawServer);
            apiUrl = Uri.parse(base).buildUpon()
                    .appendPath("player_api.php")
                    .appendQueryParameter("username", username)
                    .appendQueryParameter("password", password)
                    .build().toString();
        } catch (Exception e) {
            Toast.makeText(this, "Endereço do servidor inválido. Use, por exemplo, http://servidor.com:8080", Toast.LENGTH_LONG).show();
            return;
        }

        setConnecting(true);
        executor.execute(() -> {
            try {
                JSONObject response = requestLogin(apiUrl);
                JSONObject userInfo = response.optJSONObject("user_info");
                if (userInfo == null) {
                    String message = response.optString("message", "O servidor não retornou os dados da conta.");
                    throw new LoginException(message);
                }

                String auth = userInfo.optString("auth", "");
                String status = userInfo.optString("status", "");
                if (!auth.isEmpty() && !("1".equals(auth) || "true".equalsIgnoreCase(auth))) {
                    throw new LoginException("Usuário ou senha não conferem.");
                }
                if (!"Active".equalsIgnoreCase(status)) {
                    if ("Expired".equalsIgnoreCase(status)) {
                        throw new LoginException("Este acesso está vencido no servidor.");
                    }
                    if (!status.isEmpty()) {
                        throw new LoginException("Status da conta no servidor: " + status + ".");
                    }
                    throw new LoginException("O servidor não confirmou que a conta está ativa.");
                }

                String expiry = expiryDate(userInfo.opt("exp_date"));
                savePlaylist(listName, username, password, base, apiUrl, expiry);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Intent intent = new Intent();
                    intent.setClassName(getPackageName(), "com.lbpro.stream.activities.HomeActivity");
                    intent.putExtra("xtream_import_url", apiUrl);
                    startActivity(intent);
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    setConnecting(false);
                    String message = e.getMessage();
                    if (message == null || message.trim().isEmpty()) {
                        message = "Não foi possível conectar ao servidor Xtream Codes.";
                    }
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private String normalizeServer(String raw) throws Exception {
        String value = raw.trim().replaceAll("\\s+", "");
        if (value.isEmpty()) throw new IllegalArgumentException("Servidor vazio.");
        if (!value.contains("://")) value = "http://" + value;

        URI uri = new URI(value);
        String scheme = uri.getScheme();
        if (scheme == null || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
            throw new IllegalArgumentException("Use HTTP ou HTTPS.");
        }
        if (uri.getHost() == null || uri.getHost().isEmpty() || uri.getUserInfo() != null) {
            throw new IllegalArgumentException("Host do servidor inválido.");
        }
        if (uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw new IllegalArgumentException("Informe somente o endereço-base do servidor.");
        }
        String path = uri.getPath();
        if (path != null && !path.isEmpty() && !"/".equals(path)
                && !"/player_api.php".equalsIgnoreCase(path)) {
            throw new IllegalArgumentException("Informe o endereço-base, sem caminhos adicionais.");
        }
        return scheme.toLowerCase(Locale.ROOT) + "://" + uri.getRawAuthority();
    }

    private JSONObject requestLogin(String apiUrl) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(apiUrl).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(18000);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("Cache-Control", "no-cache");
        connection.setRequestProperty("User-Agent", "LKPlay/ XtreamClient");

        try {
            int code = connection.getResponseCode();
            InputStream stream = code >= 200 && code < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            String body = readAll(stream);
            if (code < 200 || code >= 300) {
                throw new LoginException("O servidor respondeu HTTP " + code + ".");
            }
            try {
                return new JSONObject(body);
            } catch (JSONException e) {
                throw new LoginException("O servidor não retornou uma resposta Xtream Codes válida.");
            }
        } finally {
            connection.disconnect();
        }
    }

    private String readAll(InputStream stream) throws Exception {
        if (stream == null) return "";
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) result.append(line);
        }
        return result.toString();
    }

    private String expiryDate(Object value) {
        try {
            if (value == null || JSONObject.NULL.equals(value)) {
                return "2099-12-31";
            }
            long seconds = Long.parseLong(String.valueOf(value));
            if (seconds <= 0) return "2099-12-31";
            return new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    .format(new Date(seconds * 1000L));
        } catch (Exception ignored) {
            return "2099-12-31";
        }
    }

    private void savePlaylist(String listName, String username, String password,
                              String base, String apiUrl, String expiry)
            throws JSONException {
        JSONObject row = new JSONObject();
        row.put("id", UUID.randomUUID().toString());
        row.put("name", listName);
        row.put("url", apiUrl);
        row.put("type", "xtream");
        row.put("is_protected", "0");

        JSONArray urls = new JSONArray();
        urls.put(row);

        JSONObject appInfo = new JSONObject();
        appInfo.put("theme", "theme_d");
        appInfo.put("expire_date", expiry);
        appInfo.put("is_trial", 2);
        appInfo.put("urls", urls);

        boolean isTv = getPackageManager().hasSystemFeature(PackageManager.FEATURE_LEANBACK);
        SharedPreferences.Editor edit = getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        edit.putString("APP_INFO_MODEL", appInfo.toString());
        // Guarda os quatro campos para preencher e autenticar automaticamente
        // na próxima abertura do LKPlay.
        edit.putString("xtream_list_name", listName);
        edit.putString("user_name", username);
        edit.putString("password", password);
        edit.putString("server_url", base);
        edit.putString("xtream_server", base);
        edit.putString("user_name", username);
        edit.putString("password", password);
        edit.putString("server_url", base);
        edit.putInt("playlist_position", 0);
        edit.putLong("last_playlist_date", 0L);
        edit.putBoolean("is_m3u", false);
        edit.putString("device_type", isTv ? "tv" : "mobile");
        edit.apply();
        ensureLanguagePreferences();
    }

    private void ensureLanguagePreferences() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String languageModel = prefs.getString("language_model", "");
        String languageCode = prefs.getString("language_code", "");
        if (languageModel != null && !languageModel.isEmpty()
                && languageCode != null && !languageCode.isEmpty()) {
            return;
        }
        try (InputStream input = getAssets().open("languages.json")) {
            String json = readAll(input);
            prefs.edit()
                    .putString("language_model", json)
                    .putString("language_code", "pt")
                    .apply();
        } catch (Exception ignored) {
            // O app ainda pode usar os textos padrão se o arquivo de idiomas não estiver disponível.
        }
    }

    private void setConnecting(boolean connecting) {
        connectButton.setEnabled(!connecting);
        connectButton.setText(connecting ? "CONECTANDO..." : originalButtonText);
        if (!connecting) connectButton.requestFocus();
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        return super.dispatchKeyEvent(event);
    }

    private static final class LoginException extends Exception {
        LoginException(String message) {
            super(message);
        }
    }
}
