package com.example.swifv2.models.param;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "SC_MAPPING_MT_TO_MX")
public class ScMappingMtToMx {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "mt_type")
	private String mtType;

	@Column(name = "mt_tag")
	private String mtTag;
	
	@Column(name = "mt_attribut")
	private String attribut;

	@Column(name = "mx_type")
	private String mxType;

	@Column(name = "mx_path")
	private String mxPath;

	@Column(name = "conv_func")
	private String convFunc;
	
	@Column(name = "niveau")
	private String niveau;

	public ScMappingMtToMx() {
	}

	public ScMappingMtToMx(Long id, String mtType, String mtTag, String attribut, String mxType, String mxPath, String convFunc, String niveau) {
		this.id = id;
		this.mtType = mtType;
		this.mtTag = mtTag;
		this.attribut = attribut;
		this.mxType = mxType;
		this.mxPath = mxPath;
		this.convFunc = convFunc;
		this.niveau = niveau;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getMtType() {
		return mtType;
	}

	public void setMtType(String mtType) {
		this.mtType = mtType;
	}

	public String getMtTag() {
		return mtTag;
	}

	public void setMtTag(String mtTag) {
		this.mtTag = mtTag;
	}

	public String getAttribut() {
		return attribut;
	}

	public void setAttribut(String attribut) {
		this.attribut = attribut;
	}

	public String getMxType() {
		return mxType;
	}

	public void setMxType(String mxType) {
		this.mxType = mxType;
	}

	public String getMxPath() {
		return mxPath;
	}

	public void setMxPath(String mxPath) {
		this.mxPath = mxPath;
	}

	public String getConvFunc() {
		return convFunc;
	}

	public void setConvFunc(String convFunc) {
		this.convFunc = convFunc;
	}

	public String getNiveau() {
		return niveau;
	}

	public void setNiveau(String niveau) {
		this.niveau = niveau;
	}
}
