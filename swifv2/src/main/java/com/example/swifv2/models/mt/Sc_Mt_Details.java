package com.example.swifv2.models.mt;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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


    public Sc_Mt_Details() {
    }

    public Sc_Mt_Details(Long id, Long fileId, String elementName, String elementValue, int orderTag) {
        this.id = id;
        this.fileId = fileId;
        this.elementName = elementName;
        this.elementValue = elementValue;
        this.orderTag = orderTag;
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

    public int getOrderTag() {
        return orderTag;
    }

    public void setOrderTag(int orderTag) {
        this.orderTag = orderTag;
    }
}
