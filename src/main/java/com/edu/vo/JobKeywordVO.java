package com.edu.vo;

public class JobKeywordVO {
    private String keyword;
    private int count;
    private double weight;
    private int percent;

    public JobKeywordVO() {
    }

    public JobKeywordVO(String keyword, int count, double weight, int percent) {
        this.keyword = keyword;
        this.count = count;
        this.weight = weight;
        this.percent = percent;
    }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public int getPercent() { return percent; }
    public void setPercent(int percent) { this.percent = percent; }
}
