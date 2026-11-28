package com.meu.lancador;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.util.*;
import java.io.*;
import java.net.*;
import org.json.*;

public class MainActivity extends Activity {
    static final int PICK = 1;
    LinearLayout root;
    List<ResolveInfo> all = new ArrayList<>(), shown = new ArrayList<>();
    PackageManager pm;
    BaseAdapter ad;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        pm = getPackageManager();
        getWindow().setStatusBarColor(0xFF1B1B2F);
        home();
    }

    void base() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF1B1B2F);
        root.setPadding(dp(16), dp(40), dp(16), dp(16));
        setContentView(root);
    }

    TextView txt(String t, int sz) {
        TextView x = new TextView(this);
        x.setText(t); x.setTextSize(sz); x.setTextColor(0xFFFFFFFF);
        x.setPadding(0, dp(6), 0, dp(6));
        return x;
    }

    Button btn(String t, int cor, View.OnClickListener l) {
        Button x = new Button(this);
        x.setText(t); x.setTextSize(18); x.setTextColor(0xFF111111);
        x.setBackgroundColor(cor); x.setOnClickListener(l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(64));
        p.setMargins(0, dp(10), 0, dp(10));
        x.setLayoutParams(p);
        return x;
    }

    void home() {
        base();
        root.addView(txt("Lançador", 32));
        root.addView(txt("Escolha uma opção", 16));
        root.addView(btn("🎮 Jogar / Abrir aplicativos", 0xFFE8A33D, v -> apps()));
        root.addView(btn("📦 Abrir APK (instalar)", 0xFF7AB8FF, v -> pickApk()));
        root.addView(btn("🧩 Funções", 0xFF8EE08E, v -> features()));
        root.addView(btn("🔑 Chaves de API", 0xFFE08ED0, v -> keysScreen()));
    }

    void apps() {
        base();
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        all = pm.queryIntentActivities(i, 0);
        Collections.sort(all, (a, c) -> a.loadLabel(pm).toString().compareToIgnoreCase(c.loadLabel(pm).toString()));
        shown = new ArrayList<>(all);
        root.addView(btn("← Voltar", 0xFFCCCCCC, v -> home()));
        EditText q = new EditText(this);
        q.setHint("Buscar aplicativo");
        q.setHintTextColor(0xFF999999);
        q.setTextColor(0xFFFFFFFF);
        root.addView(q);
        GridView g = new GridView(this);
        g.setNumColumns(4);
        g.setVerticalSpacing(dp(12));
        ad = new BaseAdapter() {
            public int getCount() { return shown.size(); }
            public Object getItem(int p) { return shown.get(p); }
            public long getItemId(int p) { return p; }
            public View getView(int p, View v, ViewGroup parent) {
                ResolveInfo r = shown.get(p);
                LinearLayout c = new LinearLayout(MainActivity.this);
                c.setOrientation(LinearLayout.VERTICAL);
                c.setGravity(Gravity.CENTER_HORIZONTAL);
                ImageView im = new ImageView(MainActivity.this);
                im.setImageDrawable(r.loadIcon(pm));
                im.setLayoutParams(new LinearLayout.LayoutParams(dp(52), dp(52)));
                TextView t = new TextView(MainActivity.this);
                t.setText(r.loadLabel(pm));
                t.setTextColor(0xFFFFFFFF); t.setTextSize(11);
                t.setMaxLines(2); t.setGravity(Gravity.CENTER);
                c.addView(im); c.addView(t);
                return c;
            }
        };
        g.setAdapter(ad);
        g.setOnItemClickListener((p, v, pos, id) -> {
            Intent l = pm.getLaunchIntentForPackage(shown.get(pos).activityInfo.packageName);
            if (l != null) startActivity(l);
        });
        q.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) {
                String f = e.toString().toLowerCase();
                shown = new ArrayList<>();
                for (ResolveInfo r : all)
                    if (r.loadLabel(pm).toString().toLowerCase().contains(f)) shown.add(r);
                ad.notifyDataSetChanged();
            }
        });
        root.addView(g, new LinearLayout.LayoutParams(-1, 0, 1f));
    }

    // ===== Para criar função nova: adicione uma linha em KEYS (se precisar de chave) e outra em features() =====
    static final String GEMINI_MODEL = "gemini-2.0-flash"; // se der erro de modelo, troque por um nome atual
    static final String[][] KEYS = {
        {"openweather", "Clima (OpenWeatherMap)", "Mostra o clima da sua cidade", "https://home.openweathermap.org/api_keys"},
        {"gemini", "Assistente (Google Gemini)", "Conversa com IA dentro do app", "https://aistudio.google.com/apikey"},
        {"news", "Notícias (NewsAPI)", "Manchetes do dia", "https://newsapi.org/register"},
        {"pexels", "Imagens (Pexels)", "Buscar fotos e papéis de parede", "https://www.pexels.com/api/new/"},
        {"youtube", "YouTube (Data API v3)", "Buscar vídeos", "https://console.cloud.google.com/apis/library/youtube.googleapis.com"}
    };

    String key(String id) { return getSharedPreferences("k", 0).getString(id, ""); }

    void scrollPage(LinearLayout list) {
        ScrollView sv = new ScrollView(this);
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
    }

    void keysScreen() {
        base();
        root.addView(btn("← Voltar", 0xFFCCCCCC, v -> home()));
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for (String[] k : KEYS) {
            list.addView(txt(k[1], 18));
            list.addView(txt(k[2], 13));
            list.addView(btn("🔑 Pegar chave (abre o site)", 0xFFE8A33D, v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(k[3])))));
            EditText e = new EditText(this);
            e.setHint("Cole a chave aqui");
            e.setHintTextColor(0xFF999999);
            e.setTextColor(0xFFFFFFFF);
            e.setSingleLine(true);
            e.setText(key(k[0]));
            list.addView(e);
            list.addView(btn("Salvar", 0xFF8EE08E, v -> {
                getSharedPreferences("k", 0).edit().putString(k[0], e.getText().toString().trim()).apply();
                Toast.makeText(this, "Chave salva", Toast.LENGTH_SHORT).show();
            }));
        }
        scrollPage(list);
    }

    void features() {
        base();
        root.addView(btn("← Voltar", 0xFFCCCCCC, v -> home()));
        root.addView(btn("🌤 Clima", 0xFFFFD27A, v -> weather()));
        root.addView(btn("🤖 Assistente (Gemini)", 0xFFB6A7FF, v -> ai()));
        for (String[] k : new String[][]{{"📰 Notícias", "news"}, {"🖼 Imagens", "pexels"}, {"▶ YouTube", "youtube"}})
            root.addView(btn(k[0] + " (em breve)", 0xFF888888, v -> Toast.makeText(this,
                (key(k[1]).isEmpty() ? "Falta salvar a chave. " : "Chave guardada. ") + "Peça para criarem essa função.", Toast.LENGTH_LONG).show()));
    }

    String http(String url, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000); c.setReadTimeout(40000);
        if (body != null) {
            c.setRequestMethod("POST");
            c.setRequestProperty("Content-Type", "application/json");
            c.setDoOutput(true);
            c.getOutputStream().write(body.getBytes("UTF-8"));
        }
        InputStream in = c.getResponseCode() < 400 ? c.getInputStream() : c.getErrorStream();
        BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        StringBuilder sb = new StringBuilder(); String l;
        while ((l = r.readLine()) != null) sb.append(l);
        return sb.toString();
    }

    void weather() {
        base();
        root.addView(btn("← Voltar", 0xFFCCCCCC, v -> features()));
        EditText city = new EditText(this);
        city.setHint("Cidade (ex: Recife)"); city.setHintTextColor(0xFF999999); city.setTextColor(0xFFFFFFFF);
        root.addView(city);
        TextView out = txt("", 20);
        root.addView(btn("Ver clima", 0xFFFFD27A, v -> {
            if (key("openweather").isEmpty()) { out.setText("Salve a chave do OpenWeatherMap em 🔑 Chaves de API."); return; }
            out.setText("Buscando...");
            new Thread(() -> {
                String res;
                try {
                    String u = "https://api.openweathermap.org/data/2.5/weather?units=metric&lang=pt_br&q="
                        + URLEncoder.encode(city.getText().toString(), "UTF-8") + "&appid=" + key("openweather");
                    JSONObject j = new JSONObject(http(u, null));
                    res = j.has("main")
                        ? j.optString("name") + ": " + Math.round(j.getJSONObject("main").getDouble("temp")) + "°C, "
                            + j.getJSONArray("weather").getJSONObject(0).optString("description")
                        : "Erro: " + j.optString("message");
                } catch (Exception e) { res = "Erro: " + e.getMessage(); }
                final String r = res;
                runOnUiThread(() -> out.setText(r));
            }).start();
        }));
        root.addView(out);
    }

    void ai() {
        base();
        root.addView(btn("← Voltar", 0xFFCCCCCC, v -> features()));
        EditText q = new EditText(this);
        q.setHint("Pergunte algo"); q.setHintTextColor(0xFF999999); q.setTextColor(0xFFFFFFFF);
        root.addView(q);
        TextView out = txt("", 16);
        root.addView(btn("Enviar", 0xFFB6A7FF, v -> {
            if (key("gemini").isEmpty()) { out.setText("Salve a chave do Gemini em 🔑 Chaves de API."); return; }
            out.setText("Pensando...");
            new Thread(() -> {
                String res;
                try {
                    JSONObject body = new JSONObject().put("contents", new JSONArray().put(new JSONObject()
                        .put("parts", new JSONArray().put(new JSONObject().put("text", q.getText().toString())))));
                    JSONObject j = new JSONObject(http("https://generativelanguage.googleapis.com/v1beta/models/"
                        + GEMINI_MODEL + ":generateContent?key=" + key("gemini"), body.toString()));
                    res = j.has("candidates")
                        ? j.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
                        : "Erro: " + j.optJSONObject("error").optString("message");
                } catch (Exception e) { res = "Erro: " + e.getMessage(); }
                final String r = res;
                runOnUiThread(() -> out.setText(r));
            }).start();
        }));
        ScrollView sv = new ScrollView(this);
        sv.addView(out);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
    }

    void pickApk() {
        if (Build.VERSION.SDK_INT >= 26 && !pm.canRequestPackageInstalls()) {
            Toast.makeText(this, "Permita instalar apps deste Lançador e volte", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName())));
            return;
        }
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        startActivityForResult(i, PICK);
    }

    @Override protected void onActivityResult(int req, int res, Intent d) {
        super.onActivityResult(req, res, d);
        if (req == PICK && res == RESULT_OK && d != null && d.getData() != null) {
            Intent v = new Intent(Intent.ACTION_VIEW);
            v.setDataAndType(d.getData(), "application/vnd.android.package-archive");
            v.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            try { startActivity(v); }
            catch (Exception e) { Toast.makeText(this, "Não consegui abrir esse arquivo", Toast.LENGTH_LONG).show(); }
        }
    }
}
