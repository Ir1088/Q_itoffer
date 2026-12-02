package com.edu.vo;

import java.util.ArrayList;
import java.util.List;

public class JobMatchResultVO {
    private int score;
    private List<String> matched = new ArrayList<>();
    private List<String> missing = new ArrayList<>();
    private List<String> unmatched = new ArrayList<>();

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public List<String> getMatched() { return matched; }
    public void setMatched(List<String> matched) { this.matched = matched; }
    public List<String> getMissing() { return missing; }
    public void setMissing(List<String> missing) { this.missing = missing; }
    public List<String> getUnmatched() { return unmatched; }
    public void setUnmatched(List<String> unmatched) { this.unmatched = unmatched; }
    public String getMatchedText() { return join(matched); }
    public String getMissingText() { return join(missing); }
    public String getUnmatchedText() { return join(unmatched); }

    private String join(List<String> values) {
        return values == null || values.isEmpty() ? "暂无" : String.join("、", values);
    }
}
