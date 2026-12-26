package com.example.chinacalendar;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;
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
import java.time.ZoneId;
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
        SOLAR_FEST.put(305, "学雷锋日"); SOLAR_FEST.put(422, "地球日");
        SOLAR_FEST.put(423, "读书日"); SOLAR_FEST.put(424, "航天日");
        SOLAR_FEST.put(512, "护士节"); SOLAR_FEST.put(518, "博物馆日");
        SOLAR_FEST.put(605, "环境日"); SOLAR_FEST.put(626, "禁毒日");
        SOLAR_FEST.put(701, "建党节·香港回归"); SOLAR_FEST.put(707, "七七事变");
        SOLAR_FEST.put(815, "日本投降日"); SOLAR_FEST.put(903, "抗战胜利日");
        SOLAR_FEST.put(918, "九一八事变"); SOLAR_FEST.put(930, "烈士纪念日");
        SOLAR_FEST.put(1010, "辛亥革命纪念日"); SOLAR_FEST.put(1017, "扶贫日");
        SOLAR_FEST.put(1025, "抗美援朝纪念日"); SOLAR_FEST.put(1109, "消防日");
        SOLAR_FEST.put(1204, "宪法日"); SOLAR_FEST.put(1209, "一二·九运动");
        SOLAR_FEST.put(1213, "南京大屠杀死难者国家公祭日"); SOLAR_FEST.put(1220, "澳门回归");
        SOLAR_FEST.put(1226, "毛泽东诞辰");
        SOLAR_FEST.put(110, "警察节"); SOLAR_FEST.put(214, "情人节");
        SOLAR_FEST.put(301, "国际海豹日"); SOLAR_FEST.put(321, "世界森林日");
        SOLAR_FEST.put(322, "世界水日"); SOLAR_FEST.put(323, "世界气象日");
        SOLAR_FEST.put(407, "世界卫生日"); SOLAR_FEST.put(415, "国家安全教育日");
        SOLAR_FEST.put(426, "知识产权日"); SOLAR_FEST.put(515, "国际家庭日");
        SOLAR_FEST.put(520, "网络情人节"); SOLAR_FEST.put(531, "世界无烟日");
        SOLAR_FEST.put(625, "全国土地日"); SOLAR_FEST.put(711, "中国航海日");
        SOLAR_FEST.put(819, "中国医师节"); SOLAR_FEST.put(825, "全国残疾预防日");
        SOLAR_FEST.put(1008, "全国高血压日"); SOLAR_FEST.put(1016, "世界粮食日");
        SOLAR_FEST.put(1028, "男性健康日"); SOLAR_FEST.put(1108, "记者节");
        SOLAR_FEST.put(1114, "联合国糖尿病日"); SOLAR_FEST.put(1201, "世界艾滋病日");
        SOLAR_FEST.put(1202, "全国交通安全日"); SOLAR_FEST.put(1203, "国际残疾人日");
        SOLAR_FEST.put(909, "毛泽东逝世纪念日");
        SOLAR_FEST.put(822, "邓小平诞辰");
        SOLAR_FEST.put(1112, "孙中山诞辰"); SOLAR_FEST.put(1208, "朱德诞辰");
        SOLAR_FEST.put(305, "周恩来诞辰·学雷锋日");
        SOLAR_FEST.put(104, "世界盲文日");
        SOLAR_FEST.put(126, "国际海关日");
        SOLAR_FEST.put(127, "国际大屠杀纪念日");
        SOLAR_FEST.put(202, "世界湿地日");
        SOLAR_FEST.put(210, "国际气象节");
        SOLAR_FEST.put(221, "国际母语日");
        SOLAR_FEST.put(303, "全国爱耳日");
        SOLAR_FEST.put(309, "保护母亲河日");
        SOLAR_FEST.put(314, "白色情人节");
        SOLAR_FEST.put(321, "世界森林日");
        SOLAR_FEST.put(322, "世界水日");
        SOLAR_FEST.put(323, "世界气象日");
        SOLAR_FEST.put(402, "国际儿童图书日");
        SOLAR_FEST.put(407, "世界卫生日");
        SOLAR_FEST.put(415, "国家安全教育日");
        SOLAR_FEST.put(503, "世界新闻自由日");
        SOLAR_FEST.put(508, "世界红十字日");
        SOLAR_FEST.put(517, "世界电信日");
        SOLAR_FEST.put(529, "国际维和人员日");
        SOLAR_FEST.put(606, "全国爱眼日");
        SOLAR_FEST.put(608, "世界海洋日");
        SOLAR_FEST.put(611, "中国人口日");
        SOLAR_FEST.put(614, "世界献血日");
        SOLAR_FEST.put(623, "奥林匹克日");
        SOLAR_FEST.put(629, "全国科普日");
        SOLAR_FEST.put(702, "国际体育记者日");
        SOLAR_FEST.put(708, "世界过敏日");
        SOLAR_FEST.put(711, "中国航海日·世界人口日");
        SOLAR_FEST.put(718, "曼德拉日");
        SOLAR_FEST.put(720, "人类月球日");
        SOLAR_FEST.put(728, "世界肝炎日");
        SOLAR_FEST.put(808, "全民健身日");
        SOLAR_FEST.put(826, "全国律师咨询日");
        SOLAR_FEST.put(928, "孔子诞辰");
        SOLAR_FEST.put(1014, "世界标准日");
        SOLAR_FEST.put(1015, "国际盲人节");
        SOLAR_FEST.put(1020, "世界厨师日");
        SOLAR_FEST.put(1024, "联合国日");
        SOLAR_FEST.put(1026, "环卫工人节");
        SOLAR_FEST.put(1029, "世界卒中日");
        SOLAR_FEST.put(1110, "世界青年节");
        SOLAR_FEST.put(1116, "国际宽容日");
        SOLAR_FEST.put(1117, "国际大学生节");
        SOLAR_FEST.put(1119, "世界厕所日");
        SOLAR_FEST.put(1121, "世界电视日");
        SOLAR_FEST.put(1205, "国际志愿者日");
        SOLAR_FEST.put(1207, "国际民航日");
        SOLAR_FEST.put(1210, "世界人权日");
        SOLAR_FEST.put(1218, "国际移徙者日");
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
    private LinearLayout eventList;
    private GestureDetector gesture;
    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        if (gesture != null) gesture.onTouchEvent(e);
        return super.dispatchTouchEvent(e);
    }
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        shown = YearMonth.now(ZoneId.of("Asia/Shanghai"));
        selected = LocalDate.now(ZoneId.of("Asia/Shanghai"));
        prefs = getSharedPreferences("events", MODE_PRIVATE);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(8));
        root.setBackgroundColor(Color.WHITE);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        title = new TextView(this);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.rgb(20,20,20));
        title.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        bar.addView(title);
        TextView prevBtn = new TextView(this);
        prevBtn.setText("‹"); prevBtn.setTextSize(32); prevBtn.setGravity(Gravity.CENTER);
        prevBtn.setPadding(dp(8),0,dp(8),dp(4));
        prevBtn.setOnClickListener(v -> { shown = shown.minusMonths(1); render(); });
        bar.addView(prevBtn);
        TextView nextBtn = new TextView(this);
        nextBtn.setText("›"); nextBtn.setTextSize(32); nextBtn.setGravity(Gravity.CENTER);
        nextBtn.setPadding(dp(8),0,dp(8),dp(4));
        nextBtn.setOnClickListener(v -> { shown = shown.plusMonths(1); render(); });
        bar.addView(nextBtn);
        TextView todayBtn = pill("今天");
        todayBtn.setOnClickListener(v -> { shown = YearMonth.now(ZoneId.of("Asia/Shanghai")); selected = LocalDate.now(ZoneId.of("Asia/Shanghai")); render(); });
        bar.addView(todayBtn);
        TextView add = new TextView(this);
        add.setText("+");
        add.setTextSize(30);
        add.setGravity(Gravity.CENTER);
        add.setTextColor(Color.rgb(20,20,20));
        add.setPadding(dp(14),0,dp(4),dp(4));
        add.setOnClickListener(v -> addEvent());
        bar.addView(add);
        root.addView(bar);

        LinearLayout week = new LinearLayout(this);
        week.setOrientation(LinearLayout.HORIZONTAL);
        week.setPadding(0, dp(14), 0, dp(6));
        String[] wd = {"日","一","二","三","四","五","六"};
        for (int i = 0; i < 7; i++) {
            TextView t = new TextView(this);
            t.setText(wd[i]);
            t.setGravity(Gravity.CENTER);
            t.setTextSize(13);
            t.setTextColor(i==0 ? Color.rgb(220,40,40) : i==6 ? Color.rgb(30,100,220) : Color.GRAY);
            t.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            week.addView(t);
        }
        root.addView(week);

        grid = new GridLayout(this);
        grid.setColumnCount(7);
        root.addView(grid);

        View div = new View(this);
        div.setBackgroundColor(Color.rgb(235,235,235));
        root.addView(div, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));

        detail = new TextView(this);
        detail.setTextSize(16);
        detail.setTypeface(Typeface.DEFAULT_BOLD);
        detail.setPadding(dp(2), dp(12), dp(2), dp(6));
        root.addView(detail);

        eventList = new LinearLayout(this);
        eventList.setOrientation(LinearLayout.VERTICAL);
        ScrollView sv = new ScrollView(this);
        sv.addView(eventList);
        root.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        GestureDetector gd = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (e1 == null || e2 == null) return false;
                float dx = e2.getX() - e1.getX();
                if (Math.abs(dx) > dp(60) && Math.abs(dx) > Math.abs(e2.getY()-e1.getY())) {
                    shown = dx < 0 ? shown.plusMonths(1) : shown.minusMonths(1);
                    render();
                    return true;
                }
                return false;
            }
        });
        gesture = gd;

        setContentView(root);
        render();
    }

    @Override protected void onResume() {
        super.onResume();
        if (grid != null) render();
    }

    private TextView pill(String s) {
        TextView b = new TextView(this);
        b.setText(s); b.setTextSize(14); b.setGravity(Gravity.CENTER);
        b.setPadding(dp(14), dp(6), dp(14), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(20)); bg.setColor(Color.rgb(240,240,240));
        b.setBackground(bg);
        return b;
    }

    private List<String> eventsOf(LocalDate d) {
        List<String> out = new ArrayList<>();
        String v = prefs.getString(d.toString(), "");
        if (!v.isEmpty()) for (String line : v.split("\n")) if (!line.isEmpty()) out.add(line);
        return out;
    }

    private void saveEvents(LocalDate d, List<String> list) {
        prefs.edit().putString(d.toString(), String.join("\n", list)).apply();
    }

    private void addEvent() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        EditText titleEt = new EditText(this);
        titleEt.setHint("日程标题");
        EditText timeEt = new EditText(this);
        timeEt.setHint("时间，如 09:30");
        box.addView(titleEt); box.addView(timeEt);
        new AlertDialog.Builder(this)
            .setTitle(selected.getMonthValue() + "月" + selected.getDayOfMonth() + "日 添加日程")
            .setView(box)
            .setPositiveButton("保存", (dlg, w) -> {
                String t = titleEt.getText().toString().trim();
                if (t.isEmpty()) { Toast.makeText(this, "标题不能为空", Toast.LENGTH_SHORT).show(); return; }
                String time = timeEt.getText().toString().trim();
                List<String> list = eventsOf(selected);
                list.add((time.isEmpty() ? "全天" : time) + "\t" + t);
                saveEvents(selected, list);
                scheduleReminder(selected, time, t);
                render();
            })
            .setNegativeButton("取消", null)
            .show();
    }

    /** 时间为 HH:mm 时，在选中日期北京时间该时刻设提醒；过去时间不设。 */
    private void scheduleReminder(LocalDate date, String time, String title) {
        if (time == null || !time.matches("([01]?\\d|2[0-3]):[0-5]\\d")) return;
        String[] hm = time.split(":");
        long trigger = date.atTime(Integer.parseInt(hm[0]), Integer.parseInt(hm[1]))
                .atZone(ZoneId.of("Asia/Shanghai")).toInstant().toEpochMilli();
        if (trigger <= System.currentTimeMillis()) return;
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("title", title);
        intent.putExtra("time", time);
        int code = (date.toString() + time + title).hashCode();
        PendingIntent pi = PendingIntent.getBroadcast(this, code, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (am == null) return;
        if (Build.VERSION.SDK_INT >= 31 && am.canScheduleExactAlarms()) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
        } else if (Build.VERSION.SDK_INT < 31) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
        }
        Toast.makeText(this, "已设提醒 " + time, Toast.LENGTH_SHORT).show();
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void render() {
        title.setText(shown.getYear() + "年" + shown.getMonthValue() + "月");
        grid.removeAllViews();
        LocalDate first = shown.atDay(1);
        int lead = first.getDayOfWeek().getValue() % 7; // 周日为首列
        LocalDate start = first.minusDays(lead);
        int cellW = (getResources().getDisplayMetrics().widthPixels - dp(32)) / 7;
        for (int i = 0; i < 42; i++) grid.addView(cell(start.plusDays(i), cellW));
        detail.setText(describe(selected));
        renderEvents();
    }

    private void renderEvents() {
        eventList.removeAllViews();
        List<String> list = eventsOf(selected);
        if (list.isEmpty()) {
            TextView t = new TextView(this);
            t.setText("暂无日程，点右上角 + 添加");
            t.setTextColor(Color.GRAY); t.setTextSize(14);
            t.setPadding(dp(2), dp(8), 0, dp(8));
            eventList.addView(t);
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            final int idx = i;
            String[] parts = list.get(i).split("\t", 2);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(4), dp(10), dp(4), dp(10));
            View barv = new View(this);
            barv.setBackgroundColor(Color.rgb(30,100,220));
            row.addView(barv, new LinearLayout.LayoutParams(dp(4), dp(34)));
            TextView time = new TextView(this);
            time.setText(parts[0]); time.setTextSize(14); time.setTextColor(Color.GRAY);
            time.setPadding(dp(12),0,dp(12),0);
            row.addView(time);
            TextView name = new TextView(this);
            name.setText(parts.length > 1 ? parts[1] : parts[0]);
            name.setTextSize(16);
            row.addView(name);
            row.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this).setTitle("删除日程？")
                    .setMessage(name.getText())
                    .setPositiveButton("删除", (dlg,w) -> {
                        List<String> l = eventsOf(selected);
                        if (idx < l.size()) l.remove(idx);
                        saveEvents(selected, l); render();
                    })
                    .setNegativeButton("取消", null).show();
                return true;
            });
            eventList.addView(row);
        }
    }

    private View cell(LocalDate d, int w) {
        FrameLayout frame = new FrameLayout(this);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = w; lp.height = dp(62);
        frame.setLayoutParams(lp);

        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setPadding(0, dp(3), 0, 0);
        frame.addView(c, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        boolean inMonth = YearMonth.from(d).equals(shown);
        String badge = REST.containsKey(d) ? "休" : (WORK.containsKey(d) ? "班" : null);

        TextView top = new TextView(this);
        top.setGravity(Gravity.CENTER);
        top.setText(String.valueOf(d.getDayOfMonth()));
        top.setTextSize(17);
        int color = !inMonth ? Color.rgb(200,200,200)
                : d.getDayOfWeek() == DayOfWeek.SUNDAY || "休".equals(badge) ? Color.rgb(220,40,40)
                : d.getDayOfWeek() == DayOfWeek.SATURDAY ? Color.rgb(30,100,220)
                : Color.rgb(30,30,30);
        top.setTextColor(color);
        if (d.equals(LocalDate.now(ZoneId.of("Asia/Shanghai"))) || d.equals(selected)) {
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(Color.TRANSPARENT);
            bg.setStroke(dp(2), d.equals(LocalDate.now(ZoneId.of("Asia/Shanghai"))) ? Color.rgb(220,40,40) : Color.rgb(30,100,220));
            top.setBackground(bg);
            if (d.equals(LocalDate.now(ZoneId.of("Asia/Shanghai")))) top.setTypeface(Typeface.DEFAULT_BOLD);
        }
        c.addView(top, new LinearLayout.LayoutParams(dp(34), dp(34)));

        String sub = subLabel(d);
        TextView bottom = new TextView(this);
        bottom.setGravity(Gravity.CENTER);
        bottom.setText(sub);
        bottom.setTextSize(10);
        bottom.setMaxLines(1);
        bottom.setTextColor(!inMonth ? Color.rgb(210,210,210)
                : isFestivalLabel(d, sub) ? Color.rgb(220,40,40) : Color.GRAY);
        c.addView(bottom);

        TextView dot = new TextView(this);
        dot.setText(eventsOf(d).isEmpty() ? " " : "●");
        dot.setTextSize(6);
        dot.setGravity(Gravity.CENTER);
        dot.setTextColor(Color.rgb(30,100,220));
        c.addView(dot);

        if (badge != null) {
            TextView b = new TextView(this);
            b.setText(badge); b.setTextSize(10);
            b.setTextColor("休".equals(badge) ? Color.rgb(220,40,40) : Color.GRAY);
            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            blp.gravity = Gravity.TOP | Gravity.END;
            blp.rightMargin = dp(2);
            frame.addView(b, blp);
        }
        frame.setOnClickListener(v -> { selected = d; shown = YearMonth.from(d); render(); });
        return frame;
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
        if (d.equals(LocalDate.now(ZoneId.of("Asia/Shanghai")))) sb.append("（今天）");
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
