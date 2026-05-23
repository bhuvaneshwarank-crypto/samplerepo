package com.mtl.dto;

public class ColumnPair {
    private String header;
    private String value;

    public ColumnPair(String header, String value) {
        this.header = header;
        this.value = value;
    }
    // Getters
    public String getHeader() { return header; }
    public String getValue() { return value; }
}
