package com.copper.client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.EditText;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int BG = 0xFF090A0C;
    private static final int PANEL = 0xFF15110F;
    private static final int PANEL_LIGHT = 0xFF201711;
    private static final int COPPER = 0xFFE09A68;
    private static final int COPPER_DARK = 0xFF9D5935;
    private static final int TEXT = 0xFFF4EEE9;
    private static final int MUTED = 0xFFAA9B91;
    private static final int LINE = 0xFF493327;

    private LinearLayout shell;
    private LinearLayout pageContent;
    private LinearLayout bottomBar;
    private ScrollView pageScroll;
    private android.content.SharedPreferences prefs;
    private String currentPage = "HOME";

    private final String[] modules = {
        "FPS Counter", "CPS Counter", "Ping", "Keystrokes",
        "Armor HUD", "Clock", "Battery", "RAM", "Free Look",
        "Hit Color", "Attack Cooldown", "Toggle Sprint", "Combo Counter", "Direction Indicator"
    };

    private final String[] moduleDescriptions = {
        "Displays the current game frame rate.",
        "Tracks left and right mouse clicks.",
        "Displays network latency.",
        "Shows movement and action keys.",
        "Shows equipped armor pieces.",
        "Displays the current local time.",
        "Displays device battery level.",
        "Shows memory usage.",
        "Enables a separate camera-look control.",
        "Highlights successful hits with a configurable color.",
        "Displays the weapon attack cooldown indicator.",
        "Keeps sprint enabled while the option is active.",
        "Tracks consecutive hits during a fight.",
        "Shows the direction you are facing."
    };

    private final String[] pages = {
        "HOME", "VERSIONS", "MODS", "HUD", "ACCOUNT", "COSMETICS", "SETTINGS"
    };

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("copper-client", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        buildShell();
        showPage("HOME");
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        if (stroke != 0) drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private GradientDrawable gradientCard() {
        GradientDrawable drawable = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{PANEL_LIGHT, PANEL, 0xFF100D0B}
        );
        drawable.setCornerRadius(dp(16));
        drawable.setStroke(dp(1), LINE);
        return drawable;
    }

    private LinearLayout row() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        view.setIncludeFontPadding(true);
        return view;
    }

    private void buildShell() {
        shell = column();
        shell.setBackgroundColor(BG);
        shell.setPadding(dp(18), dp(12), dp(18), dp(10));

        LinearLayout header = row();
        header.setPadding(0, 0, 0, dp(10));

        TextView logo = text("C", 25, COPPER, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(shape(PANEL_LIGHT, COPPER_DARK, 12));
        header.addView(logo, new LinearLayout.LayoutParams(dp(48), dp(46)));

        LinearLayout brand = column();
        brand.setPadding(dp(12), 0, 0, 0);
        TextView name = text("COPPER CLIENT", 18, TEXT, true);
        TextView tagline = text("MINECRAFT JAVA  /  ANDROID", 9, MUTED, true);
        tagline.setLetterSpacing(0.08f);
        brand.addView(name);
        brand.addView(tagline);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        TextView build = text("CLIENT 0.1.0", 9, COPPER, true);
        build.setGravity(Gravity.CENTER);
        build.setPadding(dp(12), dp(9), dp(12), dp(9));
        build.setBackground(shape(PANEL, LINE, 20));
        header.addView(build);
        shell.addView(header, new LinearLayout.LayoutParams(-1, dp(56)));

        pageScroll = new ScrollView(this);
        pageScroll.setFillViewport(true);
        pageScroll.setVerticalScrollBarEnabled(false);
        pageContent = column();
        pageContent.setPadding(0, dp(3), 0, dp(14));
        pageScroll.addView(pageContent, new ScrollView.LayoutParams(-1, -2));
        shell.addView(pageScroll, new LinearLayout.LayoutParams(-1, 0, 1));

        bottomBar = row();
        bottomBar.setPadding(dp(5), dp(5), dp(5), dp(5));
        bottomBar.setBackground(shape(PANEL, LINE, 16));
        shell.addView(bottomBar, new LinearLayout.LayoutParams(-1, dp(62)));

        setContentView(shell);
        rebuildNavigation();
    }

    private void rebuildNavigation() {
        bottomBar.removeAllViews();
        for (String page : pages) {
            final String target = page;
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            boolean selected = currentPage.equals(page);
            item.setPadding(dp(3), dp(5), dp(3), dp(5));
            item.setBackground(shape(selected ? 0xFF352116 : Color.TRANSPARENT,
                selected ? COPPER_DARK : Color.TRANSPARENT, 11));

            TextView symbol = text(navSymbol(page), 15, selected ? COPPER : MUTED, true);
            symbol.setGravity(Gravity.CENTER);
            TextView caption = text(page, 8, selected ? TEXT : MUTED, true);
            caption.setGravity(Gravity.CENTER);
            caption.setLetterSpacing(0.04f);
            item.addView(symbol);
            item.addView(caption);
            item.setOnClickListener(v -> showPage(target));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1);
            params.setMargins(dp(2), 0, dp(2), 0);
            bottomBar.addView(item, params);
        }
    }

    private String navSymbol(String page) {
        switch (page) {
            case "HOME": return "⌂";
            case "VERSIONS": return "▣";
            case "ACCOUNT": return "◉";
            case "MODS": return "◇";
            case "HUD": return "⊞";
            case "COSMETICS": return "✦";
            default: return "⚙";
        }
    }

    private void showPage(String page) {
        currentPage = page;
        rebuildNavigation();
        pageContent.removeAllViews();
        pageScroll.scrollTo(0, 0);

        switch (page) {
            case "HOME": buildHome(); break;
            case "VERSIONS": buildVersions(); break;
            case "ACCOUNT": buildAccount(); break;
            case "MODS": buildMods(); break;
            case "HUD": buildHud(); break;
            case "COSMETICS": buildCosmetics(); break;
            case "SETTINGS": buildSettings(); break;
        }
    }

    private void pageHeading(String title, String subtitle) {
        TextView heading = text(title, 23, TEXT, true);
        TextView sub = text(subtitle, 10, MUTED, false);
        sub.setPadding(0, dp(2), 0, dp(12));
        pageContent.addView(heading);
        pageContent.addView(sub);
    }

    private LinearLayout card() {
        LinearLayout card = column();
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(gradientCard());
        return card;
    }

    private void addCard(LinearLayout card) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, dp(10));
        pageContent.addView(card, params);
    }

    private TextView eyebrow(String value) {
        TextView label = text(value, 9, COPPER, true);
        label.setLetterSpacing(0.12f);
        return label;
    }

    private void buildHome() {
        pageHeading("Dashboard", "Your Minecraft client, ready to configure.");

        LinearLayout hero = row();
        hero.setPadding(dp(20), dp(18), dp(20), dp(18));
        hero.setBackground(gradientCard());

        LinearLayout left = column();
        left.addView(eyebrow("CUSTOM JAVA CLIENT"));
        TextView title = text("COPPER", 30, COPPER, true);
        title.setPadding(0, dp(3), 0, 0);
        left.addView(title);
        TextView client = text("CLIENT", 24, TEXT, true);
        client.setPadding(0, dp(-4), 0, 0);
        left.addView(client);

        TextView description = text(
            "A clean, performance-focused Minecraft Java launcher experience on Android.",
            10, MUTED, false
        );
        description.setMaxWidth(dp(350));
        description.setPadding(0, dp(5), 0, dp(12));
        left.addView(description);

        LinearLayout actions = row();
        TextView launch = actionButton("LAUNCH CLIENT", true);
        launch.setOnClickListener(v -> showEngineNotice());
        TextView versions = actionButton("VERSIONS", false);
        versions.setOnClickListener(v -> showPage("VERSIONS"));
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(-2, dp(38));
        actionParams.setMargins(0, 0, dp(8), 0);
        actions.addView(launch, actionParams);
        actions.addView(versions, new LinearLayout.LayoutParams(-2, dp(38)));
        left.addView(actions);

        hero.addView(left, new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout profile = column();
        profile.setGravity(Gravity.CENTER);
        profile.setPadding(dp(15), dp(10), dp(15), dp(10));
        profile.setBackground(shape(0xFF100D0B, LINE, 14));
        TextView avatar = text("C", 34, COPPER, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(shape(0xFF2B1B12, COPPER_DARK, 40));
        profile.addView(avatar, new LinearLayout.LayoutParams(dp(68), dp(68)));
        TextView profileTitle = text("PLAYER PROFILE", 9, TEXT, true);
        profileTitle.setPadding(0, dp(9), 0, dp(3));
        profileTitle.setGravity(Gravity.CENTER);
        profile.addView(profileTitle);
        String offlineName = prefs.getString("offline.username", "");
        TextView profileStatus = text(offlineName.isEmpty() ? "NO ACCOUNT" : offlineName + "  •  OFFLINE", 8, MUTED, true);
        profileStatus.setGravity(Gravity.CENTER);
        profile.addView(profileStatus);
        TextView accountButton = actionButton(offlineName.isEmpty() ? "ADD ACCOUNT" : "MANAGE", false);
        LinearLayout.LayoutParams accountButtonParams = new LinearLayout.LayoutParams(-1, dp(32));
        accountButtonParams.setMargins(0, dp(9), 0, 0);
        profile.addView(accountButton, accountButtonParams);
        accountButton.setOnClickListener(v -> showPage("ACCOUNT"));
        profile.setOnClickListener(v -> showPage("ACCOUNT"));
        LinearLayout.LayoutParams profileParams = new LinearLayout.LayoutParams(dp(150), -1);
        profileParams.setMargins(dp(14), 0, 0, 0);
        hero.addView(profile, profileParams);
        addCard(hero);

        LinearLayout statRow = row();
        addStat(statRow, "TARGET VERSION", "1.21.11", "Selected game version");
        addStat(statRow, "MODULES", String.valueOf(modules.length), "Available toggles");
        addStat(statRow, "ENGINE", "PENDING", "Runtime integration");
        pageContent.addView(statRow);
TextView note = text(
            "NOTE  •  The interface and local preferences are active. Minecraft sign-in, downloads, runtime and in-game rendering are separate integration work.",
            9, MUTED, false
        );
        note.setPadding(dp(3), dp(2), dp(3), dp(5));
        pageContent.addView(note);
    }

    private void addStat(LinearLayout parent, String label, String value, String detail) {
        LinearLayout box = column();
        box.setPadding(dp(12), dp(12), dp(10), dp(11));
        box.setBackground(shape(PANEL, LINE, 13));
        box.addView(eyebrow(label));
        TextView main = text(value, 18, TEXT, true);
        main.setPadding(0, dp(5), 0, dp(1));
        box.addView(main);
        box.addView(text(detail, 8, MUTED, false));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1);
        params.setMargins(0, 0, dp(8), dp(10));
        parent.addView(box, params);
    }

    private void addQuick(LinearLayout parent, String label, String target) {
        TextView item = actionButton(label, false);
        item.setGravity(Gravity.CENTER);
        item.setOnClickListener(v -> showPage(target));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(34), 1);
        params.setMargins(0, 0, dp(7), 0);
        parent.addView(item, params);
    }

    private TextView actionButton(String value, boolean primary) {
        TextView button = text(value, 9, primary ? BG : COPPER, true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(13), 0, dp(13), 0);
        button.setBackground(shape(primary ? COPPER : PANEL, primary ? COPPER : LINE, 9));
        button.setClickable(true);
        button.setFocusable(true);
        return button;
    }

    private void buildVersions() {
        pageHeading("Versions", "Choose the target version for your client profile.");
        LinearLayout selected = card();
        selected.addView(eyebrow("SELECTED VERSION"));
        TextView version = text("Minecraft Java 1.21.11", 21, TEXT, true);
        version.setPadding(0, dp(7), 0, dp(3));
        selected.addView(version);
        selected.addView(text("Default target version", 10, MUTED, false));
        TextView tag = text("CURRENT PROFILE", 8, COPPER, true);
        tag.setGravity(Gravity.CENTER);
        tag.setPadding(dp(10), dp(7), dp(10), dp(7));
        tag.setBackground(shape(0xFF352116, COPPER_DARK, 8));
        LinearLayout.LayoutParams tagParams = new LinearLayout.LayoutParams(-2, -2);
        tagParams.setMargins(0, dp(12), 0, 0);
        selected.addView(tag, tagParams);
        addCard(selected);

        LinearLayout info = card();
        info.addView(eyebrow("VERSION LIBRARY"));
        info.addView(text("Game downloads are not connected yet", 15, TEXT, true));
        TextView explanation = text(
            "This screen currently stores the target version for the interface. Manifest lookup, asset download, libraries, Java runtime setup and installation progress still need to be implemented.",
            10, MUTED, false
        );
        explanation.setPadding(0, dp(7), 0, 0);
        info.addView(explanation);
        addCard(info);

        LinearLayout modHub = card();
        modHub.addView(eyebrow("MOD LIBRARY"));
        modHub.addView(text("Browse community mods", 16, TEXT, true));
        TextView modHelp = text(
            "Search Modrinth or CurseForge and download files filtered for your selected Minecraft version and mod loader.",
            10, MUTED, false
        );
        modHelp.setPadding(0, dp(6), 0, dp(10));
        modHub.addView(modHelp);
        TextView openHub = actionButton("OPEN MOD HUB", true);
        openHub.setOnClickListener(v -> startActivity(new android.content.Intent(this, ModHubActivity.class)));
        modHub.addView(openHub, new LinearLayout.LayoutParams(-1, dp(40)));
        addCard(modHub);
    }


    private void buildAccount() {
        pageHeading("Accounts", "Create a local offline profile. No Microsoft sign-in is needed.");
        String username = prefs.getString("offline.username", "");
        LinearLayout current = card();
        current.addView(eyebrow("ACTIVE PROFILE"));
        TextView active = text(username.isEmpty() ? "No account selected" : username, 22, TEXT, true);
        active.setPadding(0, dp(7), 0, dp(3));
        current.addView(active);
        current.addView(text(username.isEmpty() ? "Create an offline username to set up your local profile." :
            "OFFLINE ACCOUNT  •  Stored on this device", 10, MUTED, false));
        addCard(current);

        LinearLayout actions = card();
        actions.addView(eyebrow("LOCAL ACCOUNT"));
        actions.addView(text(username.isEmpty() ? "Create offline account" : "Change username", 15, TEXT, true));
        TextView detail = text("Use a username between 3 and 16 characters. Letters, numbers and underscores only.", 10, MUTED, false);
        detail.setPadding(0, dp(5), 0, dp(10));
        actions.addView(detail);
        TextView create = actionButton(username.isEmpty() ? "CREATE OFFLINE ACCOUNT" : "EDIT USERNAME", true);
        create.setOnClickListener(v -> showOfflineAccountDialog());
        actions.addView(create, new LinearLayout.LayoutParams(-1, dp(40)));
        if (!username.isEmpty()) {
            TextView remove = actionButton("REMOVE LOCAL ACCOUNT", false);
            LinearLayout.LayoutParams removeParams = new LinearLayout.LayoutParams(-1, dp(38));
            removeParams.setMargins(0, dp(8), 0, 0);
            actions.addView(remove, removeParams);
            remove.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Remove offline account?")
                .setMessage("This removes the saved local username from Copper Client. It does not delete Minecraft worlds or files.")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("REMOVE", (dialog, which) -> {
                    prefs.edit().remove("offline.username").apply();
                    showPage("ACCOUNT");
                }).show());
        }
        addCard(actions);

        LinearLayout note = card();
        note.addView(eyebrow("OFFLINE MODE"));
        note.addView(text("What this account can do", 14, TEXT, true));
        TextView explanation = text(
            "This profile is stored locally and can be used for offline/single-player sessions once the Minecraft runtime is connected. It does not authenticate with Microsoft or grant access to online-mode multiplayer servers. Microsoft login will be a separate option later.",
            10, MUTED, false
        );
        explanation.setPadding(0, dp(6), 0, 0);
        note.addView(explanation);
        addCard(note);
    }

    private void showOfflineAccountDialog() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(prefs.getString("offline.username", ""));
        input.setHint("Minecraft username");
        input.setTextColor(TEXT);
        input.setHintTextColor(MUTED);
        input.setSelection(input.getText().length());
        LinearLayout wrap = new LinearLayout(this);
        wrap.setPadding(dp(20), dp(8), dp(20), 0);
        wrap.addView(input, new LinearLayout.LayoutParams(-1, -2));
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Offline username")
            .setMessage("3–16 characters: A–Z, 0–9 and underscore.")
            .setView(wrap)
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("SAVE", null)
            .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = input.getText().toString().trim();
            if (!name.matches("[A-Za-z0-9_]{3,16}")) {
                input.setError("Use 3–16 letters, numbers or underscores.");
                return;
            }
            prefs.edit().putString("offline.username", name).apply();
            dialog.dismiss();
            showPage("ACCOUNT");
            Toast.makeText(this, "Offline account saved", Toast.LENGTH_SHORT).show();
        }));
        dialog.show();
    }

    private void buildMods() {
        pageHeading("Mod Modules", "Enable the overlays you want in your client profile.");
        LinearLayout intro = card();
        intro.addView(eyebrow("MODULE CONFIGURATION"));
        intro.addView(text("Your module list", 16, TEXT, true));
        TextView help = text(
            "Switches are saved locally on this device. Actual in-game overlays require the Minecraft client bridge.",
            10, MUTED, false
        );
        help.setPadding(0, dp(5), 0, 0);
        intro.addView(help);
        addCard(intro);

        LinearLayout actions = row();
        TextView openCatalog = actionButton("BROWSE MODS", true);
        openCatalog.setOnClickListener(v ->
            startActivity(new android.content.Intent(this, ModHubActivity.class))
        );
        TextView editHud = actionButton("EDIT HUD", false);
        editHud.setOnClickListener(v -> showPage("HUD"));
        LinearLayout.LayoutParams actionWidth = new LinearLayout.LayoutParams(0, dp(42), 1);
        actionWidth.setMargins(0, 0, dp(8), dp(12));
        actions.addView(openCatalog, actionWidth);
        LinearLayout.LayoutParams editWidth = new LinearLayout.LayoutParams(0, dp(42), 1);
        editWidth.setMargins(0, 0, 0, dp(12));
        actions.addView(editHud, editWidth);
        pageContent.addView(actions);

        addModuleGroup("HUD & STATUS", 0, 8);
        addModuleGroup("CAMERA & MOVEMENT", 8, 10);
        addModuleGroup("PVP ASSIST", 10, 14);
    }

    private void addModuleGroup(String title, int start, int end) {
        TextView heading = eyebrow(title);
        heading.setPadding(dp(2), dp(4), 0, dp(7));
        pageContent.addView(heading);

        LinearLayout grid = row();
        LinearLayout first = column();
        LinearLayout second = column();
        for (int i = start; i < end; i++) {
            LinearLayout target = (i - start) % 2 == 0 ? first : second;
            target.addView(moduleCard(i));
        }
        grid.addView(first, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams secondParams = new LinearLayout.LayoutParams(0, -2, 1);
        secondParams.setMargins(dp(8), 0, 0, 0);
        grid.addView(second, secondParams);
        LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(-1, -2);
        gridParams.setMargins(0, 0, 0, dp(12));
        pageContent.addView(grid, gridParams);
    }

    private View moduleCard(int index) {
        LinearLayout item = column();
        item.setPadding(dp(12), dp(10), dp(12), dp(10));
        item.setBackground(shape(PANEL, LINE, 12));
        LinearLayout top = row();
        TextView name = text(modules[index], 11, TEXT, true);
        top.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        Switch toggle = new Switch(this);
        toggle.setShowText(false);
        toggle.setButtonTintList(ColorStateList.valueOf(COPPER));
        toggle.setThumbTintList(new ColorStateList(
            new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
            new int[]{COPPER, 0xFF82756C}
        ));
        toggle.setTrackTintList(new ColorStateList(
            new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
            new int[]{0xFF8C5638, 0xFF514943}
        ));
        toggle.setChecked(prefs.getBoolean("module." + modules[index], false));
        toggle.setOnCheckedChangeListener((button, checked) ->
            prefs.edit().putBoolean("module." + modules[index], checked).apply()
        );
        top.addView(toggle);
        item.addView(top);
        name.setOnClickListener(v -> showModuleOptions(index));
        TextView description = text(moduleDescriptions[index], 9, MUTED, false);
        description.setPadding(0, dp(4), 0, 0);
        item.addView(description);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, dp(7));
        item.setLayoutParams(params);
        return item;
    }

    private void buildHud() {
        pageHeading("Edit HUD", "Drag elements to position them. Use each element's size control to resize.");
        LinearLayout editor = card();
        editor.addView(eyebrow("LIVE EDITOR PREVIEW"));
        FrameLayout canvas = new FrameLayout(this);
        canvas.setBackground(shape(0xFF080B0E, 0xFF55402F, 10));
        LinearLayout.LayoutParams canvasParams = new LinearLayout.LayoutParams(-1, dp(220));
        canvasParams.setMargins(0, dp(10), 0, dp(10));
        editor.addView(canvas, canvasParams);

        int visible = 0;
        for (int i = 0; i < modules.length; i++) {
            if (!prefs.getBoolean("module." + modules[i], false)) continue;
            addHudElement(canvas, i);
            visible++;
        }
        if (visible == 0) {
            TextView empty = text("ENABLE MODULES IN MODS TO EDIT THEM HERE", 9, MUTED, true);
            empty.setGravity(Gravity.CENTER);
            canvas.addView(empty, new FrameLayout.LayoutParams(-1, -1));
        }

        TextView hint = text("Touch and drag a module to move it. Positions are saved automatically.", 9, MUTED, false);
        editor.addView(hint);
        addCard(editor);

        LinearLayout controls = card();
        controls.addView(eyebrow("EDITOR CONTROLS"));
        controls.addView(text("Selected element size", 14, TEXT, true));
        TextView sizeValue = text("100%", 11, COPPER, true);
        sizeValue.setPadding(0, dp(6), 0, 0);
        controls.addView(sizeValue);
        SeekBar size = new SeekBar(this);
        size.setMax(100);
        size.setProgress(prefs.getInt("hud.elementScale", 100) - 50);
        size.setProgressTintList(ColorStateList.valueOf(COPPER));
        size.setThumbTintList(ColorStateList.valueOf(COPPER));
        size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                int percent = value + 50;
                sizeValue.setText(percent + "%");
                if (fromUser) prefs.edit().putInt("hud.elementScale", percent).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        controls.addView(size);
        TextView reset = actionButton("RESET HUD POSITIONS", false);
        reset.setOnClickListener(v -> {
            android.content.SharedPreferences.Editor edit = prefs.edit();
            for (String module : modules) {
                edit.remove("hud.x." + module);
                edit.remove("hud.y." + module);
            }
            edit.apply();
            showPage("HUD");
        });
        LinearLayout.LayoutParams resetParams = new LinearLayout.LayoutParams(-1, dp(38));
        resetParams.setMargins(0, dp(10), 0, 0);
        controls.addView(reset, resetParams);
        addCard(controls);
    }

    private void addHudElement(FrameLayout canvas, int index) {
        final String module = modules[index];
        int scale = prefs.getInt("hud.elementScale", 100);
        TextView chip = text(module.toUpperCase(), Math.max(8, 9f * scale / 100f), COPPER, true);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(8), dp(6), dp(8), dp(6));
        chip.setBackground(shape(0xDD21170F, COPPER_DARK, 7));
        int x = prefs.getInt("hud.x." + module, dp(8) + (index % 3) * dp(100));
        int y = prefs.getInt("hud.y." + module, dp(8) + (index / 3) * dp(36));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2);
        params.leftMargin = x;
        params.topMargin = y;
        canvas.addView(chip, params);
        chip.setOnTouchListener(new View.OnTouchListener() {
            private float downX, downY;
            private int startLeft, startTop;
            @Override public boolean onTouch(View view, MotionEvent event) {
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) view.getLayoutParams();
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    downX = event.getRawX();
                    downY = event.getRawY();
                    startLeft = lp.leftMargin;
                    startTop = lp.topMargin;
                    return true;
                }
                if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    int maxX = Math.max(0, canvas.getWidth() - view.getWidth());
                    int maxY = Math.max(0, canvas.getHeight() - view.getHeight());
                    lp.leftMargin = Math.max(0, Math.min(maxX, startLeft + (int)(event.getRawX() - downX)));
                    lp.topMargin = Math.max(0, Math.min(maxY, startTop + (int)(event.getRawY() - downY)));
                    view.setLayoutParams(lp);
                    return true;
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    prefs.edit()
                        .putInt("hud.x." + module, lp.leftMargin)
                        .putInt("hud.y." + module, lp.topMargin)
                        .apply();
                    view.performClick();
                    return true;
                }
                return true;
            }
        });
    }

    private void showModuleOptions(int index) {
        String module = modules[index];
        String[] options = {"Toggle module", "Set default position", "Module information"};
        new AlertDialog.Builder(this)
            .setTitle(module + " options")
            .setItems(options, (dialog, which) -> {
                if (which == 0) {
                    boolean enabled = !prefs.getBoolean("module." + module, false);
                    prefs.edit().putBoolean("module." + module, enabled).apply();
                    showPage("MODS");
                } else if (which == 1) {
                    prefs.edit().remove("hud.x." + module).remove("hud.y." + module).apply();
                    Toast.makeText(this, module + " position reset", Toast.LENGTH_SHORT).show();
                } else {
                    new AlertDialog.Builder(this)
                        .setTitle(module)
                        .setMessage(moduleDescriptions[index] + "\n\nIn-game behavior becomes active after the Minecraft runtime and module bridge are connected.")
                        .setPositiveButton("OK", null)
                        .show();
                }
            })
            .setNegativeButton("CLOSE", null)
            .show();
    }

    private void buildCosmetics() {
        pageHeading("Cosmetics", "Personalize your Copper Client profile.");
        LinearLayout profile = card();
        profile.setGravity(Gravity.CENTER_HORIZONTAL);
        profile.addView(eyebrow("PLAYER APPEARANCE"));
        TextView avatar = text("C", 42, COPPER, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(shape(0xFF2B1B12, COPPER_DARK, 48));
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(dp(88), dp(88));
        avatarParams.setMargins(0, dp(14), 0, dp(10));
        profile.addView(avatar, avatarParams);
        TextView player = text("PLAYER PROFILE", 13, TEXT, true);
        profile.addView(player);
        profile.addView(text("Not signed in", 9, MUTED, false));
        addCard(profile);

        addCosmeticCard("SKINS", "Custom player skins", "Skin import and account skin sync are not connected yet.");
        addCosmeticCard("CAPES", "Cape collection", "Cape selection and in-game cape rendering are not connected yet.");
    }

    private void addCosmeticCard(String tag, String title, String description) {
        LinearLayout item = card();
        item.addView(eyebrow(tag));
        item.addView(text(title, 15, TEXT, true));
        TextView detail = text(description, 10, MUTED, false);
        detail.setPadding(0, dp(5), 0, 0);
        item.addView(detail);
        addCard(item);
    }

    private void buildSettings() {
        pageHeading("Settings", "Configure the launcher interface and client profile.");
        LinearLayout display = card();
        display.addView(eyebrow("DISPLAY"));
        display.addView(text("Launcher preferences", 15, TEXT, true));
        addPreference(display, "Keep screen on", "Prevent the display from sleeping in the launcher.", "keepScreenOn", false);
        addPreference(display, "Compact interface", "Use tighter spacing for smaller displays.", "compactUi", false);
        addCard(display);

        LinearLayout performance = card();
        performance.addView(eyebrow("PERFORMANCE"));
        performance.addView(text("Performance profile", 15, TEXT, true));
        addPreference(performance, "Reduce launcher motion", "Use fewer interface transitions.", "reduceMotion", true);
        addPreference(performance, "Low-memory UI mode", "Use a simpler launcher layout.", "lowMemoryUi", false);
        addCard(performance);

        LinearLayout about = card();
        about.addView(eyebrow("ABOUT COPPER"));
        about.addView(text("Copper Client 0.1.0", 15, TEXT, true));
        TextView details = text(
            "Android launcher interface foundation. Minecraft authentication, downloads, Java runtime, renderer and game-side module hooks are still under development.",
            10, MUTED, false
        );
        details.setPadding(0, dp(6), 0, 0);
        about.addView(details);
        addCard(about);
    }

    private void addPreference(LinearLayout parent, String title, String detail, String key, boolean defaultValue) {
        LinearLayout line = row();
        line.setPadding(0, dp(9), 0, dp(7));
        LinearLayout labels = column();
        labels.addView(text(title, 11, TEXT, true));
        TextView sub = text(detail, 8, MUTED, false);
        sub.setPadding(0, dp(2), 0, 0);
        labels.addView(sub);
        line.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));

        Switch toggle = new Switch(this);
        toggle.setChecked(prefs.getBoolean("setting." + key, defaultValue));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            prefs.edit().putBoolean("setting." + key, checked).apply();
            if (key.equals("keepScreenOn")) {
                if (checked) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        });
        if (key.equals("keepScreenOn") && prefs.getBoolean("setting." + key, defaultValue)) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        line.addView(toggle);
        parent.addView(line);
    }

    private void showEngineNotice() {
        new AlertDialog.Builder(this)
            .setTitle("Minecraft runtime not connected")
            .setMessage("The selected offline profile is saved locally, but the Minecraft game engine is not connected yet. Game files, a compatible Java runtime, rendering and input integration must be completed before Play can start a world.")
            .setPositiveButton("OK", null)
            .show();
    }
}
