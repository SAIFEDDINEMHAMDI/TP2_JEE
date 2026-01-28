package com.example.swift_mx_mt.Object;

public class CashAccount38 {
    public CashAccount38() {
		super();
	}

	public CashAccount38(CashAccountType2Choice tp, String ccy, String nm, ProxyAccountIdentification1 prxy,
			AccountIdentification4Choice id) {
		super();
		this.tp = tp;
		this.ccy = ccy;
		this.nm = nm;
		this.prxy = prxy;
		this.id = id;
	}



	public CashAccountType2Choice tp;
	public String ccy;
	public String nm;
    public ProxyAccountIdentification1 prxy;
    public AccountIdentification4Choice id;

    public CashAccountType2Choice getTp() {
        return tp;
    }

    public void setTp(CashAccountType2Choice tp) {
        this.tp = tp;
    }

    public String getCcy() {
        return ccy;
    }

    public void setCcy(String ccy) {
        this.ccy = ccy;
    }

    public String getNm() {
        return nm;
    }

    public void setNm(String nm) {
        this.nm = nm;
    }

    public ProxyAccountIdentification1 getPrxy() {
        return prxy;
    }

    public void setPrxy(ProxyAccountIdentification1 prxy) {
        this.prxy = prxy;
    }

    public AccountIdentification4Choice getId() {
        return id;
    }

    public void setId(AccountIdentification4Choice id) {
        this.id = id;
    }

    	
    

    
    
}
