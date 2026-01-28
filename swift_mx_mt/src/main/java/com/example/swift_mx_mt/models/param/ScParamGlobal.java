package com.example.swift_mx_mt.models.param;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sc_param_global")
public class ScParamGlobal {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "element_name")
    private String elementName;

    @Column(name = "element_value")
    private String elementValue;

    // Getters & Setters
    public Long getId() { return id; }

    public String getElementName() {
        return elementName;
    }


    public String getElementValue() {
        return elementValue;
    }
}
