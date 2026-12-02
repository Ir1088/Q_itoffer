package com.edu.vo;

import java.util.ArrayList;
import java.util.List;

public class TalentPoolPageVO {
    private List<TalentCandidateCardVO> records = new ArrayList<>();
    private long total;
    private int page;
    private int size;
    private int pages;

    public List<TalentCandidateCardVO> getRecords() { return records; }
    public void setRecords(List<TalentCandidateCardVO> records) { this.records = records; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public int getPages() { return pages; }
    public void setPages(int pages) { this.pages = pages; }
}
