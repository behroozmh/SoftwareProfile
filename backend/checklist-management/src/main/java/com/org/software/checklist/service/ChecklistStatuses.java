package com.org.software.checklist.service;

import java.util.Set;

public final class ChecklistStatuses {

    public static final String NOT_STARTED = "تکمیل نشده";
    public static final String IN_PROGRESS = "در حال تکمیل";
    public static final String COMPLETED = "تکمیل شده";
    public static final String NEEDS_REVISION = "نیازمند اصلاح";
    public static final String APPROVED = "تأیید شده";
    public static final String IRRELEVANT = "نامرتبط";

    public static final Set<String> ALLOWED = Set.of(
            NOT_STARTED, IN_PROGRESS, COMPLETED, NEEDS_REVISION, APPROVED, IRRELEVANT);

    public static final Set<String> DONE_STATUSES = Set.of(COMPLETED, APPROVED, IRRELEVANT);

    private ChecklistStatuses() {
    }
}
