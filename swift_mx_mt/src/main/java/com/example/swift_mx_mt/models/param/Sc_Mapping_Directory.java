package com.example.swift_mx_mt.models.param;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name="Sc_Mapping_Directory")
public class Sc_Mapping_Directory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="REP_IN")
    private String repIn;


    @Column(name="REP_OUT")
    private String repOut;

    public Sc_Mapping_Directory() {
    }

    public Sc_Mapping_Directory(Long id, String repIn, String repOut) {
        this.id = id;
        this.repIn = repIn;
        this.repOut = repOut;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRepIn() {
        return repIn;
    }

    public void setRepIn(String repIn) {
        this.repIn = repIn;
    }

    public String getRepOut() {
        return repOut;
    }

    public void setRepOut(String repOut) {
        this.repOut = repOut;
    }

    @Override
    public String toString() {
        return "Sc_Mapping_Directory{" +
                "id=" + id +
                ", repIn='" + repIn + '\'' +
                ", repOut='" + repOut + '\'' +
                '}';
    }
}
