package com.example.swifv2.models.param;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter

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

    public ScParamGlobal() {
    }

    public ScParamGlobal(Long id, String elementName, String elementValue) {
        this.id = id;
        this.elementName = elementName;
        this.elementValue = elementValue;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
