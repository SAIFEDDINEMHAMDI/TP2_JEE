package com.example.swift_mx_mt.models.mt;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name="SC_MT_DETAILS")
public class Sc_Mt_Details {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_id")
    private Long fileId;


    @Column(name = "element_name")
    private String elementName;

    @Lob
    @Column(name = "element_value")
    private String elementValue;  // Hibernate gère le type CLOB automatiquement

    @Column(name = "order_tag")
    private int orderTag;
}
