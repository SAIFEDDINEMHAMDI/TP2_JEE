package com.example.swifv2.obectList;
public class PartyIdentification135 {
        private String nm;         // Max length: 140
        private PostalAddress24 pstlAdr;
        private Party38Choice id;
        private String ctryOfRes;  // Max length: 2

    public PartyIdentification135() {
    }

    public PartyIdentification135(String nm, PostalAddress24 pstlAdr, Party38Choice id, String ctryOfRes) {
        this.nm = nm;
        this.pstlAdr = pstlAdr;
        this.id = id;
        this.ctryOfRes = ctryOfRes;
    }

    public String getNm() {
            return nm;
        }

        public void setNm(String nm) {
            this.nm = nm;
        }

        public PostalAddress24 getPstlAdr() {
            return pstlAdr;
        }

        public void setPstlAdr(PostalAddress24 pstlAdr) {
            this.pstlAdr = pstlAdr;
        }

        public Party38Choice getId() {
            return id;
        }

        public void setId(Party38Choice id) {
            this.id = id;
        }

        public String getCtryOfRes() {
            return ctryOfRes;
        }

        public void setCtryOfRes(String ctryOfRes) {
            this.ctryOfRes = ctryOfRes;
        }
    }

