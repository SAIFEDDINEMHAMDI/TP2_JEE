package com.example.swift_mx_mt.helper.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "ExternalPersonIdentification1Code")
public class ExternalPersonIdentification1Code {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    @Column(name = "Code_Value")
    private String CodeValue;
    @Column(name = "Code_Name")
    private String CodeName;

    public ExternalPersonIdentification1Code() {
    }

    public ExternalPersonIdentification1Code(Long id, String codeValue, String codeName) {
        Id = id;
        CodeValue = codeValue;
        CodeName = codeName;
    }

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

    public String getCodeValue() {
        return CodeValue;
    }

    public void setCodeValue(String codeValue) {
        CodeValue = codeValue;
    }

    public String getCodeName() {
        return CodeName;
    }

    public void setCodeName(String codeName) {
        CodeName = codeName;
    }
}
