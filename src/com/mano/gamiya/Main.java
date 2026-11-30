package com.mano.gamiya;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#140C06"), CARD = Color.parseColor("#2A1B10"), GOLD = Color.parseColor("#FBBF24"), TXT = Color.parseColor("#FFF4E0"), SUB = Color.parseColor("#BFA58A"), GRN = Color.parseColor("#4ADE80"), RED = Color.parseColor("#F87171");
    static final String[] MN = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
    SharedPreferences sp; JSONArray all; FrameLayout root; int open = -1, month = 0;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    EditText input(String hint, int lines, boolean num) {
        EditText e = new EditText(this); e.setHint(hint); e.setTextColor(TXT); e.setHintTextColor(SUB); e.setTextSize(15);
        e.setBackground(bg(Color.parseColor("#1D120A"), 12)); e.setPadding(dp(12), dp(10), dp(12), dp(10)); e.setGravity(Gravity.START | Gravity.TOP);
        if (num) e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        if (lines > 1) e.setMinLines(lines); else e.setSingleLine(true); return e;
    }
    String money(long v) { return String.format(Locale.US, "%,d", v) + " ج.م"; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { all = new JSONArray(sp.getString("g", "[]")); } catch (Exception e) { all = new JSONArray(); }
        root = new FrameLayout(this); root.setBackgroundColor(BG); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); setContentView(root); home();
    }
    @Override public void onBackPressed() { if (open >= 0) { open = -1; home(); } else super.onBackPressed(); }
    void save() { sp.edit().putString("g", all.toString()).apply(); }
    int nowIdx() { Calendar c = Calendar.getInstance(); return c.get(Calendar.YEAR) * 12 + c.get(Calendar.MONTH); }

    void home() {
        root.removeAllViews(); ScrollView sv = new ScrollView(this); LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(110)); sv.addView(c); root.addView(sv);
        c.addView(tv("🤝 جمعيتي", 30, GOLD, true)); c.addView(tv("نظّم جمعياتك: مين دفع ومين هيقبض كل شهر", 14, SUB, false));
        if (all.length() == 0) { TextView e = tv("💰\nمفيش جمعيات لسه.\nاضغط ＋ وأضف أول جمعية.", 16, SUB, false); e.setGravity(Gravity.CENTER); c.addView(e, lp(50)); }
        for (int i = 0; i < all.length(); i++) {
            final int k = i; JSONObject g = all.optJSONObject(i); JSONArray mem = g.optJSONArray("m");
            LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(16), dp(14), dp(16), dp(14)); card.setBackground(bg(CARD, 18));
            card.addView(tv(g.optString("n"), 18, TXT, true));
            int cur = Math.max(0, Math.min(mem.length() - 1, nowIdx() - g.optInt("s")));
            card.addView(tv("القسط " + money(g.optLong("a")) + "  •  " + mem.length() + " أعضاء  •  يقبض هذا الشهر: " + mem.optString(cur), 13, SUB, false), lp(4));
            card.setOnClickListener(v -> { open = k; month = Math.max(0, Math.min(mem.length() - 1, nowIdx() - g.optInt("s"))); detail(); }); c.addView(card, lp(10));
        }
        TextView fab = tv("＋ جمعية جديدة", 17, Color.BLACK, true); fab.setPadding(dp(26), dp(14), dp(26), dp(14)); fab.setBackground(bg(GOLD, 28));
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL); fp.bottomMargin = dp(28); root.addView(fab, fp); fab.setOnClickListener(v -> create());
    }

    void create() {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(18), dp(18), dp(18), dp(8)); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText n = input("اسم الجمعية", 1, false), a = input("القسط الشهري (جنيه)", 1, true), m = input("الأعضاء بترتيب القبض، كل اسم في سطر", 5, false);
        f.addView(n); f.addView(a, lp(8)); f.addView(m, lp(8)); f.addView(tv("تبدأ من الشهر الحالي. ترتيب الأسماء = ترتيب القبض.", 12, SUB, false), lp(6));
        ScrollView sv = new ScrollView(this); sv.addView(f);
        new AlertDialog.Builder(this).setView(sv).setPositiveButton("حفظ", (d, w) -> {
            try {
                JSONArray mem = new JSONArray(); for (String s : m.getText().toString().split("\n")) if (!s.trim().isEmpty()) mem.put(s.trim());
                long amt = a.getText().toString().isEmpty() ? 0 : Long.parseLong(a.getText().toString());
                if (n.getText().toString().trim().isEmpty() || mem.length() < 2 || amt <= 0) { Toast.makeText(this, "اكتب الاسم والقسط وعضوين على الأقل", Toast.LENGTH_LONG).show(); return; }
                JSONObject g = new JSONObject(); g.put("n", n.getText().toString().trim()); g.put("a", amt); g.put("m", mem); g.put("s", nowIdx()); g.put("p", new JSONObject()); all.put(g); save(); home();
            } catch (Exception e) { Toast.makeText(this, "تأكد من البيانات", Toast.LENGTH_SHORT).show(); }
        }).setNegativeButton("إلغاء", null).show();
    }

    void detail() {
        root.removeAllViews(); final JSONObject g = all.optJSONObject(open); final JSONArray mem = g.optJSONArray("m"); final int N = mem.length();
        ScrollView sv = new ScrollView(this); LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c); root.addView(sv);
        c.addView(tv("🤝 " + g.optString("n"), 24, GOLD, true));
        int abs = g.optInt("s") + month; String when = MN[abs % 12] + " " + (abs / 12);
        LinearLayout nav = new LinearLayout(this); nav.setGravity(Gravity.CENTER_VERTICAL);
        TextView next = tv("◀", 22, GOLD, true), prev = tv("▶", 22, GOLD, true); next.setPadding(dp(16), dp(8), dp(16), dp(8)); prev.setPadding(dp(16), dp(8), dp(16), dp(8));
        TextView mt = tv("الشهر " + (month + 1) + " من " + N + "\n" + when, 16, TXT, true); mt.setGravity(Gravity.CENTER);
        prev.setOnClickListener(v -> { if (month > 0) { month--; detail(); } }); next.setOnClickListener(v -> { if (month < N - 1) { month++; detail(); } });
        nav.addView(prev); nav.addView(mt, new LinearLayout.LayoutParams(0, -2, 1)); nav.addView(next); c.addView(nav, lp(10));
        JSONArray paid = g.optJSONObject("p").optJSONArray("" + month); if (paid == null) paid = new JSONArray(); final Set<Integer> ps = new HashSet<>(); for (int i = 0; i < paid.length(); i++) ps.add(paid.optInt(i));
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(16), dp(14), dp(16), dp(14)); box.setBackground(bg(Color.parseColor("#4A2E12"), 18));
        box.addView(tv("💵 يقبض: " + mem.optString(month), 18, GOLD, true));
        box.addView(tv("المجموع: " + money(g.optLong("a") * N) + "   •   المحصّل: " + money(g.optLong("a") * ps.size()), 14, TXT, false), lp(4));
        long left = g.optLong("a") * (N - ps.size()); box.addView(tv(left == 0 ? "✅ كل الأقساط اتدفعت" : "⏳ متبقي " + money(left) + " (" + (N - ps.size()) + " لم يدفعوا)", 14, left == 0 ? GRN : RED, true), lp(4)); c.addView(box, lp(12));
        for (int i = 0; i < N; i++) {
            final int k = i; boolean p = ps.contains(i); TextView r = tv((p ? "✅  " : "⬜  ") + mem.optString(i) + (i == month ? "  (قابض)" : ""), 16, p ? GRN : TXT, false);
            r.setPadding(dp(16), dp(14), dp(16), dp(14)); r.setBackground(bg(CARD, 14));
            r.setOnClickListener(v -> { try { if (!ps.remove(k)) ps.add(k); g.getJSONObject("p").put("" + month, new JSONArray(ps)); save(); detail(); } catch (Exception e) {} }); c.addView(r, lp(8));
        }
        TextView del = tv("🗑️ حذف الجمعية", 13, RED, false); del.setPadding(0, dp(18), 0, dp(10));
        del.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage("تحذف الجمعية وكل سجلاتها؟").setPositiveButton("حذف", (d, w) -> { all.remove(open); save(); open = -1; home(); }).setNegativeButton("إلغاء", null).show()); c.addView(del);
    }
}
