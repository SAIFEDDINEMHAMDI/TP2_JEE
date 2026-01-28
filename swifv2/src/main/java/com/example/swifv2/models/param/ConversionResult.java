package com.example.swifv2.models.param;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class ConversionResult {
	
	private String path;
    private String value;
    private String niveau;
    
    @Override
    public String toString() {
        return "ConversionResult{" +
                "path='" + path + '\'' +
                ", value='" + value + '\'' +
                ", niveau='" + niveau + '\'' +
                '}';
    }

    public ConversionResult() {
    }

    public ConversionResult(String path, String value, String niveau) {
        this.path = path;
        this.value = value;
        this.niveau = niveau;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
}
