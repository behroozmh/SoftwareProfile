package com.org.software.software.service;

import java.util.Set;

public final class LifecycleStatuses {

    public static final Set<String> ALLOWED = Set.of(
            "پیشنهادی",
            "در حال تحلیل",
            "در حال طراحی",
            "در حال توسعه",
            "آماده بهره‌برداری",
            "عملیاتی",
            "در حال نگهداری",
            "در حال بازطراحی",
            "متوقف‌شده",
            "بازنشسته"
    );

    private LifecycleStatuses() {
    }
}
