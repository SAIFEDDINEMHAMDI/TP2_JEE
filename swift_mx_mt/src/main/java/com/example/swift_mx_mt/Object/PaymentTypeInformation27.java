package com.example.swift_mx_mt.Object;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentTypeInformation27 {
    private String InstrPrty;
    private ClearingChannel2Code ClrChanl;
    private ServiceLevel8Choice SvcLvl;
    private LocalInstrument2Choice LclInstrm;
    private String SeqTp;
    private CategoryPurpose1Choice CtgyPurp;
}
