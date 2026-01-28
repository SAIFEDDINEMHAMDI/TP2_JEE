package com.example.swift_mx_mt.Object;

public class BranchData3 {
    private String Id ;

    public BranchData3(String id) {
        Id = id;
    }

    public String getId() {
        return Id;
    }

    public void setId(String id) {
        Id = id;
    }

    @Override
    public String toString() {
        return "BranchData3{" +
                "Id='" + Id + '\'' +
                '}';
    }
}
