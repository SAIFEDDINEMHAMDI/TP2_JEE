package com.example.swift_mx_mt.models.param;

import jakarta.persistence.*;

@Entity
@Table(name = "Sc_mapping") // Table name as specified
public class Sc_mapping {

    @Id // Primary Key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrementing ID
    @Column(name = "ID") // Column name for the ID attribute
    private Long id; // Assuming ID is a Long, adjust if it's String or Integer

    @Column(name = "ORDRE") // Column for ORDRE
    private Integer ordre; // Assuming ORDRE is an Integer

    @Column(name = "MSG_TYPE") // Column for MSG_TYPE, assuming a max length
    private String msgType;

    @Column(name = "TAG") // Column for TAG, assuming a max length
    private String tag;

    @Column(name = "PATH") // Column for PATH, assuming a max length for file paths or XPaths
    private String path;

    @Column(name = "ATTRIBUT") // Column for ATTRIBUT, assuming a max length
    private String attribut;

    @Column(name = "FUNCTION") // Column for FUNCTION, assuming a max length
    private String function;

    @Column(name = "SENS") // Column for SENS (e.g., "MX_TO_MT", "MT_TO_MX"), assuming a max length
    private String sens;

    // You might want to add constructors, equals(), and hashCode() methods
    // for better object management, but Lombok handles basic getters/setters.


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getOrdre() {
        return ordre;
    }

    public void setOrdre(Integer ordre) {
        this.ordre = ordre;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getAttribut() {
        return attribut;
    }

    public void setAttribut(String attribut) {
        this.attribut = attribut;
    }

    public String getFunction() {
        return function;
    }

    public void setFunction(String function) {
        this.function = function;
    }

    public String getSens() {
        return sens;
    }

    public void setSens(String sens) {
        this.sens = sens;
    }
}
