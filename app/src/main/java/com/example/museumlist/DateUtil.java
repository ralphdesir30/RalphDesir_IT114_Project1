package com.example.museumlist;

import java.util.Calendar;
import java.util.TimeZone;

public class DateUtil {
    public static int get_current_year() {
        Calendar cal = Calendar.getInstance(TimeZone.getDefault());
        return cal.get(Calendar.YEAR);
    }
}
