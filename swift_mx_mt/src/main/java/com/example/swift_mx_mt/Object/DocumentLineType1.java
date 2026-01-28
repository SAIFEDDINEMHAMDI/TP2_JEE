package com.example.swift_mx_mt.Object;

public class DocumentLineType1 {

    private DocumentLineType1Choice Cd;
    private DocumentLineType1Choice Prtry;
    private String issr;

    public DocumentLineType1() {
    }

    public DocumentLineType1(DocumentLineType1Choice Cd,DocumentLineType1Choice Prtry, String issr) {
        this.Cd = Cd;
        this.Prtry = Prtry;

        this.issr = issr;
    }

 

    public String getIssr() {
        return issr;
    }

    public void setIssr(String issr) {
        this.issr = issr;
    }

	public DocumentLineType1Choice getCd() {
		return Cd;
	}

	public void setCd(DocumentLineType1Choice cd) {
		Cd = cd;
	}

	public DocumentLineType1Choice getPrtry() {
		return Prtry;
	}

	public void setPrtry(DocumentLineType1Choice prtry) {
		Prtry = prtry;
	}

	@Override
	public String toString() {
		return "DocumentLineType1 [Cd=" + Cd + ", Prtry=" + Prtry + ", issr=" + issr + "]";
	}

  
}
