package com.example.swift_mx_mt.helper.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "ExternalOrganisationIdentification1Code")
public class ExternalOrganisationIdentification1Code {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    private String CodeValue;
    private String CodeName;

    public ExternalOrganisationIdentification1Code() {
    }

    public ExternalOrganisationIdentification1Code(Long id, String codeValue, String codeName) {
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
