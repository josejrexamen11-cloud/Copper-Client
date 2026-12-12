package com.copper.client;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ModHubActivity extends Activity {
    private static final int BG = 0xFF090A0C, PANEL = 0xFF17120F, COPPER = 0xFFE09A68;
    private static final int TEXT = 0xFFF4EEE9, MUTED = 0xFFAA9B91, LINE = 0xFF493327;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private LinearLayout results;
    private EditText search;
    private Spinner provider, loader, version;
    private TextView status;
    private ProgressBar progress;
    private String curseForgeKey = "";

    private static class ModItem {
        String provider, id, title, description, author;
        long downloads;
        String fileId;
        String downloadUrl;
        String fileName;
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildUi();
        showInstalled();
    }

    private GradientDrawable bg(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold ? 1 : 0));
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value); b.setTextSize(10); b.setTextColor(COPPER);
        b.setAllCaps(false); b.setBackground(bg(PANEL, LINE, 10));
        return b;
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(12));
        root.setBackgroundColor(BG);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = label("‹", 30, COPPER, true);
        back.setGravity(Gravity.CENTER);
        top.addView(back, new LinearLayout.LayoutParams(dp(42), dp(42)));
        back.setOnClickListener(v -> finish());
        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);
        heading.addView(label("MOD HUB", 20, TEXT, true));
        heading.addView(label("MODRINTH  •  CURSEFORGE", 9, MUTED, true));
        top.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(top);

        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.HORIZONTAL);
        filters.setPadding(0, dp(12), 0, dp(8));
        provider = spinner(new String[]{"Modrinth", "CurseForge"});
        loader = spinner(new String[]{"Fabric", "Forge", "NeoForge"});
        version = spinner(new String[]{"1.21.11", "1.21.10", "1.21.8", "1.21.5", "1.20.1"});
        filters.addView(provider, new LinearLayout.LayoutParams(0, dp(44), 1.1f));
        filters.addView(loader, new LinearLayout.LayoutParams(0, dp(44), 1));
        filters.addView(version, new LinearLayout.LayoutParams(0, dp(44), 1));
        root.addView(filters);

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(TEXT); search.setHintTextColor(MUTED);
        search.setHint("Search Minecraft mods");
        search.setTextSize(12);
        search.setPadding(dp(12), 0, dp(8), 0);
        search.setBackground(bg(PANEL, LINE, 10));
        searchRow.addView(search, new LinearLayout.LayoutParams(0, dp(46), 1));
        Button find = button("SEARCH");
        LinearLayout.LayoutParams findP = new LinearLayout.LayoutParams(dp(94), dp(46));
        findP.setMargins(dp(8), 0, 0, 0);
        searchRow.addView(find, findP);
        find.setOnClickListener(v -> searchMods());
        root.addView(searchRow);

        status = label("Choose a source, loader and Minecraft version.", 10, MUTED, false);
        status.setPadding(dp(2), dp(9), 0, dp(5));
        root.addView(status);
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setVisibility(View.GONE);
        root.addView(progress, new LinearLayout.LayoutParams(-1, dp(3)));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        results.setPadding(0, dp(10), 0, dp(12));
        scroll.addView(results);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView footer = label("Downloaded files are saved in Copper Client's private mod folder. They are not active until a compatible Minecraft runtime and loader are installed.", 9, MUTED, false);
        footer.setPadding(dp(3), dp(8), dp(3), 0);
        root.addView(footer);
        setContentView(root);
    }

    private Spinner spinner(String[] values) {
        Spinner s = new Spinner(this);
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, values);
        s.setAdapter(a);
        s.setBackground(bg(PANEL, LINE, 9));
        return s;
    }

    private void searchMods() {
        String query = search.getText().toString().trim();
        if (query.isEmpty()) { search.setError("Enter a mod name"); return; }
        String source = provider.getSelectedItem().toString();
        if (source.equals("CurseForge") && curseForgeKey.isEmpty()) {
            askCurseForgeKey(() -> performSearch(query, source));
        } else performSearch(query, source);
    }

    private void askCurseForgeKey(Runnable after) {
        EditText key = new EditText(this);
        key.setSingleLine(true); key.setHint("CurseForge API key");
        key.setInputType(129);
        new AlertDialog.Builder(this).setTitle("CurseForge API access")
            .setMessage("CurseForge requires an API key. Enter your own key for this session. Copper Client does not save it.")
            .setView(key).setNegativeButton("CANCEL", null)
            .setPositiveButton("CONTINUE", (d, w) -> {
                curseForgeKey = key.getText().toString().trim();
                if (curseForgeKey.isEmpty()) toast("An API key is required for CurseForge.");
                else after.run();
            }).show();
    }

    private void performSearch(String query, String source) {
        setBusy(true, "Searching " + source + "…");
        String selectedLoader = loader.getSelectedItem().toString().toLowerCase(Locale.ROOT);
        String selectedVersion = version.getSelectedItem().toString();
        io.execute(() -> {
            try {
                List<ModItem> found = source.equals("Modrinth")
                    ? searchModrinth(query, selectedLoader, selectedVersion)
                    : searchCurseForge(query, selectedLoader, selectedVersion);
                runOnUiThread(() -> {
                    setBusy(false, found.size() + " results • " + source);
                    render(found);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setBusy(false, "Search failed: " + safeMessage(e));
                    toast("Could not load mod results.");
                });
            }
        });
    }

    private List<ModItem> searchModrinth(String query, String gameLoader, String gameVersion) throws Exception {
        String facets = "[[\\"project_type:mod\\"],[\\"versions:" + gameVersion + "\\"],[\\"categories:" + gameLoader + "\\"]]";
        String url = "https://api.modrinth.com/v2/search?query=" + enc(query)
            + "&facets=" + enc(facets) + "&limit=30&index=relevance";
        JSONObject data = getJson(url, null);
        JSONArray hits = data.optJSONArray("hits");
        List<ModItem> out = new ArrayList<>();
        if (hits == null) return out;
        for (int i = 0; i < hits.length(); i++) {
            JSONObject p = hits.optJSONObject(i);
            if (p == null) continue;
            ModItem m = new ModItem();
            m.provider = "Modrinth"; m.id = p.optString("project_id");
            m.title = p.optString("title", "Unknown mod");
            m.description = p.optString("description", "");
            m.author = p.optString("author", "Unknown author");
            m.downloads = p.optLong("downloads");
            out.add(m);
        }
        return out;
    }

    private List<ModItem> searchCurseForge(String query, String gameLoader, String gameVersion) throws Exception {
        int loaderId = gameLoader.equals("fabric") ? 4 : gameLoader.equals("neoforge") ? 6 : 1;
        String url = "https://api.curseforge.com/v1/mods/search?gameId=432&classId=6"
            + "&searchFilter=" + enc(query) + "&gameVersion=" + enc(gameVersion)
            + "&modLoaderType=" + loaderId + "&pageSize=30&sortField=2&sortOrder=desc";
        JSONObject data = getJson(url, curseForgeKey);
        JSONArray hits = data.optJSONArray("data");
        List<ModItem> out = new ArrayList<>();
        if (hits == null) return out;
        for (int i = 0; i < hits.length(); i++) {
            JSONObject p = hits.optJSONObject(i);
            if (p == null) continue;
            ModItem m = new ModItem();
            m.provider = "CurseForge"; m.id = String.valueOf(p.optLong("id"));
            m.title = p.optString("name", "Unknown mod");
            m.description = p.optString("summary", "");
            m.downloads = p.optLong("downloadCount");
            JSONArray authors = p.optJSONArray("authors");
            m.author = authors != null && authors.length() > 0 ? authors.optJSONObject(0).optString("name", "Unknown author") : "Unknown author";
            JSONArray files = p.optJSONArray("latestFilesIndexes");
            if (files != null) for (int j = 0; j < files.length(); j++) {
                JSONObject f = files.optJSONObject(j);
                if (f != null && gameVersion.equals(f.optString("gameVersion"))
                    && f.optInt("modLoader") == loaderId) { m.fileId = String.valueOf(f.optLong("fileId")); break; }
            }
            out.add(m);
        }
        return out;
    }

    private void render(List<ModItem> items) {
        results.removeAllViews();
        if (items.isEmpty()) {
            results.addView(label("No matching mods found for this version and loader.", 12, MUTED, false));
            return;
        }
        for (ModItem item : items) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(13), dp(11), dp(13), dp(11));
            card.setBackground(bg(PANEL, LINE, 12));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.setMargins(0, 0, 0, dp(8));
            results.addView(card, cp);
            card.addView(label(item.title, 14, TEXT, true));
            card.addView(label(item.author + "  •  " + String.format(Locale.US, "%,d downloads", item.downloads), 9, COPPER, true));
            TextView desc = label(item.description, 10, MUTED, false);
            desc.setMaxLines(3); desc.setPadding(0, dp(5), 0, dp(8));
            card.addView(desc);
            Button install = button("GET MOD");
            card.addView(install, new LinearLayout.LayoutParams(-1, dp(38)));
            install.setOnClickListener(v -> install(item));
        }
    }

    private void install(ModItem item) {
        setBusy(true, "Preparing " + item.title + "…");
        String gameLoader = loader.getSelectedItem().toString().toLowerCase(Locale.ROOT);
        String gameVersion = version.getSelectedItem().toString();
        io.execute(() -> {
            try {
                String downloadUrl;
                String fileName;
                if (item.provider.equals("Modrinth")) {
                    String endpoint = "https://api.modrinth.com/v2/project/" + enc(item.id)
                        + "/version?loaders=" + enc("[\"" + gameLoader + "\"]")
                        + "&game_versions=" + enc("[\"" + gameVersion + "\"]");
                    JSONArray versions = getJsonArray(endpoint, null);
                    if (versions.length() == 0) throw new Exception("No compatible file is published for " + gameVersion + " / " + gameLoader + ".");
                    JSONObject selected = versions.getJSONObject(0);
                    JSONArray files = selected.optJSONArray("files");
                    if (files == null || files.length() == 0) throw new Exception("This mod version has no downloadable file.");
                    JSONObject file = files.getJSONObject(0);
                    for (int i = 0; i < files.length(); i++) if (files.getJSONObject(i).optBoolean("primary")) { file = files.getJSONObject(i); break; }
                    downloadUrl = file.getString("url");
                    fileName = file.optString("filename", item.title.replaceAll("[^A-Za-z0-9._-]", "_") + ".jar");
                } else {
                    if (item.fileId == null) throw new Exception("No compatible file was listed. Try another version or loader.");
                    JSONObject fileData = getJson("https://api.curseforge.com/v1/mods/" + item.id + "/files/" + item.fileId + "/download-url", curseForgeKey);
                    downloadUrl = fileData.optString("data", "");
                    if (downloadUrl.isEmpty() || downloadUrl.equals("null")) throw new Exception("CurseForge did not provide a download URL for this file.");
                    fileName = item.title.replaceAll("[^A-Za-z0-9._-]", "_") + "-" + item.fileId + ".jar";
                }
                File dir = new File(getFilesDir(), "copper/mods");
                if (!dir.exists() && !dir.mkdirs()) throw new Exception("Could not create the mod folder.");
                File target = new File(dir, safeFileName(fileName));
                download(downloadUrl, target);
                runOnUiThread(() -> {
                    setBusy(false, "Downloaded: " + target.getName());
                    toast("Saved to Copper Client's mod folder.");
                    showInstalled();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setBusy(false, "Download failed: " + safeMessage(e));
                    toast("Mod download failed.");
                });
            }
        });
    }

    private void showInstalled() {
        results.removeAllViews();
        TextView title = label("INSTALLED MOD FILES", 10, COPPER, true);
        title.setPadding(0, 0, 0, dp(8));
        results.addView(title);
        File dir = new File(getFilesDir(), "copper/mods");
        File[] files = dir.listFiles((d, name) -> name.toLowerCase(Locale.ROOT).endsWith(".jar"));
        if (files == null || files.length == 0) {
            results.addView(label("No mod files downloaded yet. Search the catalog above to add one.", 11, MUTED, false));
            return;
        }
        for (File file : files) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(9), dp(10), dp(9));
            row.setBackground(bg(PANEL, LINE, 9));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
            rp.setMargins(0, 0, 0, dp(6));
            results.addView(row, rp);
            TextView name = label(file.getName(), 10, TEXT, true);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
            Button remove = button("REMOVE");
            row.addView(remove);
            remove.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Remove mod file?")
                .setMessage(file.getName()).setNegativeButton("CANCEL", null)
                .setPositiveButton("REMOVE", (d, w) -> { file.delete(); showInstalled(); }).show());
        }
    }

    private JSONObject getJson(String address, String apiKey) throws Exception {
        HttpURLConnection c = open(address, apiKey);
        try {
            InputStream in = new BufferedInputStream(c.getInputStream());
            byte[] bytes = readAll(in);
            return new JSONObject(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
        } finally { c.disconnect(); }
    }

    private JSONArray getJsonArray(String address, String apiKey) throws Exception {
        HttpURLConnection c = open(address, apiKey);
        try {
            return new JSONArray(new String(readAll(new BufferedInputStream(c.getInputStream())), java.nio.charset.StandardCharsets.UTF_8));
        } finally { c.disconnect(); }
    }

    private HttpURLConnection open(String address, String apiKey) throws Exception {
        HttpURLConnection c = (HttpURLConnection)new URL(address).openConnection();
        c.setConnectTimeout(15000); c.setReadTimeout(25000); c.setRequestProperty("User-Agent", "CopperClient/0.1.0 (Android)");
        c.setRequestProperty("Accept", "application/json");
        if (apiKey != null && !apiKey.isEmpty()) c.setRequestProperty("x-api-key", apiKey);
        int code = c.getResponseCode();
        if (code < 200 || code >= 300) {
            c.disconnect();
            throw new Exception("Server returned HTTP " + code);
        }
        return c;
    }

    private void download(String address, File target) throws Exception {
        HttpURLConnection c = (HttpURLConnection)new URL(address).openConnection();
        c.setConnectTimeout(15000); c.setReadTimeout(60000);
        c.setRequestProperty("User-Agent", "CopperClient/0.1.0 (Android)");
        if (c.getResponseCode() < 200 || c.getResponseCode() >= 300) throw new Exception("File server returned HTTP " + c.getResponseCode());
        File temp = new File(target.getParentFile(), target.getName() + ".part");
        try (InputStream in = new BufferedInputStream(c.getInputStream()); FileOutputStream out = new FileOutputStream(temp)) {
            byte[] buffer = new byte[8192]; int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
        } finally { c.disconnect(); }
        if (!temp.renameTo(target)) { temp.delete(); throw new Exception("Could not save downloaded file."); }
    }

    private byte[] readAll(InputStream in) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] b = new byte[8192]; int n;
        while ((n = in.read(b)) != -1) out.write(b, 0, n);
        in.close(); return out.toByteArray();
    }

    private String enc(String value) throws Exception { return URLEncoder.encode(value, "UTF-8"); }
    private String safeFileName(String name) {
        String safe = name.replaceAll("[^A-Za-z0-9._-]", "_");
        if (!safe.toLowerCase(Locale.ROOT).endsWith(".jar")) safe += ".jar";
        return safe;
    }
    private String safeMessage(Exception e) {
        String m = e.getMessage();
        return m == null ? "Unknown network or server error" : m;
    }
    private void setBusy(boolean busy, String message) {
        progress.setVisibility(busy ? View.VISIBLE : View.GONE);
        status.setText(message);
    }
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }

    @Override protected void onDestroy() {
        io.shutdownNow();
        super.onDestroy();
    }
}
