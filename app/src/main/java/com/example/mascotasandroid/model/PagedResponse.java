package com.example.mascotasandroid.model;

import java.util.List;

public class PagedResponse<T> {
    private List<T> items;
    private int page;
    private int pageSize;
    private int total;
    private int totalPages;

    public List<T> getItems() { return items; }
    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }
    public int getTotal() { return total; }
    public int getTotalPages() { return totalPages; }
}
