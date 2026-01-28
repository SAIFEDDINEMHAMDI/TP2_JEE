package com.example.swift_mx_mt.Object;

//src/main/java/com/mycompany/model/InstructionForCreditorAgent2_1.java

import java.util.Objects;
import java.util.Optional;

/**
* InstructionForCreditorAgent2__1
* <p>
* Further information related to the processing of the payment instruction that may need to be acted upon by the creditor's agent.
* The instruction may relate to a level of service, or may be an instruction that has to be executed by the creditor's agent,
* or may be information required by the creditor's agent.
*/
public class InstructionForCreditorAgent2 { // Renamed from __1 to _1 for Java class naming convention

 private String cd;
 private String instrInf; // Represents CBPR_RestrictedFINXMax140Text

 public InstructionForCreditorAgent2() {
     // Default constructor
 }

 /**
  * Constructs a new InstructionForCreditorAgent2_1 object.
  *
  * @param cd       Coded information related to the processing of the payment instruction.
  * @param instrInf Further information complementing the coded instruction.
  */
 public InstructionForCreditorAgent2(String cd, String instrInf) {
     this.cd = cd;
     this.instrInf = instrInf;
 }

 /**
  * Gets the coded information related to the processing of the payment instruction.
  *
  * @return The code.
  */
 public String getCd() {
     return cd;
 }

 /**
  * Sets the coded information related to the processing of the payment instruction.
  *
  * @param cd The code to set.
  */
 public void setCd(String cd) {
     this.cd = cd;
 }

 /**
  * Gets the further information complementing the coded instruction.
  *
  * @return The instruction information.
  */
 public String getInstrInf() {
     return instrInf;
 }

 /**
  * Sets the further information complementing the coded instruction.
  * This field is restricted to 140 characters.
  *
  * @param instrInf The instruction information to set.
  */
 public void setInstrInf(String instrInf) {
     // Optional: Add validation for max length if desired, though XML schema handles this.
     // if (instrInf != null && instrInf.length() > 140) {
     //     throw new IllegalArgumentException("InstrInf exceeds maximum length of 140 characters.");
     // }
     this.instrInf = instrInf;
 }

 @Override
 public boolean equals(Object o) {
     if (this == o) return true;
     if (o == null || getClass() != o.getClass()) return false;
     InstructionForCreditorAgent2 that = (InstructionForCreditorAgent2) o;
     return cd == that.cd &&
            Objects.equals(instrInf, that.instrInf);
 }

 @Override
 public int hashCode() {
     return Objects.hash(cd, instrInf);
 }

 @Override
 public String toString() {
     return "InstructionForCreditorAgent2_1{" +
            "cd=" + cd +
            ", instrInf='" + instrInf + '\'' +
            '}';
 }
}
