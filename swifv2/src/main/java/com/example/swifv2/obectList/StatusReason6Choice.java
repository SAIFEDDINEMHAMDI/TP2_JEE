package com.example.swifv2.obectList;
import java.util.regex.Pattern;

    public class StatusReason6Choice {

        private String cd; // Correspond à <Cd>

        private String prtry; // Correspond à <Prtry>

        private static final int PRTRY_MIN_LENGTH = 1;

        private static final int PRTRY_MAX_LENGTH = 35;

        private static final Pattern ALLOWED_PATTERN = Pattern.compile("[0-9a-zA-Z/\\-\\?:\\(\\)\\.,'\\+ ]+");

        public String getCd() {

            return cd;

        }

        public void setCd(String cd) {

            this.cd = cd;

            this.prtry = null; // reset l'autre champ car c’est un <xs:choice>

        }

        public String getPrtry() {

            return prtry;

        }

        public void setPrtry(String prtry) {

            if (prtry == null || prtry.length() < PRTRY_MIN_LENGTH || prtry.length() > PRTRY_MAX_LENGTH) {

                throw new IllegalArgumentException("Prtry must be between 1 and 35 characters.");

            }

            if (!ALLOWED_PATTERN.matcher(prtry).matches()) {

                throw new IllegalArgumentException("Prtry contains invalid characters. Allowed: 0-9 a-z A-Z / - ? : ( ) . , ‘ + and space.");

            }

            this.prtry = prtry;

            this.cd = null; // reset l'autre champ car c’est un <xs:choice>

        }

        @Override

        public String toString() {

            if (cd != null) {

                return "Cd: " + cd;

            } else if (prtry != null) {

                return "Prtry: " + prtry;

            } else {

                return "No value set";

            }

        }

    }

