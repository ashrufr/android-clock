package com.clock.alsaa;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.chrono.HijrahChronology;
import java.time.chrono.HijrahDate;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ArabicTimeHelper {

    private static final String[] HOUR_WORDS = {
            "", "الْوَاحِدَةُ",
            "الثَّانِيَةُ",
            "الثَّالِثَةُ",
            "الرَّابِعَةُ",
            "الْخَامِسَةُ",
            "السَّادِسَةُ",
            "السَّابِعَةُ",
            "الثَّامِنَةُ",
            "التَّاسِعَةُ",
            "الْعَاشِرَةُ",
            "الْحَادِيَةَ عَشْرَةَ",
            "الثَّانِيَةَ عَشْرَةَ"
    };

    private static final String[] UNITS = {
            "", "وَاحِدَة", "اثْنَتَانِ", "ثَلَاثٌ", "أَرْبَعٌ", "خَمْسٌ",
            "سِتٌّ", "سَبْعٌ", "ثَمَانٍ", "تِسْعٌ"
    };

    private static final String[] COMP_UNITS = {
            "", "إِحْدَى", "اثْنَتَانِ", "ثَلَاثٌ", "أَرْبَعٌ", "خَمْسٌ",
            "سِتٌّ", "سَبْعٌ", "ثَمَانٍ", "تِسْعٌ"
    };

    private static final String[] TENS_W = {
            "", "", "عِشْرُونَ", "ثَلَاثُونَ", "أَرْبَعُونَ", "خَمْسُونَ"
    };

    private static String minuteWords(int n, boolean prefixWa) {
        String p = prefixWa ? "وَ" : "";
        if (n == 1) return p + "دَقِيقَةٌ";
        if (n == 2) return p + "دَقِيقَتَانِ";
        if (n <= 10) return p + UNITS[n] + " دَقَائِقَ";
        if (n < 20) {
            if (n == 11) return p + "إِحْدَى عَشْرَةَ دَقِيقَةً";
            if (n == 12) return p + "اثْنَتَا عَشْرَةَ دَقِيقَةً";
            return p + UNITS[n % 10] + " عَشْرَةَ دَقِيقَةً";
        }
        int t = n / 10;
        int u = n % 10;
        if (u == 0) return p + TENS_W[t] + " دَقِيقَةً";
        return p + COMP_UNITS[u] + " وَ" + TENS_W[t] + " دَقِيقَةً";
    }

    public static String getTimeInArabic(Calendar now) {
        int h = now.get(Calendar.HOUR_OF_DAY);
        int m = now.get(Calendar.MINUTE);
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        int next = h12 == 12 ? 1 : h12 + 1;

        if (m == 0) return "السَّاعَةُ " + HOUR_WORDS[h12] + " تَمَامًا";
        if (m == 15) return "السَّاعَةُ " + HOUR_WORDS[h12] + " وَالرُّبْعُ";
        if (m == 30) return "السَّاعَةُ " + HOUR_WORDS[h12] + " وَالنِّصْفُ";
        if (m == 45) return "السَّاعَةُ " + HOUR_WORDS[next] + " إِلَّا الرُّبْعُ";
        if (m > 30) {
            int r = 60 - m;
            return "السَّاعَةُ " + HOUR_WORDS[next] + " إِلَّا " + minuteWords(r, false);
        }
        return "السَّاعَةُ " + HOUR_WORDS[h12] + " " + minuteWords(m, true);
    }

    public static String getPeriod(Calendar now) {
        int h = now.get(Calendar.HOUR_OF_DAY);
        return h >= 12 ? "مَسَاءً" : "صَبَاحًا";
    }

    private static final String[] DAY_NAMES = {
            "الْأَحَدُ", "الْإِثْنَيْنُ", "الثَّلَاثَاءُ", "الْأَرْبِعَاءُ",
            "الْخَمِيسُ", "الْجُمُعَةُ", "السَّبْتُ"
    };

    private static final String[] MONTH_NAMES = {
            "يَنَايِرُ", "فِبْرَايِرُ", "مَارِسُ", "أَبْرِيلُ", "مَايُو",
            "يُونْيُو", "يُولْيُو", "أَغُسْطُسُ", "سِبْتِمْبِرُ",
            "أُكْتُوبِرُ", "نُوفِمْبِرُ", "دِيسِمْبِرُ"
    };

    private static final String[] HIJRI_MONTH_NAMES = {
            "مُحَرَّم", "صَفَر", "رَبِيع الْأَوَّل", "رَبِيع الثَّانِي",
            "جُمَادَى الْأُولَى", "جُمَادَى الْآخِرَة", "رَجَب", "شَعْبَان",
            "رَمَضَان", "شَوَّال", "ذُو الْقَعْدَة", "ذُو الْحِجَّة"
    };

    public static String getDayName(Calendar now) {
        return DAY_NAMES[now.get(Calendar.DAY_OF_WEEK) - 1];
    }

    public static String getHijriDayMonth(Calendar now) {
        LocalDate localDate = LocalDate.of(
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH) + 1,
                now.get(Calendar.DAY_OF_MONTH));
        HijrahDate hijri = HijrahChronology.INSTANCE.date(localDate);
        int day = hijri.get(java.time.temporal.ChronoField.DAY_OF_MONTH);
        int month = hijri.get(java.time.temporal.ChronoField.MONTH_OF_YEAR) - 1;
        return day + " " + HIJRI_MONTH_NAMES[month];
    }

    public static String getArabicDate(Calendar now) {
        return DAY_NAMES[now.get(Calendar.DAY_OF_WEEK) - 1] + "، "
                + now.get(Calendar.DAY_OF_MONTH) + " "
                + MONTH_NAMES[now.get(Calendar.MONTH)] + " "
                + now.get(Calendar.YEAR);
    }

    public static String getWidgetHourPart(Calendar now) {
        int h = now.get(Calendar.HOUR_OF_DAY);
        int m = now.get(Calendar.MINUTE);
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        int next = h12 == 12 ? 1 : h12 + 1;
        String word = (m == 45 || m > 30) ? HOUR_WORDS[next] : HOUR_WORDS[h12];
        String extra = (m == 0) ? " تَمَامًا" : "";
        return "السَّاعَةُ " + word + extra;
    }

    public static String getWidgetMinutePart(Calendar now) {
        int m = now.get(Calendar.MINUTE);
        if (m == 0) return "";
        if (m == 15) return "وَالرُّبْعُ";
        if (m == 30) return "وَالنِّصْفُ";
        if (m == 45) return "إِلَّا الرُّبْعُ";
        if (m > 30) {
            int r = 60 - m;
            return "إِلَّا " + minuteWords(r, false);
        }
        return minuteWords(m, true);
    }

    public static String getWidgetShortTime(Calendar now) {
        int h = now.get(Calendar.HOUR_OF_DAY);
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        int m = now.get(Calendar.MINUTE);
        return String.format(Locale.US, "%02d:%02d", h, m);
    }

    public static String getLocationDisplay() {
        TimeZone tz = TimeZone.getDefault();
        String id = tz.getID();
        String[] parts = id.split("/");
        if (parts.length == 0) return "";
        String raw = parts[parts.length - 1];
        String translated = CITY_MAP.get(raw);
        if (translated != null) return translated;
        return raw.replace("_", " ");
    }

    private static final java.util.Map<String, String> CITY_MAP = new java.util.HashMap<>();

    static {
        CITY_MAP.put("New_York", "نْيُويُورْك");
        CITY_MAP.put("Los_Angeles", "لُوسْ أَنْجِلِس");
        CITY_MAP.put("Chicago", "شِيكَاغُو");
        CITY_MAP.put("Toronto", "تُورُونْتُو");
        CITY_MAP.put("London", "لَنْدَن");
        CITY_MAP.put("Paris", "بَارِيس");
        CITY_MAP.put("Berlin", "بِرْلِين");
        CITY_MAP.put("Madrid", "مَدْرِيد");
        CITY_MAP.put("Rome", "رُومَا");
        CITY_MAP.put("Moscow", "مُوسْكُو");
        CITY_MAP.put("Istanbul", "إِسْطَنْبُول");
        CITY_MAP.put("Dubai", "دُبَيّ");
        CITY_MAP.put("Abu_Dhabi", "أَبُو ظَبْي");
        CITY_MAP.put("Riyadh", "الرِّيَاض");
        CITY_MAP.put("Jeddah", "جُدَّة");
        CITY_MAP.put("Mecca", "مَكَّة");
        CITY_MAP.put("Cairo", "الْقَاهِرَة");
        CITY_MAP.put("Alexandria", "الْإِسْكَنْدَرِيَّة");
        CITY_MAP.put("Algiers", "الْجَزَائِر");
        CITY_MAP.put("Tunis", "تُونِس");
        CITY_MAP.put("Baghdad", "بَغْدَاد");
        CITY_MAP.put("Damascus", "دِمَشْق");
        CITY_MAP.put("Beirut", "بَيْرُوت");
        CITY_MAP.put("Amman", "عَمَّان");
        CITY_MAP.put("Jerusalem", "الْقُدْس");
        CITY_MAP.put("Kuwait", "الْكُوَيْت");
        CITY_MAP.put("Doha", "الدَّوْحَة");
        CITY_MAP.put("Manama", "الْمَنَامَة");
        CITY_MAP.put("Muscat", "مَسْقَط");
        CITY_MAP.put("Sanaa", "صَنْعَاء");
        CITY_MAP.put("Tehran", "طِهْرَان");
        CITY_MAP.put("Kolkata", "كَلْكَتَّا");
        CITY_MAP.put("Mumbai", "مُمْبַי");
        CITY_MAP.put("Tokyo", "طُوكْيُو");
        CITY_MAP.put("Seoul", "سُول");
        CITY_MAP.put("Singapore", "سِنْغَافُورَة");
        CITY_MAP.put("Sydney", "سِيدْنِي");
        CITY_MAP.put("Shanghai", "شَنْغَهَاي");
        CITY_MAP.put("Beijing", "بِكِين");
        CITY_MAP.put("Hong_Kong", "هُونْغ كُونْغ");
        CITY_MAP.put("Kuala_Lumpur", "كُوَالَا لُمْبُور");
        CITY_MAP.put("Bangkok", "بَانْكُوك");
        CITY_MAP.put("Islamabad", "إِسْلَامَآبَاد");
        CITY_MAP.put("Karachi", "كَرَاتْشِي");
        CITY_MAP.put("Lahore", "لَاهُور");
        CITY_MAP.put("Dhaka", "دَكَّا");
        CITY_MAP.put("Kabul", "كَابُل");
        CITY_MAP.put("Ankara", "أَنْقَرَة");
        CITY_MAP.put("Athens", "أَثِينَا");
        CITY_MAP.put("Stockholm", "سْتُوكْهُولْم");
        CITY_MAP.put("Oslo", "أُوسْلُو");
        CITY_MAP.put("Helsinki", "هَلْسِنْكِي");
        CITY_MAP.put("Dublin", "دُوبْلِن");
        CITY_MAP.put("Brussels", "بْرُوكْسِيل");
        CITY_MAP.put("Vienna", "فِينَا");
        CITY_MAP.put("Zurich", "زُورِيخ");
        CITY_MAP.put("Geneva", "جِنِيف");
        CITY_MAP.put("Prague", "بْرَاغ");
        CITY_MAP.put("Warsaw", "وَارْسُو");
        CITY_MAP.put("Budapest", "بُودَابِسْت");
        CITY_MAP.put("Bucharest", "بُوكَارِسْت");
        CITY_MAP.put("Sofia", "صُوفِيَا");
        CITY_MAP.put("Belgrade", "بِلْغْرَاد");
        CITY_MAP.put("Lisbon", "لِشْبُونَة");
        CITY_MAP.put("Mexico_City", "مَكْسِيكُو");
        CITY_MAP.put("Buenos_Aires", "بُوَيْنِس آيِرِس");
        CITY_MAP.put("Santiago", "سَانْتِيَاغُو");
        CITY_MAP.put("Brasilia", "بْرَازِيلِيَا");
        CITY_MAP.put("Nairobi", "نَيْرُوبِي");
        CITY_MAP.put("Lagos", "لَاغُوس");
        CITY_MAP.put("Cape_Town", "كِيب تاون");
        CITY_MAP.put("Casablanca", "الدَّار الْبَيْضَاء");
        CITY_MAP.put("Johannesburg", "جُوهَانْسْبُرْغ");
        CITY_MAP.put("Kathmandu", "كَاتْمَانْدُو");
    }
}
