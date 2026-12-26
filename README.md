# 中国日历（ChinaCalendar）

一个简洁、离线可用的安卓日历 app：月视图、农历、传统节日、二十四节气、法定节假日与调休。

## 功能

- 月视图日历，可翻月，点「今天」回到本月；今天高亮，点任意日期看详情。
- 公历 + 农历（数据表法换算，覆盖 2019–2040 年农历年，界面主要面向 2020–2040）。
- 中国传统节日：春节、元宵、龙抬头、清明、端午、七夕、中元、中秋、重阳、腊八、小年、除夕等。
- 二十四节气：按太阳黄经天文公式计算（北京时间日期）。
- 法定节假日与调休：内置 2025–2027 年国务院办公厅放假安排，放假标「休」、调休补班标「班」；之后年份公布前只标节日当天。
- 常见纪念日：妇女节、植树节、劳动节、青年节、儿童节、建军节、教师节、国庆节、圣诞节、情人节、母亲节、父亲节等。
- 完全离线：不声明任何权限，无网络权限。

## 构建 APK（GitHub Actions）

把本项目推到 GitHub 后，`.github/workflows/build.yml` 会在 push 到 `main` 分支时自动运行：

1. JDK 17（Temurin）+ Android SDK platform 34 / build-tools 34.0.0；
2. Gradle 8.7 执行 `gradle assembleDebug`；
3. 在 Actions 运行页面下载 artifact `china-calendar-apk`，里面是 `app-debug.apk`，传到手机安装即可。

也可以在 Actions 页面手动点 **Run workflow** 触发。

## 本地构建（可选）

需要 JDK 17、Android SDK（compileSdk 34）和 Gradle 8.7：

```bash
gradle assembleDebug
# APK 在 app/build/outputs/apk/debug/app-debug.apk
```

## 配置

- Android Gradle Plugin 8.5.2，Gradle 8.7，JDK 17
- compileSdk / targetSdk 34，minSdk 26（Android 8.0+）
- 原生 Java 单 Activity，零第三方依赖

## 说明

- 节气日期由低精度太阳黄经公式计算，个别年份可能与历书差一天，以官方历书为准。
- 法定放假安排以国务院办公厅当年通知为准；2028 年及以后需在公布后更新 `MainActivity.java` 里的放假表。
