package com.example.chinacalendar;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 简洁中国日历：月视图 + 农历 + 传统节日 + 节气 + 法定节假日/调休。完全离线。 */
public class MainActivity extends Activity {

    // ---------- 农历数据表：{农历年, 正月初一距1970-01-01天数, 闰月(0=无), 各月天数(0=30天,9=29天，含闰月按顺序)} ----------
    private static final Object[][] LUNAR = {
        {2019, 17932, 0, "090909909900"},
        {2020, 18286, 4, "9000909909090"},
        {2021, 18670, 0, "900909090909"},
        {2022, 19024, 0, "090900909090"},
        {2023, 19379, 2, "9099009009090"},
        {2024, 19763, 0, "909909009009"},
        {2025, 20117, 6, "0909909090009"},
        {2026, 20501, 0, "090990990009"},
        {2027, 20855, 0, "009099099009"},
        {2028, 21209, 5, "0009099099009"},
        {2029, 21593, 0, "009090909900"},
        {2030, 21948, 0, "909009090909"},
        {2031, 22302, 3, "9009090090909"},
        {2032, 22686, 0, "099090090090"},
        {2033, 23041, 11, "9099090900090"},
        {2034, 23425, 0, "909909090090"},
        {2035, 23779, 0, "090990990090"},
        {2036, 24133, 6, "0090990990900"},
        {2037, 24517, 0, "009099099090"},
        {2038, 24871, 0, "009090909909"},
        {2039, 25225, 5, "0090090909099"},
        {2040, 25609, 0, "090090900909"},
    };
    private static final String[] LUNAR_MONTH = {"正月","二月","三月","四月","五月","六月","七月","八月","九月","十月","冬月","腊月"};
    private static final String[] LUNAR_DAY = {"初一","初二","初三","初四","初五","初六","初七","初八","初九","初十",
            "十一","十二","十三","十四","十五","十六","十七","十八","十九","二十",
            "廿一","廿二","廿三","廿四","廿五","廿六","廿七","廿八","廿九","三十"};
    private static final String[] ZODIAC = {"鼠","牛","虎","兔","龙","蛇","马","羊","猴","鸡","狗","猪"};
    private static final String[] GAN = {"甲","乙","丙","丁","戊","己","庚","辛","壬","癸"};
    private static final String[] ZHI = {"子","丑","寅","卯","辰","巳","午","未","申","酉","戌","亥"};

    // 农历节日：月*100+日 -> 名称（闰月不重复过节）
    private static final Map<Integer, String> LUNAR_FEST = new HashMap<>();
    static {
        LUNAR_FEST.put(101, "春节"); LUNAR_FEST.put(115, "元宵节"); LUNAR_FEST.put(202, "龙抬头");
        LUNAR_FEST.put(505, "端午节"); LUNAR_FEST.put(707, "七夕"); LUNAR_FEST.put(715, "中元节");
        LUNAR_FEST.put(815, "中秋节"); LUNAR_FEST.put(909, "重阳节"); LUNAR_FEST.put(1001, "寒衣节");
        LUNAR_FEST.put(1015, "下元节"); LUNAR_FEST.put(1208, "腊八节"); LUNAR_FEST.put(1223, "小年");
    }
    // 公历节日/纪念日：月*100+日
    private static final Map<Integer, String> SOLAR_FEST = new HashMap<>();
    static {
        SOLAR_FEST.put(101, "元旦"); SOLAR_FEST.put(214, "情人节"); SOLAR_FEST.put(308, "妇女节");
        SOLAR_FEST.put(312, "植树节"); SOLAR_FEST.put(315, "消费者日"); SOLAR_FEST.put(401, "愚人节");
        SOLAR_FEST.put(501, "劳动节"); SOLAR_FEST.put(504, "青年节"); SOLAR_FEST.put(601, "儿童节");
        SOLAR_FEST.put(801, "建军节"); SOLAR_FEST.put(910, "教师节"); SOLAR_FEST.put(1001, "国庆节");
        SOLAR_FEST.put(1031, "万圣夜"); SOLAR_FEST.put(1111, "双十一"); SOLAR_FEST.put(1224, "平安夜");
        SOLAR_FEST.put(1225, "圣诞节");
    }

    // 法定放假（休）与调休补班（班）：2025-2027 国务院办公厅安排。格式 yyyyMMdd，区间用 ~ 连接
    private static final String[] REST_RANGES = {
            // 2025
            "20250101", "20250128~20250204", "20250404~20250406", "20250501~20250505",
            "20250531~20250602", "20251001~20251008",
            // 2026（国办发明电〔2025〕7号）
            "20260101~20260103", "20260215~20260223", "20260404~20260406", "20260501~20260505",
            "20260619~20260621", "20260925~20260927", "20261001~20261007",
            // 2027（国办发明电〔2026〕10号）
            "20270101~20270103", "20270205~20270213", "20270403~20270405", "20270501~20270505",
            "20270609", "20270915", "20271001~20271007"
    };
    private static final String[] WORK_DAYS = {
            "20250126", "20250208", "20250427", "20250928", "20251011",           // 2025
            "20260104", "20260214", "20260228", "20260509", "20260920", "20261010", // 2026
            "20270131", "20270214", "20270508", "20270926", "20271009"              // 2027
    };
    private static final Map<LocalDate, String> REST = new HashMap<>();
    private static final Map<LocalDate, String> WORK = new HashMap<>();
    static {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyyMMdd");
        for (String r : REST_RANGES) {
            String[] p = r.split("~");
            LocalDate a = LocalDate.parse(p[0], f);
            LocalDate b = p.length > 1 ? LocalDate.parse(p[1], f) : a;
            for (LocalDate d = a; !d.isAfter(b); d = d.plusDays(1)) REST.put(d, "休");
        }
        for (String s : WORK_DAYS) WORK.put(LocalDate.parse(s, f), "班");
    }

    private static final String[] TERMS = {"小寒","大寒","立春","雨水","惊蛰","春分","清明","谷雨",
            "立夏","小满","芒种","夏至","小暑","大暑","立秋","处暑","白露","秋分",
            "寒露","霜降","立冬","小雪","大雪","冬至"};

    private YearMonth shown;
    private LocalDate selected;
    private TextView title;
    private GridLayout grid;
    private TextView detail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        shown = YearMonth.now();
        selected = LocalDate.now();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));
        root.setBackgroundColor(Color.WHITE);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        Button prev = navButton("‹ 上月");
        Button next = navButton("下月 ›");
        Button today = navButton("今天");
        title = new TextView(this);
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        prev.setOnClickListener(v -> { shown = shown.minusMonths(1); render(); });
        next.setOnClickListener(v -> { shown = shown.plusMonths(1); render(); });
        today.setOnClickListener(v -> { shown = YearMonth.now(); selected = LocalDate.now(); render(); });
        bar.addView(prev); bar.addView(title); bar.addView(today); bar.addView(next);
        root.addView(bar);

        LinearLayout week = new LinearLayout(this);
        week.setOrientation(LinearLayout.HORIZONTAL);
        String[] wd = {"一","二","三","四","五","六","日"};
        for (int i = 0; i < 7; i++) {
            TextView t = new TextView(this);
            t.setText(wd[i]);
            t.setGravity(Gravity.CENTER);
            t.setTextSize(13);
            t.setTextColor(i >= 5 ? Color.rgb(211, 47, 47) : Color.GRAY);
            t.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            week.addView(t);
        }
        root.addView(week);

        grid = new GridLayout(this);
        grid.setColumnCount(7);
        root.addView(grid);

        detail = new TextView(this);
        detail.setTextSize(15);
        detail.setPadding(dp(4), dp(14), dp(4), dp(4));
        detail.setLineSpacing(0, 1.25f);
        ScrollView sv = new ScrollView(this);
        sv.addView(detail);
        root.addView(sv, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);
        render();
    }

    private Button navButton(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(14);
        b.setAllCaps(false);
        return b;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void render() {
        title.setText(shown.getYear() + "年" + shown.getMonthValue() + "月");
        grid.removeAllViews();
        LocalDate first = shown.atDay(1);
        int lead = first.getDayOfWeek().getValue() - 1; // 周一为首列
        LocalDate start = first.minusDays(lead);
        int cellW = (getResources().getDisplayMetrics().widthPixels - dp(24)) / 7;
        for (int i = 0; i < 42; i++) {
            LocalDate d = start.plusDays(i);
            grid.addView(cell(d, cellW));
        }
        detail.setText(describe(selected));
    }

    private View cell(LocalDate d, int w) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER);
        c.setPadding(0, dp(4), 0, dp(4));
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = w; lp.height = dp(58);
        c.setLayoutParams(lp);

        boolean inMonth = YearMonth.from(d).equals(shown);
        boolean weekend = d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY;
        String badge = REST.containsKey(d) ? "休" : (WORK.containsKey(d) ? "班" : null);

        TextView top = new TextView(this);
        top.setGravity(Gravity.CENTER);
        top.setText(String.valueOf(d.getDayOfMonth()) + (badge == null ? "" : " " + badge));
        top.setTextSize(16);
        int color = !inMonth ? Color.LTGRAY
                : "休".equals(badge) || weekend ? Color.rgb(211, 47, 47)
                : Color.rgb(33, 33, 33);
        if ("班".equals(badge)) color = Color.rgb(33, 33, 33);
        top.setTextColor(color);
        if (d.equals(LocalDate.now())) top.setTypeface(Typeface.DEFAULT_BOLD);
        c.addView(top);

        String sub = subLabel(d);
        TextView bottom = new TextView(this);
        bottom.setGravity(Gravity.CENTER);
        bottom.setText(sub);
        bottom.setTextSize(10);
        bottom.setMaxLines(1);
        boolean fest = isFestivalLabel(d, sub);
        bottom.setTextColor(!inMonth ? Color.LTGRAY
                : fest ? Color.rgb(211, 47, 47) : Color.GRAY);
        c.addView(bottom);

        if (d.equals(LocalDate.now()) || d.equals(selected)) {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(10));
            if (d.equals(LocalDate.now())) {
                bg.setColor(Color.rgb(255, 235, 238));
                bg.setStroke(dp(2), Color.rgb(211, 47, 47));
            } else {
                bg.setColor(Color.rgb(227, 242, 253));
                bg.setStroke(dp(1), Color.rgb(25, 118, 210));
            }
            c.setBackground(bg);
        }
        c.setOnClickListener(v -> { selected = d; shown = YearMonth.from(d); render(); });
        return c;
    }

    /** 格子小字：节日/节气优先，其次农历初一显示月名，否则农历日。 */
    private String subLabel(LocalDate d) {
        List<String> f = festivals(d);
        if (!f.isEmpty()) return f.get(0);
        int[] l = lunar(d);
        if (l == null) return "";
        if (l[2] == 1) return (l[3] == 1 ? "闰" : "") + LUNAR_MONTH[l[1] - 1];
        return LUNAR_DAY[l[2] - 1];
    }

    private boolean isFestivalLabel(LocalDate d, String sub) {
        return festivals(d).contains(sub);
    }

    /** 某日的节日/节气/纪念日列表。 */
    private List<String> festivals(LocalDate d) {
        List<String> out = new ArrayList<>();
        String sf = SOLAR_FEST.get(d.getMonthValue() * 100 + d.getDayOfMonth());
        if (sf != null) out.add(sf);
        // 母亲节：5月第二个周日；父亲节：6月第三个周日
        if (d.getMonthValue() == 5 && d.getDayOfWeek() == DayOfWeek.SUNDAY
                && d.getDayOfMonth() > 7 && d.getDayOfMonth() <= 14) out.add("母亲节");
        if (d.getMonthValue() == 6 && d.getDayOfWeek() == DayOfWeek.SUNDAY
                && d.getDayOfMonth() > 14 && d.getDayOfMonth() <= 21) out.add("父亲节");
        int[] l = lunar(d);
        if (l != null && l[3] == 0) {
            String lf = LUNAR_FEST.get(l[1] * 100 + l[2]);
            if (lf != null) out.add(lf);
            // 除夕：腊月最后一天
            if (l[1] == 12) {
                int[] n = lunar(d.plusDays(1));
                if (n != null && n[1] == 1 && n[2] == 1) out.add("除夕");
            }
        }
        String term = solarTerm(d);
        if (term != null) out.add(term);
        return out;
    }

    private String describe(LocalDate d) {
        StringBuilder sb = new StringBuilder();
        String[] wd = {"一","二","三","四","五","六","日"};
        sb.append(d.getYear()).append("年").append(d.getMonthValue()).append("月")
          .append(d.getDayOfMonth()).append("日 星期")
          .append(wd[d.getDayOfWeek().getValue() - 1]);
        if (d.equals(LocalDate.now())) sb.append("（今天）");
        sb.append("\n");
        int[] l = lunar(d);
        if (l != null) {
            int gz = (l[0] - 4) % 60;
            sb.append("农历 ").append(GAN[gz % 10]).append(ZHI[gz % 12])
              .append("年（").append(ZODIAC[(l[0] - 4) % 12]).append("年）")
              .append(l[3] == 1 ? "闰" : "").append(LUNAR_MONTH[l[1] - 1])
              .append(LUNAR_DAY[l[2] - 1]).append("\n");
        }
        List<String> f = festivals(d);
        if (!f.isEmpty()) sb.append("节日：").append(String.join("、", f)).append("\n");
        if (REST.containsKey(d)) sb.append("法定放假：休\n");
        else if (WORK.containsKey(d)) sb.append("调休补班：班\n");
        // 本月节日一览
        sb.append("\n— 本月节日 —\n");
        YearMonth ym = YearMonth.from(d);
        boolean any = false;
        for (int i = 1; i <= ym.lengthOfMonth(); i++) {
            LocalDate dd = ym.atDay(i);
            List<String> ff = festivals(dd);
            String badge = REST.containsKey(dd) ? " 休" : (WORK.containsKey(dd) ? " 班" : "");
            if (!ff.isEmpty() || !badge.isEmpty()) {
                sb.append(ym.getMonthValue()).append("月").append(i).append("日 ")
                  .append(String.join("、", ff)).append(badge).append("\n");
                any = true;
            }
        }
        if (!any) sb.append("（无）\n");
        return sb.toString();
    }

    /** 公历转农历，返回 {农历年, 月, 日, 是否闰月}，超出数据表返回 null。 */
    private int[] lunar(LocalDate d) {
        long epoch = d.toEpochDay();
        for (Object[] row : LUNAR) {
            int year = (Integer) row[0];
            long start = (Integer) row[1];
            int leap = (Integer) row[2];
            String lens = (String) row[3];
            long total = 0;
            for (char ch : lens.toCharArray()) total += (ch == '0' ? 30 : 29);
            if (epoch < start || epoch >= start + total) continue;
            long off = epoch - start;
            int month = 1;
            boolean leapDone = false;
            for (int i = 0; i < lens.length(); i++) {
                int len = lens.charAt(i) == '0' ? 30 : 29;
                boolean isLeap = leap != 0 && month == leap && leapDone;
                if (off < len) return new int[]{year, month, (int) off + 1, isLeap ? 1 : 0};
                off -= len;
                if (leap != 0 && month == leap && !leapDone) {
                    leapDone = true; // 下一个是闰月，月号不变
                } else {
                    month++;
                }
            }
        }
        return null;
    }

    /** 二十四节气：太阳视黄经到达 285°+15°k 的北京时间日期（低精度公式）。 */
    private String solarTerm(LocalDate d) {
        double lonToday = sunLongitude(d);
        double lonTomorrow = sunLongitude(d.plusDays(1));
        for (int k = 0; k < 24; k++) {
            double target = (285 + 15 * k) % 360;
            if (crossed(lonToday, lonTomorrow, target)) return TERMS[k];
        }
        return null;
    }

    private boolean crossed(double a, double b, double target) {
        double da = norm(target - a), db = norm(b - a);
        return da > 0 && da <= db;
    }

    private double norm(double x) {
        x %= 360;
        return x < 0 ? x + 360 : x;
    }

    /** 某日北京时间 0 时的太阳视黄经（度）。 */
    private double sunLongitude(LocalDate d) {
        // 儒略日：epochDay 0 = 1970-01-01，JD 2440587.5 为该日 0 时 UT；北京 0 时 = 前日 16 时 UT
        double jd = d.toEpochDay() + 2440587.5 - 8.0 / 24.0;
        double t = (jd - 2451545.0) / 36525.0;
        double l0 = norm(280.46646 + t * (36000.76983 + 0.0003032 * t));
        double m = Math.toRadians(norm(357.52911 + t * (35999.05029 - 0.0001537 * t)));
        double c = (1.914602 - t * (0.004817 + 0.000014 * t)) * Math.sin(m)
                + (0.019993 - 0.000101 * t) * Math.sin(2 * m)
                + 0.000289 * Math.sin(3 * m);
        double omega = Math.toRadians(125.04 - 1934.136 * t);
        return norm(l0 + c - 0.00569 - 0.00478 * Math.sin(omega));
    }
}
