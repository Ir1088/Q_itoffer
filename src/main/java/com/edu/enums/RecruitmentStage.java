package com.edu.enums;

import java.util.Arrays;

public enum RecruitmentStage {
    APPLIED("已投递", 0),
    SCREENING("筛选中", 1),
    WRITTEN_TEST("笔试", 2),
    INTERVIEW_PENDING("待面试", 3),
    INTERVIEWING("面试中", 4),
    OFFERED("已发 Offer", 5),
    HIRED("已录用", 6),
    CANDIDATE_DECLINED("候选人放弃", 7),
    COMPANY_REJECTED("企业拒绝", 7);

    private final String label;
    private final int order;

    RecruitmentStage(String label, int order) {
        this.label = label;
        this.order = order;
    }

    public String getCode() {
        return name();
    }

    public String getLabel() {
        return label;
    }

    public int getOrder() {
        return order;
    }

    public boolean isTerminal() {
        return this == HIRED || this == CANDIDATE_DECLINED || this == COMPANY_REJECTED;
    }

    public static RecruitmentStage fromCode(String code) {
        if (code == null || code.isBlank()) {
            return APPLIED;
        }
        return Arrays.stream(values())
                .filter(stage -> stage.name().equalsIgnoreCase(code.trim()))
                .findFirst()
                .orElse(APPLIED);
    }

    public static RecruitmentStage fromLegacyState(Integer state) {
        if (state == null) {
            return APPLIED;
        }
        return switch (state) {
            case 1 -> SCREENING;
            case 2 -> OFFERED;
            case 3 -> COMPANY_REJECTED;
            default -> APPLIED;
        };
    }

    public int toLegacyState() {
        return switch (this) {
            case SCREENING, WRITTEN_TEST, INTERVIEW_PENDING, INTERVIEWING -> 1;
            case OFFERED, HIRED -> 2;
            case CANDIDATE_DECLINED, COMPANY_REJECTED -> 3;
            default -> 0;
        };
    }
}
