package com.example.swift_mx_mt.models.mx;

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

@Entity
@Table(name = "SC_MX_DETAILS")
public class Sc_Mx_Details {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_id")
    private Long fileId;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "element_name")
    private String elementName;

    @Lob
    @Column(name = "element_value")
    private String elementValue;  // Hibernate gère le type CLOB automatiquement

    @Column(name = "order_index")
    private int orderIndex;

    private int depth;

    public Sc_Mx_Details() {
    }

    public Sc_Mx_Details(Long id, Long fileId, Long parentId, String elementName, String elementValue, int orderIndex, int depth) {
        this.id = id;
        this.fileId = fileId;
        this.parentId = parentId;
        this.elementName = elementName;
        this.elementValue = elementValue;
        this.orderIndex = orderIndex;
        this.depth = depth;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getElementName() {
        return elementName;
    }

    public void setElementName(String elementName) {
        this.elementName = elementName;
    }

    public String getElementValue() {
        return elementValue;
    }

    public void setElementValue(String elementValue) {
        this.elementValue = elementValue;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    @Override
    public String toString() {
        return "Sc_Mx_Details{" +
                "id=" + id +
                ", fileId=" + fileId +
                ", parentId=" + parentId +
                ", elementName='" + elementName + '\'' +
                ", elementValue='" + elementValue + '\'' +
                ", orderIndex=" + orderIndex +
                ", depth=" + depth +
                '}';
    }
}
