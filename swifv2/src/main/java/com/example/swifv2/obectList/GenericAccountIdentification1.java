package com.example.swifv2.obectList;
public class GenericAccountIdentification1 {
    private String id; // Max length: 34
    private AccountSchemeName1Choice schmeNm;
    private String issr; // Max length: 34

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public AccountSchemeName1Choice getSchmeNm() {
        return schmeNm;
    }

    public void setSchmeNm(AccountSchemeName1Choice schmeNm) {
        this.schmeNm = schmeNm;
    }

    public String getIssr() {
        return issr;
    }

    public void setIssr(String issr) {
        this.issr = issr;
    }
}
