package com.lucky.moneymate;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Money Mate - Student Expense Tracker
// Week 3: Build the App (Android Studio style project, Java)
// Data is saved on the phone using SharedPreferences, so items stay after the app closes.
public class MainActivity extends Activity {

    private static final int NAVY = Color.rgb(31, 58, 95);
    private static final int TEAL = Color.rgb(15, 118, 110);
    private static final int LIGHT = Color.rgb(244, 246, 248);
    private static final int RED = Color.rgb(185, 28, 28);
    private static final int GREEN = Color.rgb(22, 101, 52);

    private SharedPreferences prefs;
    private LinearLayout root;
    private String screen = "home";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("money_mate_data", MODE_PRIVATE);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(LIGHT);
        setContentView(root);
        showHome();
    }

    // ---------- data helpers (SharedPreferences) ----------
    private String[] getTransactions() {
        String data = prefs.getString("transactions", "");
        if (data.isEmpty()) return new String[0];
        return data.split("\n");
    }

    private void saveTransaction(String type, String category, int amount, String note) {
        String date = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(new Date());
        String line = type + "|" + category + "|" + amount + "|" + note + "|" + date;
        String old = prefs.getString("transactions", "");
        String updated = old.isEmpty() ? line : line + "\n" + old;
        prefs.edit().putString("transactions", updated).apply();
    }

    private int getBudget() {
        return prefs.getInt("monthly_budget", 5000);
    }

    private int totalOf(String type) {
        int total = 0;
        for (String line : getTransactions()) {
            String[] p = line.split("\\|");
            if (p.length >= 3 && p[0].equals(type)) {
                try { total += Integer.parseInt(p[2]); } catch (Exception ignored) {}
            }
        }
        return total;
    }

    // ---------- ui helpers ----------
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setPadding(8, 8, 8, 8);
        return t;
    }

    private Button button(String label, int bg) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(16, 10, 16, 10);
        b.setLayoutParams(lp);
        return b;
    }

    private void header(String title) {
        root.removeAllViews();
        TextView h = text(title, 24, Color.WHITE, true);
        h.setBackgroundColor(NAVY);
        h.setPadding(28, 34, 28, 34);
        root.addView(h);
    }

    private void bottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.rgb(232, 238, 245));
        String[] labels = {"Home", "List", "+ Add", "Settings"};
        final String[] targets = {"home", "list", "add", "settings"};
        for (int i = 0; i < labels.length; i++) {
            Button b = new Button(this);
            b.setText(labels[i]);
            b.setBackgroundColor(Color.TRANSPARENT);
            b.setTextColor(targets[i].equals(screen) ? TEAL : Color.GRAY);
            final String target = targets[i];
            b.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { open(target); }
            });
            nav.addView(b, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        }
        root.addView(nav);
    }

    private void open(String target) {
        if (target.equals("home")) showHome();
        else if (target.equals("add")) showAdd();
        else if (target.equals("list")) showList();
        else showSettings();
    }

    private ScrollView scrollWith(LinearLayout content) {
        ScrollView sv = new ScrollView(this);
        sv.addView(content);
        sv.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        return sv;
    }

    private LinearLayout column() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(24, 20, 24, 20);
        return c;
    }

    // ---------- Screen 1: Home Dashboard ----------
    private void showHome() {
        screen = "home";
        header("Money Mate");
        LinearLayout c = column();
        int income = totalOf("Income");
        int expense = totalOf("Expense");
        int balance = income - expense;
        int budget = getBudget();
        int percent = budget > 0 ? Math.min(100, expense * 100 / budget) : 0;

        c.addView(text("Balance this month", 16, Color.GRAY, false));
        c.addView(text("\u20B9" + balance, 36, NAVY, true));
        c.addView(text("Income \u20B9" + income + "    Expense \u20B9" + expense, 16, Color.GRAY, false));
        c.addView(text("Monthly Budget", 19, NAVY, true));
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgress(percent);
        c.addView(bar);
        c.addView(text("\u20B9" + expense + " of \u20B9" + budget + " used (" + percent + "%)", 15, Color.GRAY, false));
        if (percent >= 80) c.addView(text("Warning: 80% of budget used!", 15, RED, true));

        c.addView(text("Recent Transactions", 19, NAVY, true));
        String[] rows = getTransactions();
        if (rows.length == 0) {
            c.addView(text("No transactions yet. Tap + Add to add your first expense.", 15, Color.GRAY, false));
        }
        for (int i = 0; i < Math.min(5, rows.length); i++) {
            String[] p = rows[i].split("\\|");
            if (p.length < 5) continue;
            boolean isExpense = p[0].equals("Expense");
            c.addView(text(p[1] + " - " + p[3] + "   " + (isExpense ? "-\u20B9" : "+\u20B9") + p[2],
                    16, isExpense ? RED : GREEN, false));
        }
        Button add = button("+ Add Expense / Income", TEAL);
        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showAdd(); }
        });
        c.addView(add);
        root.addView(scrollWith(c));
        bottomNav();
    }

    // ---------- Screen 2: Add Income / Expense ----------
    private void showAdd() {
        screen = "add";
        header("Add Expense / Income");
        LinearLayout c = column();

        c.addView(text("Amount (\u20B9)", 16, NAVY, true));
        final EditText amount = new EditText(this);
        amount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        amount.setHint("Example: 180");
        c.addView(amount);

        c.addView(text("Category", 16, NAVY, true));
        final Spinner category = new Spinner(this);
        category.setAdapter(new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Food", "Travel", "Bills", "Shopping", "Pocket Money", "Other"}));
        c.addView(category);

        c.addView(text("Note", 16, NAVY, true));
        final EditText note = new EditText(this);
        note.setHint("Example: Lunch with friends");
        c.addView(note);

        c.addView(text("Type", 16, NAVY, true));
        final Spinner type = new Spinner(this);
        type.setAdapter(new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Expense", "Income"}));
        c.addView(type);

        Button save = button("Save", NAVY);
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String amtText = amount.getText().toString().trim();
                if (amtText.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter amount", Toast.LENGTH_SHORT).show();
                    return;
                }
                int amt = Integer.parseInt(amtText);
                if (amt <= 0) {
                    Toast.makeText(MainActivity.this, "Amount must be more than 0", Toast.LENGTH_SHORT).show();
                    return;
                }
                String noteText = note.getText().toString().trim();
                if (noteText.isEmpty()) noteText = category.getSelectedItem().toString();
                saveTransaction(type.getSelectedItem().toString(),
                        category.getSelectedItem().toString(), amt, noteText);
                Toast.makeText(MainActivity.this, "Saved!", Toast.LENGTH_SHORT).show();
                showHome();
            }
        });
        c.addView(save);
        root.addView(scrollWith(c));
        bottomNav();
    }

    // ---------- Screen 3: Transaction List ----------
    private void showList() {
        screen = "list";
        header("Transactions");
        LinearLayout c = column();
        String[] rows = getTransactions();
        if (rows.length == 0) {
            c.addView(text("No transactions yet.", 16, Color.GRAY, false));
        }
        for (String line : rows) {
            String[] p = line.split("\\|");
            if (p.length < 5) continue;
            boolean isExpense = p[0].equals("Expense");
            c.addView(text(p[1] + " - " + p[3], 17, Color.BLACK, true));
            c.addView(text(p[4] + "   " + (isExpense ? "-\u20B9" : "+\u20B9") + p[2],
                    15, isExpense ? RED : GREEN, false));
        }
        root.addView(scrollWith(c));
        bottomNav();
    }

    // ---------- Screen 4: Settings ----------
    private void showSettings() {
        screen = "settings";
        header("Settings");
        LinearLayout c = column();
        c.addView(text("Monthly Budget (\u20B9)", 16, NAVY, true));
        final EditText budgetInput = new EditText(this);
        budgetInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        budgetInput.setText(String.valueOf(getBudget()));
        c.addView(budgetInput);
        Button saveBudget = button("Save Budget", TEAL);
        saveBudget.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String t = budgetInput.getText().toString().trim();
                if (!t.isEmpty()) {
                    prefs.edit().putInt("monthly_budget", Integer.parseInt(t)).apply();
                    Toast.makeText(MainActivity.this, "Budget saved!", Toast.LENGTH_SHORT).show();
                    showHome();
                }
            }
        });
        c.addView(saveBudget);
        c.addView(text("Currency: Indian Rupee (\u20B9)", 16, Color.BLACK, false));
        c.addView(text("Data is saved on this phone using SharedPreferences.", 15, Color.GRAY, false));
        c.addView(text("About: Money Mate Version 1.0", 16, NAVY, true));
        c.addView(text("A simple and free expense tracker for college students. Works fully offline. No bank login needed. Developer: Anjani Jaiswar", 15, Color.GRAY, false));
        Button clear = button("Clear All Data", RED);
        clear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                prefs.edit().clear().apply();
                Toast.makeText(MainActivity.this, "All data cleared", Toast.LENGTH_SHORT).show();
                showHome();
            }
        });
        c.addView(clear);
        root.addView(scrollWith(c));
        bottomNav();
    }
}
