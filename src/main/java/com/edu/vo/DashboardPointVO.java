package com.edu.vo;

public class DashboardPointVO {
    private String label;
    private long value;
    private int percent;

    public DashboardPointVO() {
    }

    public DashboardPointVO(String label, long value, int percent) {
        this.label = label;
        this.value = value;
        this.percent = percent;
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public long getValue() { return value; }
    public void setValue(long value) { this.value = value; }
    public int getPercent() { return percent; }
    public void setPercent(int percent) { this.percent = percent; }
}
