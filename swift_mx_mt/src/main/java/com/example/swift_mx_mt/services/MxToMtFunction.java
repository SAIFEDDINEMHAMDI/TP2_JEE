package com.example.swift_mx_mt.services;


import com.example.swift_mx_mt.Object.*;
import com.example.swift_mx_mt.models.conv.CurrencyAmountObject;
import com.example.swift_mx_mt.models.param.Sc_mapping;
import com.example.swift_mx_mt.repository.param.Sc_mappingRepositry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static com.example.swift_mx_mt.conv_func.convertionFunction.*;

@Component
public class MxToMtFunction {
	private static final String MTFixedCode = "/XT99/";
	private static final String UETRCodeWord = "/UETR/";
	private static final Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory
			.getLogger(ConversionMxToMt.class);
	private static final String String = null;

	private static final int MAX_CHAR_PER_LINE = 35;



	public String getValueByPath(List<String> pathsAndValues, String targetPath) {
		for (String entry : pathsAndValues) {
			String[] parts = entry.split(" valeur : ", 2);
			if (parts.length == 2) {
				String fullElementPath = parts[0].trim();
				String value = parts[1].trim();

				if (fullElementPath.equals(targetPath)) {
					return value;
				}
			}
		}
		return null;
	}

	public List<String> getValueByPath2(List<String> pathsAndValues, String targetPath) {
		List<String> values = new ArrayList<>();

		for (String entry : pathsAndValues) {
			String[] parts = entry.split(" valeur : ", 2);
			if (parts.length == 2) {
				String fullElementPath = parts[0].trim();
				String value = parts[1].trim();

				if (fullElementPath.equals(targetPath)) {
					values.add(value);
				}
			}
		}

		return values.isEmpty() ? null : values;
	}



	private String[] concatenateMtNameAndAddress(String[] mtNameAndAddressTable) {
		List<String> resultList = new ArrayList<>();
		for (String line : mtNameAndAddressTable) {
			if (line != null && !line.trim().isEmpty()) {
				resultList.add(line.trim());
			}
		}
		return resultList.toArray(new String[0]);
	}



	private String[] fillMtNameAndAddress(String[] mtNameAndAddressTable, String mxNumber1, String mxNumber2,
										  String mxNumber3, int numberRemainingLines) {
		// Logic to determine how to fill MTNameAndAddressTable based on previous logic
		// Implementation for Cases 1 and 2 as per the original pseudo-code
		return mtNameAndAddressTable;
	}


	public String convert_53a_Pacs_004_001_09(List<String> list12) {
		String SttlmMtd = getValueByPath(list12, "Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmMtd");
		String AccountOthr = getValueByPath(list12, "Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/Id");
		String AccountIban = getValueByPath(list12, "Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/IBAN");
		String schmeNmCd = getValueByPath(list12, "Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/SchmeNm/Cd");

		CashAccount38 cash = null;
		if (AccountIban != null || AccountOthr != null || schmeNmCd != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			account.setIban(AccountIban);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthr);
			AccountSchemeName1Choice scheme = null;
			if (schmeNmCd != null) {
				scheme = new AccountSchemeName1Choice();
				scheme.setCd(schmeNmCd);
				generic.setSchmeNm(scheme);
			}
			account.setOthr(generic);
			cash.setId(account);
		}

		return MX_To_MTSettlementAccount(SttlmMtd, cash);
	}

	public String convert_53a_Pacs_009_001_08(List<String> list12) {
		String SttlmMtd = getValueByPath(list12, "Envelope/Document/FICdtTrf/GrpHdr/SttlmInf/SttlmMtd");
		String AccountIban = getValueByPath(list12, "Envelope/Document/FICdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/IBAN");
		String AccountOthr = getValueByPath(list12, "Envelope/Document/FICdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/Id");
		String schmeNmCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/SchmeNm/Cd");
		List<String> InstrInf = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/InstrForNxtAgt/InstrInf");
		String BICFIFrom = getValueByPath(list12, "Envelope/AppHdr/Fr/FIId/FinInstnId/BICFI");
		String BICFITo = getValueByPath(list12, "Envelope/AppHdr/To/FIId/FinInstnId/BICFI");

		String BICFI = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/BICFI");
		String name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgtAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgtAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgtAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtTrfTxInf/PmtTpInf/ClrChanl");

		String townName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/TwnNm");

		String Ctry = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Ctry");


		String postCode = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/SubDept");

		String ClrSysMmbId = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/ClrSysMmbId/MmbId");
		String ClrSysCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");

		List<InstructionForNextAgent1> list = null;
		if (InstrInf != null)
			list = new ArrayList<>();
		for (int i = 0; InstrInf != null && i < InstrInf.size(); i++) {
			InstructionForNextAgent1 next = new InstructionForNextAgent1();
			next.setInstrInf(InstrInf.get(i));
			list.add(next);
		}

		CashAccount38 cash = null;
		if (AccountIban != null || AccountOthr != null || schmeNmCd != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			account.setIban(AccountIban);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthr);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCd);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}


		if (AccountIban != null || AccountOthr != null || schmeNmCd != null) {
			String MT53BIC = "";
			if (list != null && (SttlmMtd.equals("INGA") || SttlmMtd.equals("INDA"))) {
				MT53BIC = MX_To_MT53A(list);
			}
			String ans = "";
			if (!MT53BIC.isEmpty()) {
				ans += MT53BIC;
				return ans + "\n" + MX_To_MTSettlementAccount(SttlmMtd, cash);
			} else {
				return MX_To_MTSettlementAccount(SttlmMtd, cash);
			}
		} else {
			String MT53BIC = "";
			if (SttlmMtd.equals("INGA") || SttlmMtd.equals("INDA")) {
				if (list != null) {
					MT53BIC = MX_To_MT53A(list);
				}
				if (!MT53BIC.isEmpty() && (MT53BIC.substring(0, 6).equals(BICFIFrom.substring(0, 6)) || MT53BIC.substring(0, 6).equals(BICFITo.substring(0, 6)))) {
					return MT53BIC;
				}
			}
		}
		FinancialInstitutionIdentification18 fin = new FinancialInstitutionIdentification18();
		fin.setNm(name);
		fin.setBICFI(BICFI);
		PostalAddress24 pstl = new PostalAddress24();
		pstl.setAdrLine(AddressLine);
		pstl.setTwnNm(townName);
		pstl.setDept(department);
		pstl.setFlr(floor);
		pstl.setBldgNb(buildingNumber);
		pstl.setBldgNm(buildingName);
		pstl.setStrtNm(streetName);
		pstl.setCtrySubDvsn(countrySubDivision);
		pstl.setDstrctNm(districtName);
		pstl.setPstBx(postBox);
		pstl.setPstCd(postCode);
		pstl.setRoom(room);
		pstl.setSubDept(subDepartment);
		pstl.setTwnLctnNm(townLocationName);
		pstl.setCtry(Ctry);
		fin.setPstlAdr(pstl);
		ClearingSystemMemberIdentification2 clrSystem = null;
		if (ClrSysMmbId != null || ClrSysCd != null) {
			clrSystem = new ClearingSystemMemberIdentification2();
			clrSystem.setMmbId(ClrSysMmbId);
			if (ClrSysCd != null)
				clrSystem.setClrSysId(new ClearingSystemIdentification2Choice(ClrSysCd, null));
			fin.setClrSysMmbId(clrSystem);
		}
		cash = null;
		if (schmeNmCdAcct != null || AccountIbanAcct != null || AccountOthrAcct != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			scheme.setCd(schmeNmCdAcct);
			account.setIban(AccountIbanAcct);
			generic.setId(AccountOthrAcct);
			cash.setId(account);
		}
		BranchAndFinancialInstitutionIdentification6 msg = new BranchAndFinancialInstitutionIdentification6();
		msg.setFinInstnId(fin);
		ClearingChannel2Code clr = new ClearingChannel2Code();
		clr.setClrChanl(clrChannel);
		FinancialInstitutionIdentification18 pathOut = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(clr, cash, msg, true, false, false, pathOut);
	}


	public String convert_53a_Pacs_008_001_08(List<String> list12) {
		String SttlmMtd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmMtd");
		String AccountIban = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/IBAN");
		String AccountOthr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/Id");
		String schmeNmCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/SchmeNm/Cd");
		List<String> InstrInf = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForNxtAgt/InstrInf");
		String BICFI = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/BICFI");
		String name = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgtAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgtAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgtAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");
		String BICFIFrom = getValueByPath(list12, "Envelope/AppHdr/Fr/FIId/FinInstnId/BICFI");
		String BICFITo = getValueByPath(list12, "Envelope/AppHdr/To/FIId/FinInstnId/BICFI");

		String townName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/TwnNm");

		String Ctry = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Ctry");


		String postCode = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/SubDept");

		String ClrSysMmbId = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/ClrSysMmbId/MmbId");
		String ClrSysCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");

		List<InstructionForNextAgent1> list = null;
		if (InstrInf != null)
			list = new ArrayList<>();
		for (int i = 0; InstrInf != null && i < InstrInf.size(); i++) {
			InstructionForNextAgent1 next = new InstructionForNextAgent1();
			next.setInstrInf(InstrInf.get(i));
			list.add(next);
		}

		CashAccount38 cash = null;
		if (AccountIban != null || AccountOthr != null || schmeNmCd != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			account.setIban(AccountIban);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthr);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCd);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}


		if (AccountIban != null || AccountOthr != null || schmeNmCd != null ) {
			String MT53BIC = "";
			if (list != null && (SttlmMtd.equals("INGA") || SttlmMtd.equals("INDA"))) {
				MT53BIC = MX_To_MT53A(list);
			}
			String ans = "";
			if (!MT53BIC.isEmpty()) {
				ans += MT53BIC;
				return ans + "\n" + MX_To_MTSettlementAccount(SttlmMtd, cash);
			} else {
				return MX_To_MTSettlementAccount(SttlmMtd, cash);
			}
		} else {
			String MT53BIC = "";
			if (SttlmMtd.equals("INGA") || SttlmMtd.equals("INDA")) {
				if (list != null) {
					MT53BIC = MX_To_MT53A(list);
				}
				if (!MT53BIC.isEmpty() && (MT53BIC.substring(0, 6).equals(BICFIFrom.substring(0, 6)) || MT53BIC.substring(0, 6).equals(BICFITo.substring(0, 6)))) {
					return MT53BIC;
				}
			}
		}

		FinancialInstitutionIdentification18 fin = new FinancialInstitutionIdentification18();
		fin.setNm(name);
		fin.setBICFI(BICFI);
		PostalAddress24 pstl = new PostalAddress24();
		pstl.setAdrLine(AddressLine);
		pstl.setTwnNm(townName);
		pstl.setDept(department);
		pstl.setFlr(floor);
		pstl.setBldgNb(buildingNumber);
		pstl.setBldgNm(buildingName);
		pstl.setCtrySubDvsn(countrySubDivision);
		pstl.setDstrctNm(districtName);
		pstl.setPstBx(postBox);
		pstl.setPstCd(postCode);
		pstl.setRoom(room);
		pstl.setSubDept(subDepartment);
		pstl.setTwnLctnNm(townLocationName);
		pstl.setCtry(Ctry);
		fin.setPstlAdr(pstl);
		ClearingSystemMemberIdentification2 clrSystem = null;
		if (ClrSysMmbId != null || ClrSysCd != null) {
			clrSystem = new ClearingSystemMemberIdentification2();
			clrSystem.setMmbId(ClrSysMmbId);
			if (ClrSysCd != null)
				clrSystem.setClrSysId(new ClearingSystemIdentification2Choice(ClrSysCd, null));
			fin.setClrSysMmbId(clrSystem);
		}
		if (schmeNmCdAcct != null || AccountIbanAcct != null || AccountOthrAcct != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			scheme.setCd(schmeNmCdAcct);
			account.setIban(AccountIbanAcct);
			generic.setId(AccountOthrAcct);
			cash.setId(account);
		}
		BranchAndFinancialInstitutionIdentification6 msg = new BranchAndFinancialInstitutionIdentification6();
		msg.setFinInstnId(fin);
		ClearingChannel2Code clr = new ClearingChannel2Code();
		clr.setClrChanl(clrChannel);
		FinancialInstitutionIdentification18 pathOut = new FinancialInstitutionIdentification18();

		return MX_To_MTStartingLineCharacter(MX_To_MTAgentGeneric(clr, cash, msg, true, false, false, pathOut));
	}


	public String convert_54a_Pacs_008_001_08(List<String> list12) {
		String BICFI = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/BICFI");
		String name = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgtAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgtAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgtAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");
		String townName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/TwnNm");

		String Ctry = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/Ctry");


		String postCode = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/SubDept");

		String ClrSysMmbId = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/ClrSysMmbId/MmbId");
		String ClrSysCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");



		InstructionForNextAgent1 next = new InstructionForNextAgent1();
		List<InstructionForNextAgent1> list = new ArrayList<>();
		list.add(next);
		CashAccount38 cash = null;

		if (schmeNmCdAcct != null || AccountIbanAcct != null || AccountOthrAcct != null) {

			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			GenericAccountIdentification1 genric = new GenericAccountIdentification1();

			genric.setId(AccountOthrAcct);
			genric.setSchmeNm(new AccountSchemeName1Choice(schmeNmCdAcct, null));
			account.setOthr(genric);
			account.setIban(AccountIbanAcct);
			cash.setId(account);
		}


		FinancialInstitutionIdentification18 fin = new FinancialInstitutionIdentification18();
		fin.setNm(name);
		fin.setBICFI(BICFI);
		PostalAddress24 pstl = new PostalAddress24();
		pstl.setAdrLine(AddressLine);
		fin.setPstlAdr(pstl);

		pstl.setAdrLine(AddressLine);
		pstl.setTwnNm(townName);
		pstl.setDept(department);
		pstl.setFlr(floor);
		pstl.setBldgNb(buildingNumber);
		pstl.setBldgNm(buildingName);
		pstl.setCtrySubDvsn(countrySubDivision);
		pstl.setDstrctNm(districtName);
		pstl.setPstBx(postBox);
		pstl.setPstCd(postCode);
		pstl.setRoom(room);
		pstl.setSubDept(subDepartment);
		pstl.setTwnLctnNm(townLocationName);
		pstl.setCtry(Ctry);
//		ClearingSystemMemberIdentification2 clrSys = new ClearingSystemMemberIdentification2();
//		clrSys.setMmbId(ClrSysMmbId);
//		clrSys.setClrSysId(new ClearingSystemIdentification2Choice(ClrSysCd, null));
//		fin.setClrSysMmbId(clrSys);
//		ClearingSystemMemberIdentification2 clrSys = new ClearingSystemMemberIdentification2();
//		clrSys.setMmbId(ClrSysMmbId);
//		clrSys.setClrSysId(new ClearingSystemIdentification2Choice(ClrSysCd, null));
//		fin.setClrSysMmbId(clrSys);
		//ClearingSystemMemberIdentification2 clrSys = new ClearingSystemMemberIdentification2();
		//clrSys.setMmbId(ClrSysMmbId);
		//clrSys.setClrSysId(new ClearingSystemIdentification2Choice(ClrSysCd, null));
		//fin.setClrSysMmbId(clrSys);
		BranchAndFinancialInstitutionIdentification6 msg = new BranchAndFinancialInstitutionIdentification6();
		msg.setFinInstnId(fin);
		ClearingChannel2Code clr = new ClearingChannel2Code();
		clr.setClrChanl(clrChannel);

		if (ClrSysMmbId != null || ClrSysCd != null) {
			ClearingSystemMemberIdentification2 clrSys = new ClearingSystemMemberIdentification2();
			clrSys.setMmbId(ClrSysMmbId);
			clrSys.setClrSysId(new ClearingSystemIdentification2Choice(ClrSysCd, null));
			fin.setClrSysMmbId(clrSys);
		}

		FinancialInstitutionIdentification18 pathOut = new FinancialInstitutionIdentification18();

		return MX_To_MTStartingLineCharacter(MX_To_MTAgentGeneric(clr, cash, msg, true, false, false, pathOut));
	}

	public String convert_54a_Pacs_009_001_08(List<String> list12) {
		String BICFI = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/BICFI");
		String name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstdRmbrsmntAgtAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstdRmbrsmntAgtAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstdRmbrsmntAgtAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtTrfTxInf/PmtTpInf/ClrChanl");
		String townName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/TwnNm");

		String Ctry = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Ctry");


		String postCode = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstgRmbrsmntAgt/FinInstnId/PstlAdr/SubDept");

		String ClrSysMmbId = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/ClrSysMmbId/MmbId");
		String ClrSysCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/GrpHdr/SttlmInf/InstdRmbrsmntAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		InstructionForNextAgent1 next = new InstructionForNextAgent1();
		List<InstructionForNextAgent1> list = new ArrayList<>();
		list.add(next);
		CashAccount38 cash = null;
		if (schmeNmCdAcct != null || AccountIbanAcct != null || AccountOthrAcct != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			GenericAccountIdentification1 genric = new GenericAccountIdentification1();
			genric.setId(AccountOthrAcct);
			genric.setSchmeNm(new AccountSchemeName1Choice(schmeNmCdAcct, null));
			account.setOthr(genric);
			account.setIban(AccountIbanAcct);
			cash.setId(account);
		}


		FinancialInstitutionIdentification18 fin = new FinancialInstitutionIdentification18();
		fin.setNm(name);
		fin.setBICFI(BICFI);
		PostalAddress24 pstl = new PostalAddress24();
		pstl.setAdrLine(AddressLine);
		fin.setPstlAdr(pstl);

		pstl.setAdrLine(AddressLine);
		pstl.setTwnNm(townName);
		pstl.setDept(department);
		pstl.setFlr(floor);
		pstl.setBldgNb(buildingNumber);
		pstl.setBldgNm(buildingName);
		pstl.setCtrySubDvsn(countrySubDivision);
		pstl.setDstrctNm(districtName);
		pstl.setPstBx(postBox);
		pstl.setPstCd(postCode);
		pstl.setRoom(room);
		pstl.setSubDept(subDepartment);
		pstl.setTwnLctnNm(townLocationName);
		pstl.setCtry(Ctry);
		ClearingSystemMemberIdentification2 clrSys = new ClearingSystemMemberIdentification2();
		clrSys.setMmbId(ClrSysMmbId);
		clrSys.setClrSysId(new ClearingSystemIdentification2Choice(ClrSysCd, null));
		fin.setClrSysMmbId(clrSys);
		BranchAndFinancialInstitutionIdentification6 msg = new BranchAndFinancialInstitutionIdentification6();
		msg.setFinInstnId(fin);
		ClearingChannel2Code clr = new ClearingChannel2Code();
		clr.setClrChanl(clrChannel);

		FinancialInstitutionIdentification18 pathOut = new FinancialInstitutionIdentification18();

		return MX_To_MTStartingLineCharacter(MX_To_MTAgentGeneric(clr, cash, msg, true, false, false, pathOut));
	}


	public String convert_55a_Pacs_008_001_08(List<String> list12) {
		String BICFI = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/BICFI");
		String name = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgtAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgtAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgtAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");
		String townName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/TwnNm");

		String Ctry = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/Ctry");


		String postCode = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/PstlAdr/SubDept");

		String ClrSysMmbId = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/ClrSysMmbId/MmbId");
		String ClrSysCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/ThrdRmbrsmntAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		InstructionForNextAgent1 next = new InstructionForNextAgent1();
		List<InstructionForNextAgent1> list = new ArrayList<>();
		list.add(next);

		CashAccount38 cash = null;
		if (schmeNmCdAcct != null || AccountIbanAcct != null || AccountOthrAcct != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			GenericAccountIdentification1 genric = new GenericAccountIdentification1();
			genric.setId(AccountOthrAcct);
			genric.setSchmeNm(new AccountSchemeName1Choice(schmeNmCdAcct, null));
			account.setOthr(genric);
			account.setIban(AccountIbanAcct);
			cash.setId(account);
		}

		FinancialInstitutionIdentification18 fin = new FinancialInstitutionIdentification18();
		fin.setNm(name);
		fin.setBICFI(BICFI);
		PostalAddress24 pstl = new PostalAddress24();
		pstl.setAdrLine(AddressLine);
		pstl.setAdrLine(AddressLine);
		pstl.setTwnNm(townName);
		pstl.setDept(department);
		pstl.setFlr(floor);
		pstl.setBldgNb(buildingNumber);
		pstl.setBldgNm(buildingName);
		pstl.setCtrySubDvsn(countrySubDivision);
		pstl.setDstrctNm(districtName);
		pstl.setPstBx(postBox);
		pstl.setPstCd(postCode);
		pstl.setRoom(room);
		pstl.setSubDept(subDepartment);
		pstl.setTwnLctnNm(townLocationName);
		pstl.setCtry(Ctry);
		fin.setPstlAdr(pstl);
		BranchAndFinancialInstitutionIdentification6 msg = new BranchAndFinancialInstitutionIdentification6();
		msg.setFinInstnId(fin);
		ClearingChannel2Code clr = new ClearingChannel2Code();
		clr.setClrChanl(clrChannel);
		if (ClrSysMmbId != null || ClrSysCd != null) {
			ClearingSystemMemberIdentification2 clrSys = new ClearingSystemMemberIdentification2();
			clrSys.setMmbId(ClrSysMmbId);
			clrSys.setClrSysId(new ClearingSystemIdentification2Choice(ClrSysCd, null));
			fin.setClrSysMmbId(clrSys);
		}

		FinancialInstitutionIdentification18 pathOut = new FinancialInstitutionIdentification18();

		return MX_To_MTStartingLineCharacter(MX_To_MTAgentGeneric(clr, cash, msg, true, false, false, pathOut));
	}


	public String convert_50F_Pacs004_001_09(List<String> list12) {
		String Name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Nm");
		List<String> AdressLine = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/AdrLine");
		String TwnNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/TwnNm");
		String Ctry = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/Ctry");
		String CtryBirth = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/PrvtId/DtAndPlcOfBirth/CtryOfBirth");
		String partyIdentifierOrgIdOthrId = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/OrgId/Othr/Id");
		String partyIdentifierOrgIdOthrIssuer = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/OrgId/Othr/Issr");
		String partyIdentifierOrgIdCD = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/OrgId/Othr/SchmeNm/Cd");
		String partyIdentifierPrvtIdOthrId = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/PrvtId/Othr/Id");
		String partyIdentifierPrvtIdOthrIssuer = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/PrvtId/Othr/Issr");
		String partyIdentifierPrvtIdCD = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/PrvtId/Othr/SchmeNm/Cd");
		String partyIdentifierOrgIdLEI = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/OrgId/LEI");
		String Citybirth = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/PrvtId/DtAndPlcOfBirth/CityOfBirth");
		String BirthDate = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/PrvtId/DtAndPlcOfBirth/BirthDt");


		PostalAddress24 PstlAdr = new PostalAddress24();
//     List<String> adrLine = new ArrayList<>();
//     adrLine.add(AdressLine);
		PstlAdr.setAdrLine(AdressLine);
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PartyIdentification135 party = new PartyIdentification135();

		party.setNm(Name);
		party.setPstlAdr(PstlAdr);

		Party38Choice partyC = new Party38Choice();
		PersonIdentification13 person = new PersonIdentification13();


		DateAndPlaceOfBirth1 date = new DateAndPlaceOfBirth1();
		date.setCtryOfBirth(CtryBirth);
		date.setCityOfBirth(Citybirth);
		date.setBirthDt(new Date(BirthDate));
		person.setDtAndPlcOfBirth(date);
		List<GenericPersonIdentification1> othr = new ArrayList<>();
		GenericPersonIdentification1 generic = new GenericPersonIdentification1();
		generic.setId(partyIdentifierPrvtIdOthrId);
		generic.setIssr(partyIdentifierPrvtIdOthrIssuer);
		PersonIdentificationSchemeName1Choice personId = new PersonIdentificationSchemeName1Choice();
		personId.setCd(partyIdentifierPrvtIdCD);
		generic.setSchmeNm(personId);
		othr.add(generic);


		OrganisationIdentification29 org = new OrganisationIdentification29();
		List<GenericOrganisationIdentification1> othrOrg = new ArrayList<>();
		GenericOrganisationIdentification1 genericOrg = new GenericOrganisationIdentification1();
		genericOrg.setId(partyIdentifierOrgIdOthrId);
		genericOrg.setIssr(partyIdentifierOrgIdOthrIssuer);
		OrganisationIdentificationSchemeName1Choice personIdOrg = new OrganisationIdentificationSchemeName1Choice();
		personIdOrg.setCd(partyIdentifierOrgIdCD);
		genericOrg.setSchmeNm(personIdOrg);
		othrOrg.add(genericOrg);
		org.setOthr(othrOrg);

		person.setOthr(othr);
		partyC.setPrvtId(person);
		partyC.setOrgId(new OrganisationIdentification29());
		party.setId(partyC);


		if (Ctry != null) {
			String nameAndAddress =  MX_To_MTFATFNameAndAddress(party, null);
			String partyIdentifier = "/NOTPROVIDED";
			if (party.getId() != null && ((party.getId().getOrgId() != null && party.getId().getOrgId().getOthr() != null && !party.getId().getOrgId().getOthr().isEmpty()) || (party.getId().getPrvtId() != null && party.getId().getPrvtId().getOthr() != null && !party.getId().getPrvtId().getOthr().isEmpty()))) {
				String temp[] = MX_To_MTFATFIdentification(party);
				partyIdentifier = temp[0];
			}
			return partyIdentifier + "\n" + nameAndAddress;
		}
		if (party.getPstlAdr() != null && !party.getPstlAdr().getAdrLine().isEmpty() && !party.getPstlAdr().getAdrLine().get(0).equals("NOTPROVIDED")) {
			boolean StructuredAddressIndicator = MX_To_MTAddressLineType(party);
			if (StructuredAddressIndicator) {
				String nameAndAddress = MX_To_MTFATFNameAndAddress2(party, null);
				String partyIdentifier = "/NOTPROVIDED";
				if (party.getId() != null && ((party.getId().getOrgId() != null && party.getId().getOrgId().getOthr() != null && !party.getId().getOrgId().getOthr().isEmpty()) || (party.getId().getPrvtId() != null && party.getId().getPrvtId().getOthr() != null && !party.getId().getPrvtId().getOthr().isEmpty()))) {
					String temp[] = MX_To_MTFATFIdentification(party);
					partyIdentifier = temp[0];
				}
				return  partyIdentifier + "\n" + nameAndAddress;
			} else {
				return MX_To_MTPartyNameAndUnstructuredAddress(party);
			}
		}
		return "";
	}




	public String convert_50a_Pacs004_001_09(List<String> list12) {
//     for pty
		String Name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Nm");
		List<String> AdressLine = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/AdrLine");
		String Bic = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/OrgId/AnyBIC");
		String TwnNmPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/TwnNm");
		String CtryPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/Ctry");
		List<String> orgOthrCd = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/orgId/Othr/SchmeNm/Cd");
		List<String> orgOthrIssr = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/orgId/Othr/Issr");
		List<String> orgIds = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/orgId/Othr/Id");
		List<String> prvOthrCd = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PrvId/Othr/SchmeNm/Cd");
		List<String> prvOthrIssr = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PrvId/Othr/Issr");
		List<String> prvIds = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PrvId/Othr/Id");


		String townName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/SubDept");



//     for dbtr Agt
		String BICFI = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/BICFI");
		String CtryDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Ctry");
		String TwnNmDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/TwnNm");
		List<String> AdressLineDbtr = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/AdrLine");
		String ClrSysMmbId = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/ClrSysMmbId/MmbId");
		String ClrSysCd = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String NameDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/Nm");

		String townNamePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/TwnNm");
		String postCodePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/PstCd");
		String countrySubDivisionPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/CtrySubDvsn");
		String townLocationNamePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/TwnLctnNm");
		String districtNamePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/DstrctNm");
		List<String> addressLinePty = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/AdrLine");
		String streetNamePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/StrtNm");
		String buildingNumberPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/BldgNb");
		String buildingNamePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/BldgNm");
		String floorPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/Flr");
		String postBoxPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/PstBx");
		String roomPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/Room");
		String departmentPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/Dept");
		String subDepartmentPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/PstlAdr/SubDept");

//     handle case 50A
		if (Bic != null)
			return Bic;
		if (BICFI != null)
			return BICFI;


//     handle case 50K

		FinancialInstitutionIdentification18 fid = new FinancialInstitutionIdentification18();
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setAdrLine(AdressLineDbtr);
		PstlAdr.setCtry(CtryDbtr);
		PstlAdr.setTwnNm(TwnNmDbtr);
		PstlAdr.setRoom(room);
		PstlAdr.setFlr(floor);
		PstlAdr.setDept(department);
		PstlAdr.setSubDept(subDepartment);
		PstlAdr.setPstBx(postBox);
		PstlAdr.setTwnLctnNm(townLocationName);
		PstlAdr.setDstrctNm(districtName);
		PstlAdr.setPstCd(postCode);
		PstlAdr.setBldgNm(buildingName);
		PstlAdr.setBldgNb(buildingNumber);
		PstlAdr.setStrtNm(streetName);
		PstlAdr.setTwnNm(townName);
		PstlAdr.setCtrySubDvsn(countrySubDivision);
		fid.setPstlAdr(PstlAdr);
		fid.setNm(NameDbtr);

		ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
		clrSysMmbId.setMmbId(ClrSysMmbId);
		ClearingSystemIdentification2Choice clrCd = new ClearingSystemIdentification2Choice();
		clrCd.setCd(ClrSysCd);
		clrSysMmbId.setClrSysId(clrCd);
		fid.setClrSysMmbId(clrSysMmbId);

		BranchAndFinancialInstitutionIdentification6 msg = new BranchAndFinancialInstitutionIdentification6();
		msg.setFinInstnId(fid);

		if (CtryDbtr != null) {
			return MX_To_MTFinancialInstitutionNameAndStructuredAddress(msg);
		}

		if (AdressLineDbtr != null || NameDbtr != null) {
			return MX_To_MTFinancialInstitutionNameAndUnstructuredAddress(msg);
		}

		if (ClrSysMmbId != null || ClrSysCd != null) {
			return "/NOTPROVIDED\n" + MX_To_MTClearingIdentifier(msg);
		}

//     handle case 50F

		int mxSize = 0;
		if (orgIds != null)
			mxSize = orgIds.size();
		if (orgOthrIssr != null)
			mxSize = Math.max(mxSize, orgOthrIssr.size());
		if (orgOthrCd != null)
			mxSize = Math.max(mxSize, orgOthrCd.size());

		int mxSizeV2 = 0;

		if (prvIds != null)
			mxSizeV2 = prvIds.size();

		if (prvOthrIssr != null)
			mxSizeV2 = Math.max(mxSizeV2, prvOthrIssr.size());

		if (prvOthrCd != null)
			mxSizeV2 = Math.max(mxSizeV2, prvOthrCd.size());




		PostalAddress24 PstlAdrPty = new PostalAddress24();
		PstlAdrPty.setAdrLine(AdressLineDbtr);
		PstlAdrPty.setCtry(CtryPty);
		PstlAdrPty.setTwnNm(TwnNmPty);
		PstlAdrPty.setRoom(roomPty);
		PstlAdrPty.setFlr(floorPty);
		PstlAdrPty.setDept(departmentPty);
		PstlAdrPty.setSubDept(subDepartmentPty);
		PstlAdrPty.setPstBx(postBoxPty);
		PstlAdrPty.setTwnLctnNm(townLocationNamePty);
		PstlAdrPty.setDstrctNm(districtNamePty);
		PstlAdrPty.setPstCd(postCodePty);
		PstlAdrPty.setBldgNm(buildingNamePty);
		PstlAdrPty.setBldgNb(buildingNumberPty);
		PstlAdrPty.setStrtNm(streetNamePty);
		PstlAdrPty.setTwnNm(townNamePty);
		PstlAdrPty.setCtrySubDvsn(countrySubDivisionPty);

		List<GenericOrganisationIdentification1> OthrOrgList = null;
		List<GenericPersonIdentification1> OthrPrvList = null;
		OrganisationIdentification29 org = null;
		PersonIdentification13 person = null;
		if (mxSize > 0) {
			org = new OrganisationIdentification29();
			OthrOrgList = new ArrayList<>();
			for (int i = 0; i < mxSize; i++) {
				GenericOrganisationIdentification1 genricOrg = new GenericOrganisationIdentification1();
				if (orgIds != null && i < orgIds.size()) {
					genricOrg.setId(orgIds.get(i));
				}
				if (orgOthrIssr != null && i < orgOthrIssr.size()) {
					genricOrg.setIssr(orgOthrIssr.get(i));
				}
				if (orgOthrCd != null && i < orgOthrCd.size()) {
					OrganisationIdentificationSchemeName1Choice SchmeNm = new OrganisationIdentificationSchemeName1Choice();
					SchmeNm.setCd(orgOthrCd.get(i));
					genricOrg.setSchmeNm(SchmeNm);
				}
				OthrOrgList.add(genricOrg);
			}
			org.setOthr(OthrOrgList);
		}

		if (mxSizeV2 > 0) {
			OthrPrvList = new ArrayList<>();
			person = new PersonIdentification13();
			for (int i = 0; i < mxSizeV2; i++) {
				GenericPersonIdentification1 genricOrg = new GenericPersonIdentification1();
				if (prvIds != null && i < prvIds.size()) {
					genricOrg.setId(prvIds.get(i));
				}
				if (prvOthrIssr != null && i < prvOthrIssr.size()) {
					genricOrg.setIssr(prvOthrIssr.get(i));
				}
				if (prvOthrCd != null && i < prvOthrCd.size()) {
					PersonIdentificationSchemeName1Choice SchmeNm = new PersonIdentificationSchemeName1Choice();
					SchmeNm.setCd(prvOthrCd.get(i));
					genricOrg.setSchmeNm(SchmeNm);
				}
				OthrPrvList.add(genricOrg);
			}
			person.setOthr(OthrPrvList);
		}

		PartyIdentification135 party = new PartyIdentification135();
		party.setPstlAdr(PstlAdrPty);
		Party38Choice partyCh = null;
		if (org != null || person != null) {
			partyCh = new Party38Choice();
			partyCh.setOrgId(org);
			partyCh.setPrvtId(person);
		}
		party.setNm(Name);
		party.setId(partyCh);


		if (CtryPty != null) {
			String nameAndAddress = MX_To_MTFATFNameAndAddress(party, null);
			String ans = "";
			if (orgIds != null || prvIds != null) {
				String temp[] = MX_To_MTFATFIdentification(party);
				ans += temp[0] + "\n";
			} else {
				ans += "/NOTPROVIDED\n";
			}
			ans += nameAndAddress;
			return ans;
		}

		if (AdressLine != null && !Objects.equals(AdressLine.get(0), "NOTPROVIDED")) {
			String StructuredAddressIndicator = MX_To_MTFATFNameAndAddress(party, null);
			String nameAndAddress = "";
			if (StructuredAddressIndicator.equals("true")) {
				nameAndAddress = MX_To_MTFATFNameAndAddress2(party, null);
			}

			String ans = "";
			if (orgIds != null || prvIds != null) {
				String temp[] = MX_To_MTFATFIdentification(party);
				ans += temp[0] + "\n";
			} else {
				ans += "/NOTPROVIDED\n";
			}
			ans += nameAndAddress;
			return ans;
		}

		if (Name != null) {
			party.setNm(Name);
			party.setPstlAdr(PstlAdr);
			return MX_To_MTPartyNameAndUnstructuredAddress(party);
		}

		return "";
	}

	public String convert_50a_Pacs008_001_08(List<String> list12) {
		String AnyBic = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/OrgId/AnyBIC");
		String IBAN = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAcct/Id/IBAN");
		String ID = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAcct/Id/Othr/Id");
		String Ctry = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/Ctry");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/DbtrAcct/Id/Othr/SchmeNm/Cd");
		String Name = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Nm");

		String townName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/PstlAdr/SubDept");

		List<String> partyIdentifierOrgIdOthrId = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/OrgId/Othr/Id");
		List<String> partyIdentifierOrgIdOthrIssuer = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/OrgId/Othr/Issr");
		List<String> partyIdentifierOrgIdCD = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/OrgId/Othr/SchmeNm/Cd");
		List<String> partyIdentifierPrvtIdOthrId = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/PrvtId/Othr/Id");
		List<String> partyIdentifierPrvtIdOthrIssuer = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/PrvtId/Othr/Issr");
		List<String> partyIdentifierPrvtIdCD = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/PrvtId/Othr/SchmeNm/Cd");
		String partyIdentifierOrgIdLEI = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/OrgId/LEI");
		String Citybirth = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/PrvtId/DtAndPlcOfBirth/CityOfBirth");
		String BirthDate = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/Id/PrvtId/DtAndPlcOfBirth/BirthDt");


		PartyIdentification135 party = new PartyIdentification135();
		party.setNm(Name);
		Party38Choice partyChoice = new Party38Choice();
		OrganisationIdentification29 orgId = new OrganisationIdentification29();
		orgId.setLei(partyIdentifierOrgIdLEI);
		int mxSize = 0;
		if (partyIdentifierOrgIdOthrId != null)
			mxSize = partyIdentifierOrgIdOthrId.size();
		if (partyIdentifierOrgIdOthrIssuer != null)
			mxSize = Math.max(mxSize, partyIdentifierOrgIdOthrIssuer.size());
		if (partyIdentifierOrgIdCD != null)
			mxSize = Math.max(mxSize, partyIdentifierOrgIdCD.size());
		List<GenericOrganisationIdentification1> listOrgIds = null;
		if (mxSize > 0)
			listOrgIds = new ArrayList<>();
		for (int i = 0; i < mxSize; i++) {
			GenericOrganisationIdentification1 gen = new GenericOrganisationIdentification1();

			if (partyIdentifierOrgIdOthrId != null && i < partyIdentifierOrgIdOthrId.size())
				gen.setId(partyIdentifierOrgIdOthrId.get(i));
			if (partyIdentifierOrgIdOthrIssuer != null && i < partyIdentifierOrgIdOthrIssuer.size())
				gen.setIssr(partyIdentifierOrgIdOthrIssuer.get(i));
			if (partyIdentifierOrgIdCD != null && i < partyIdentifierOrgIdCD.size())
				gen.setSchmeNm(new OrganisationIdentificationSchemeName1Choice(partyIdentifierOrgIdCD.get(i), null));

			listOrgIds.add(gen);
		}

		int mxSizeV2 = 0;

		if (partyIdentifierPrvtIdOthrId != null)
			mxSizeV2 = partyIdentifierPrvtIdOthrId.size();

		if (partyIdentifierPrvtIdOthrIssuer != null)
			mxSizeV2 = Math.max(mxSizeV2, partyIdentifierPrvtIdOthrIssuer.size());

		if (partyIdentifierPrvtIdCD != null)
			mxSizeV2 = Math.max(mxSizeV2, partyIdentifierPrvtIdCD.size());


		List<GenericPersonIdentification1> listPrvIds = null;
		if (mxSizeV2 > 0)
			listPrvIds = new ArrayList<>();

		for (int i = 0; i < mxSizeV2; i++) {
			GenericPersonIdentification1 gen = new GenericPersonIdentification1();

			if (partyIdentifierPrvtIdOthrId != null && i < partyIdentifierPrvtIdOthrId.size())
				gen.setId(partyIdentifierPrvtIdOthrId.get(i));
			if (partyIdentifierPrvtIdOthrIssuer != null && i < partyIdentifierPrvtIdOthrIssuer.size())
				gen.setIssr(partyIdentifierPrvtIdOthrIssuer.get(i));
			if (partyIdentifierPrvtIdCD != null && i < partyIdentifierPrvtIdCD.size())
				gen.setSchmeNm(new PersonIdentificationSchemeName1Choice(partyIdentifierPrvtIdCD.get(i), null));

			listPrvIds.add(gen);
		}

		orgId.setAnyBIC(AnyBic);
		partyChoice.setOrgId(orgId);
		party.setId(partyChoice);
		orgId.setOthr(listOrgIds);

		PersonIdentification13 person = new PersonIdentification13();
		person.setOthr(listPrvIds);
		DateAndPlaceOfBirth1 date = null;

		if (BirthDate != null || Citybirth != null) {
			date = new DateAndPlaceOfBirth1();
			if (BirthDate != null) {
				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-mm-dd", Locale.ENGLISH);
				String dateInString = BirthDate;
				try {
					Date date2 = formatter.parse(dateInString);
					date.setBirthDt(date2);
				} catch (Exception e) {

				}
			}
			date.setCityOfBirth(Citybirth);
		}

		person.setDtAndPlcOfBirth(date);
		partyChoice.setPrvtId(person);

		CashAccount38 cash = null;
		if (ID != null || IBAN != null || schmeNmCdAcct != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			account.setIban(IBAN);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(ID);
			generic.setSchmeNm(new AccountSchemeName1Choice(schmeNmCdAcct, null));
			account.setOthr(generic);
			cash.setId(account);
		}
		party.setPstlAdr(new PostalAddress24(department, subDepartment, streetName, buildingNumber, buildingName, floor, postBox, postCode, room, townLocationName, townName, districtName, countrySubDivision, Ctry, addressLine));

		if (AnyBic != null) {
			String ans = "";
			ans += MX_To_MTAnyBIC(party);
			if (IBAN != null || ID != null)
				ans = MX_To_MTAccount(cash) + "\n" + ans;
			return ans;
		}


		if (Ctry != null) {
			String ans = "";
			if (ID != null || IBAN != null) {
				ans = MX_To_MTAccount(cash);
			} else if (listPrvIds != null || listOrgIds != null) {
				String[] part = MX_To_MTFATFIdentification(party);
				ans = part[0];
			} else {
				ans = "/NOTPROVIDED";
			}
			ans += "\n" + MX_To_MTFATFNameAndAddress(party, cash);
			return ans;
		}

		if (addressLine != null && !addressLine.get(0).equals("NOTPROVIDED")) {
			boolean structured = MX_To_MTAddressLineType(party);
			if (structured) {
				String nameAndAddress = MX_To_MTFATFNameAndAddress2(party, cash);
				if (ID != null || IBAN != null) {
					String identifier = MX_To_MTAccount(cash);
					return identifier + "\n" + nameAndAddress;
				} else if (listOrgIds != null || listPrvIds != null) {
					String[] part = MX_To_MTFATFIdentification(party);
					return part[0] + "\n" + nameAndAddress;
				} else {
					return "NOTPROVIDED\n" + nameAndAddress;
				}
			} else {
				String nameAndAddress = MX_To_MTPartyNameAndUnstructuredAddress(party).toString();
				if (ID != null || IBAN != null) {
					return MX_To_MTAccount(cash) + "\n" + nameAndAddress;
				}
				return nameAndAddress;
			}
		}

		if (Name != null) {
			String nameAndAddress = MX_To_MTPartyNameAndUnstructuredAddress(party);
			if (ID != null || IBAN != null) {
				return MX_To_MTAccount(cash) + "\n" + nameAndAddress;
			}
			return nameAndAddress;
		}

		return "";
	}

	public String convert_50aCove_Pacs009_001_08(List<String> list12) {
		String AnyBic = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/OrgId/AnyBIC");
		String IBAN = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAcct/Id/IBAN");
		String ID = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAcct/Id/Othr/Id");
		String Ctry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/Ctry");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/DbtrAcct/Id/Othr/SchmeNm/Cd");
		String Name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Nm");

		String townName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/PstlAdr/SubDept");

		List<String> partyIdentifierOrgIdOthrId = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/OrgId/Othr/Id");
		List<String> partyIdentifierOrgIdOthrIssuer = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/OrgId/Othr/Issr");
		List<String> partyIdentifierOrgIdCD = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/OrgId/Othr/SchmeNm/Cd");
		List<String> partyIdentifierPrvtIdOthrId = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/PrvtId/Othr/Id");
		List<String> partyIdentifierPrvtIdOthrIssuer = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/PrvtId/Othr/Issr");
		List<String> partyIdentifierPrvtIdCD = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/PrvtId/Othr/SchmeNm/Cd");
		String partyIdentifierOrgIdLEI = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/OrgId/LEI");
		String Citybirth = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/PrvtId/DtAndPlcOfBirth/CityOfBirth");
		String BirthDate = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Dbtr/Id/PrvtId/DtAndPlcOfBirth/BirthDt");
		PartyIdentification135 party = new PartyIdentification135();
		party.setNm(Name);
		Party38Choice partyChoice = new Party38Choice();
		OrganisationIdentification29 orgId = new OrganisationIdentification29();
		orgId.setLei(partyIdentifierOrgIdLEI);
		int mxSize = 0;
		if (partyIdentifierOrgIdOthrId != null)
			mxSize = partyIdentifierOrgIdOthrId.size();
		if (partyIdentifierOrgIdOthrIssuer != null)
			mxSize = Math.max(mxSize, partyIdentifierOrgIdOthrIssuer.size());
		if (partyIdentifierOrgIdCD != null)
			mxSize = Math.max(mxSize, partyIdentifierOrgIdCD.size());
		List<GenericOrganisationIdentification1> listOrgIds = null;
		if (mxSize > 0)
			listOrgIds = new ArrayList<>();
		for (int i = 0; i < mxSize; i++) {
			GenericOrganisationIdentification1 gen = new GenericOrganisationIdentification1();

			if (partyIdentifierOrgIdOthrId != null && i < partyIdentifierOrgIdOthrId.size())
				gen.setId(partyIdentifierOrgIdOthrId.get(i));
			if (partyIdentifierOrgIdOthrIssuer != null && i < partyIdentifierOrgIdOthrIssuer.size())
				gen.setIssr(partyIdentifierOrgIdOthrIssuer.get(i));
			if (partyIdentifierOrgIdCD != null && i < partyIdentifierOrgIdCD.size())
				gen.setSchmeNm(new OrganisationIdentificationSchemeName1Choice(partyIdentifierOrgIdCD.get(i), null));

			listOrgIds.add(gen);
		}

		int mxSizeV2 = 0;

		if (partyIdentifierPrvtIdOthrId != null)
			mxSizeV2 = partyIdentifierPrvtIdOthrId.size();

		if (partyIdentifierPrvtIdOthrIssuer != null)
			mxSizeV2 = Math.max(mxSizeV2, partyIdentifierPrvtIdOthrIssuer.size());

		if (partyIdentifierPrvtIdCD != null)
			mxSizeV2 = Math.max(mxSizeV2, partyIdentifierPrvtIdCD.size());


		List<GenericPersonIdentification1> listPrvIds = null;
		if (mxSizeV2 > 0)
			listPrvIds = new ArrayList<>();

		for (int i = 0; i < mxSizeV2; i++) {
			GenericPersonIdentification1 gen = new GenericPersonIdentification1();

			if (partyIdentifierPrvtIdOthrId != null && i < partyIdentifierPrvtIdOthrId.size())
				gen.setId(partyIdentifierPrvtIdOthrId.get(i));
			if (partyIdentifierPrvtIdOthrIssuer != null && i < partyIdentifierPrvtIdOthrIssuer.size())
				gen.setIssr(partyIdentifierPrvtIdOthrIssuer.get(i));
			if (partyIdentifierPrvtIdCD != null && i < partyIdentifierPrvtIdCD.size())
				gen.setSchmeNm(new PersonIdentificationSchemeName1Choice(partyIdentifierPrvtIdCD.get(i), null));

			listPrvIds.add(gen);
		}

		orgId.setAnyBIC(AnyBic);
		partyChoice.setOrgId(orgId);
		party.setId(partyChoice);
		orgId.setOthr(listOrgIds);

		PersonIdentification13 person = new PersonIdentification13();
		person.setOthr(listPrvIds);
		DateAndPlaceOfBirth1 date = null;

		if (BirthDate != null || Citybirth != null) {
			date = new DateAndPlaceOfBirth1();
			if (BirthDate != null) {
				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-mm-dd", Locale.ENGLISH);
				String dateInString = BirthDate;
				try {
					Date date2 = formatter.parse(dateInString);
					date.setBirthDt(date2);
				} catch (Exception e) {

				}
			}
			date.setCityOfBirth(Citybirth);
		}

		person.setDtAndPlcOfBirth(date);
		partyChoice.setPrvtId(person);
		partyChoice.setOrgId(orgId);
		CashAccount38 cash = null;
		if (ID != null || IBAN != null || schmeNmCdAcct != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			account.setIban(IBAN);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(ID);
			generic.setSchmeNm(new AccountSchemeName1Choice(schmeNmCdAcct, null));
			account.setOthr(generic);
			cash.setId(account);
		}
		party.setPstlAdr(new PostalAddress24(department, subDepartment, streetName, buildingNumber, buildingName, floor, postBox, postCode, room, townLocationName, townName, districtName, countrySubDivision, Ctry, addressLine));

		if (AnyBic != null) {
			String ans = "";
			ans += MX_To_MTAnyBIC(party);
			if (IBAN != null || ID != null)
				ans = MX_To_MTAccount(cash) + "\n" + ans;
			return ans;
		}


		if (Ctry != null) {
			String ans = "";
			if (ID != null || IBAN != null) {
				ans = MX_To_MTAccount(cash);
			} else if (listPrvIds != null || listOrgIds != null) {
				String[] part = MX_To_MTFATFIdentification(party);
				ans = part[0];
			} else {
				ans = "/NOTPROVIDED";
			}
			ans += "\n" + MX_To_MTFATFNameAndAddress(party, cash);
			return ans;
		}

		if (addressLine != null && !addressLine.get(0).equals("NOTPROVIDED")) {
			boolean structured = MX_To_MTAddressLineType(party);
			if (structured) {
				String nameAndAddress = MX_To_MTFATFNameAndAddress2(party, cash);
				if (ID != null || IBAN != null) {
					String identifier = MX_To_MTAccount(cash);
					return identifier + "\n" + nameAndAddress;
				} else if (listOrgIds != null || listPrvIds != null) {
					String[] part = MX_To_MTFATFIdentification(party);
					return part[0] + "\n" + nameAndAddress;
				} else {
					return "NOTPROVIDED\n" + nameAndAddress;
				}
			} else {
				String nameAndAddress = MX_To_MTPartyNameAndUnstructuredAddress(party).toString();
				if (ID != null || IBAN != null) {
					return MX_To_MTAccount(cash) + "\n" + nameAndAddress;
				}
				return nameAndAddress;
			}
		}

		if (Name != null) {
			String nameAndAddress = MX_To_MTPartyNameAndUnstructuredAddress(party);
			if (ID != null || IBAN != null) {
				return MX_To_MTAccount(cash) + "\n" + nameAndAddress;
			}
			return nameAndAddress;
		}

		return "";
	}


	public String convert_59a_Pacs008_001_08(List<String> list12) {
		String AnyBic = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/OrgId/AnyBIC");
		String IBAN = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAcct/Id/IBAN");
		String ID = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAcct/Id/Othr/Id");
		String Ctry = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/Ctry");

		String Name = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Nm");

		String townName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/PstlAdr/SubDept");

		List<String> partyIdentifierOrgIdOthrId = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/OrgId/Othr/Id");
		List<String> partyIdentifierOrgIdOthrIssuer = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/OrgId/Othr/Issr");
		List<String> partyIdentifierOrgIdCD = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/OrgId/Othr/SchmeNm/Cd");
		List<String> partyIdentifierPrvtIdOthrId = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/PrvtId/Othr/Id");
		List<String> partyIdentifierPrvtIdOthrIssuer = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/PrvtId/Othr/Issr");
		List<String> partyIdentifierPrvtIdCD = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/PrvtId/Othr/SchmeNm/Cd");
		String partyIdentifierOrgIdLEI = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/OrgId/LEI");
		String Citybirth = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/PrvtId/DtAndPlcOfBirth/CityOfBirth");
		String BirthDate = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/Id/PrvtId/DtAndPlcOfBirth/BirthDt");


		PartyIdentification135 party = new PartyIdentification135();
		party.setNm(Name);
		Party38Choice partyChoice = new Party38Choice();
		OrganisationIdentification29 orgId = new OrganisationIdentification29();
		orgId.setLei(partyIdentifierOrgIdLEI);
		int mxSize = 0;
		if (partyIdentifierOrgIdOthrId != null)
			mxSize = partyIdentifierOrgIdOthrId.size();
		if (partyIdentifierOrgIdOthrIssuer != null)
			mxSize = Math.max(mxSize, partyIdentifierOrgIdOthrIssuer.size());
		if (partyIdentifierOrgIdCD != null)
			mxSize = Math.max(mxSize, partyIdentifierOrgIdCD.size());
		List<GenericOrganisationIdentification1> listOrgIds = null;
		if (mxSize > 0)
			listOrgIds = new ArrayList<>();
		for (int i = 0; i < mxSize; i++) {
			GenericOrganisationIdentification1 gen = new GenericOrganisationIdentification1();

			if (partyIdentifierOrgIdOthrId != null && i < partyIdentifierOrgIdOthrId.size())
				gen.setId(partyIdentifierOrgIdOthrId.get(i));
			if (partyIdentifierOrgIdOthrIssuer != null && i < partyIdentifierOrgIdOthrIssuer.size())
				gen.setIssr(partyIdentifierOrgIdOthrIssuer.get(i));
			if (partyIdentifierOrgIdCD != null && i < partyIdentifierOrgIdCD.size())
				gen.setSchmeNm(new OrganisationIdentificationSchemeName1Choice(partyIdentifierOrgIdCD.get(i), null));

			listOrgIds.add(gen);
		}

		int mxSizeV2 = 0;

		if (partyIdentifierPrvtIdOthrId != null)
			mxSizeV2 = partyIdentifierPrvtIdOthrId.size();

		if (partyIdentifierPrvtIdOthrIssuer != null)
			mxSizeV2 = Math.max(mxSizeV2, partyIdentifierPrvtIdOthrIssuer.size());

		if (partyIdentifierPrvtIdCD != null)
			mxSizeV2 = Math.max(mxSizeV2, partyIdentifierPrvtIdCD.size());


		List<GenericPersonIdentification1> listPrvIds = null;
		if (mxSizeV2 > 0)
			listPrvIds = new ArrayList<>();

		for (int i = 0; i < mxSize; i++) {
			GenericPersonIdentification1 gen = new GenericPersonIdentification1();

			if (partyIdentifierPrvtIdOthrId != null && i < partyIdentifierPrvtIdOthrId.size())
				gen.setId(partyIdentifierPrvtIdOthrId.get(i));
			if (partyIdentifierPrvtIdOthrIssuer != null && i < partyIdentifierPrvtIdOthrIssuer.size())
				gen.setIssr(partyIdentifierPrvtIdOthrIssuer.get(i));
			if (partyIdentifierPrvtIdCD != null && i < partyIdentifierPrvtIdCD.size())
				gen.setSchmeNm(new PersonIdentificationSchemeName1Choice(partyIdentifierPrvtIdCD.get(i), null));

			listPrvIds.add(gen);
		}

		orgId.setAnyBIC(AnyBic);
		partyChoice.setOrgId(orgId);
		party.setId(partyChoice);
		orgId.setOthr(listOrgIds);

		PersonIdentification13 person = new PersonIdentification13();
		DateAndPlaceOfBirth1 date = null;
		if (BirthDate != null || Citybirth != null) {
			date = new DateAndPlaceOfBirth1();
			if (BirthDate != null) {
				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-mm-dd", Locale.ENGLISH);
				String dateInString = BirthDate;
				try {
					Date date2 = formatter.parse(dateInString);
					date.setBirthDt(date2);
				} catch (Exception e) {

				}
			}
			date.setCityOfBirth(Citybirth);
		}
		person.setOthr(listPrvIds);
		person.setDtAndPlcOfBirth(date);
		partyChoice.setPrvtId(person);

		CashAccount38 cash = null;
		if (ID != null || IBAN != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			account.setIban(IBAN);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(ID);
			account.setOthr(generic);
			cash.setId(account);
		}
		party.setPstlAdr(new PostalAddress24(department, subDepartment, streetName, buildingNumber, buildingName, floor, postBox, postCode, room, townLocationName, townName, districtName, countrySubDivision, Ctry, addressLine));

		if (AnyBic != null) {
			String ans = "";
			ans += MX_To_MTAnyBIC(party);
			if (IBAN != null || ID != null)
				ans = MX_To_MTAccount(cash) + "\n" + ans;
			return ans;
		}


		if (Ctry != null) {
			String nameAndAddress = MX_To_MTPartyNameAndAddressLEI1(party);
			String ans = "";
			if (ID != null || IBAN != null) {
				ans = MX_To_MTAccount(cash);
				return ans += "\n" + nameAndAddress;
			}

			return nameAndAddress;
		}

		if (addressLine != null && !addressLine.get(0).equals("NOTPROVIDED")) {
			boolean structured = MX_To_MTAddressLineType(party);
			if (structured) {
				String nameAndAddress = MX_To_MTPartyNameAndAddressLEI2(party);
				if (ID != null || IBAN != null) {
					String identifier = MX_To_MTAccount(cash);
					return identifier + "\n" + nameAndAddress;
				}
			} else {
				String nameAndAddress = MX_To_MTPartyNameAndUnstructuredAddress(party).toString();
				if (ID != null || IBAN != null) {
					return MX_To_MTAccount(cash) + "\n" + nameAndAddress;
				}
				return nameAndAddress;
			}
		}

		if (Name != null) {
			String nameAndAddress = MX_To_MTPartyNameAndUnstructuredAddress(party);
			if (ID != null || IBAN != null) {
				return MX_To_MTAccount(cash) + "\n" + nameAndAddress;
			}
			return nameAndAddress;
		}

		return "";
	}

	public String convert_59aCove_Pacs009_001_08(List<String> list12) {
		String AnyBic = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/OrgId/AnyBIC");
		String IBAN = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAcct/Id/IBAN");
		String ID = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAcct/Id/Othr/Id");
		String Ctry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/Ctry");

		String Name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Nm");

		String townName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/PstlAdr/SubDept");

		List<String> partyIdentifierOrgIdOthrId = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/OrgId/Othr/Id");
		List<String> partyIdentifierOrgIdOthrIssuer = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/OrgId/Othr/Issr");
		List<String> partyIdentifierOrgIdCD = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/OrgId/Othr/SchmeNm/Cd");
		List<String> partyIdentifierPrvtIdOthrId = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/PrvtId/Othr/Id");
		List<String> partyIdentifierPrvtIdOthrIssuer = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/PrvtId/Othr/Issr");
		List<String> partyIdentifierPrvtIdCD = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/PrvtId/Othr/SchmeNm/Cd");
		String partyIdentifierOrgIdLEI = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/OrgId/LEI");
		String Citybirth = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/PrvtId/DtAndPlcOfBirth/CityOfBirth");
		String BirthDate = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/Cdtr/Id/PrvtId/DtAndPlcOfBirth/BirthDt");

		PartyIdentification135 party = new PartyIdentification135();
		party.setNm(Name);
		Party38Choice partyChoice = new Party38Choice();
		OrganisationIdentification29 orgId = new OrganisationIdentification29();
		orgId.setLei(partyIdentifierOrgIdLEI);
		int mxSize = 0;
		if (partyIdentifierOrgIdOthrId != null)
			mxSize = partyIdentifierOrgIdOthrId.size();
		if (partyIdentifierOrgIdOthrIssuer != null)
			mxSize = Math.max(mxSize, partyIdentifierOrgIdOthrIssuer.size());
		if (partyIdentifierOrgIdCD != null)
			mxSize = Math.max(mxSize, partyIdentifierOrgIdCD.size());
		List<GenericOrganisationIdentification1> listOrgIds = null;
		if (mxSize > 0)
			listOrgIds = new ArrayList<>();
		for (int i = 0; i < mxSize; i++) {
			GenericOrganisationIdentification1 gen = new GenericOrganisationIdentification1();

			if (partyIdentifierOrgIdOthrId != null && i < partyIdentifierOrgIdOthrId.size())
				gen.setId(partyIdentifierOrgIdOthrId.get(i));
			if (partyIdentifierOrgIdOthrIssuer != null && i < partyIdentifierOrgIdOthrIssuer.size())
				gen.setIssr(partyIdentifierOrgIdOthrIssuer.get(i));
			if (partyIdentifierOrgIdCD != null && i < partyIdentifierOrgIdCD.size())
				gen.setSchmeNm(new OrganisationIdentificationSchemeName1Choice(partyIdentifierOrgIdCD.get(i), null));

			listOrgIds.add(gen);
		}

		int mxSizeV2 = 0;

		if (partyIdentifierPrvtIdOthrId != null)
			mxSizeV2 = partyIdentifierPrvtIdOthrId.size();

		if (partyIdentifierPrvtIdOthrIssuer != null)
			mxSizeV2 = Math.max(mxSizeV2, partyIdentifierPrvtIdOthrIssuer.size());

		if (partyIdentifierPrvtIdCD != null)
			mxSizeV2 = Math.max(mxSizeV2, partyIdentifierPrvtIdCD.size());


		List<GenericPersonIdentification1> listPrvIds = null;
		if (mxSizeV2 > 0)
			listPrvIds = new ArrayList<>();

		for (int i = 0; i < mxSize; i++) {
			GenericPersonIdentification1 gen = new GenericPersonIdentification1();

			if (partyIdentifierPrvtIdOthrId != null && i < partyIdentifierPrvtIdOthrId.size())
				gen.setId(partyIdentifierPrvtIdOthrId.get(i));
			if (partyIdentifierPrvtIdOthrIssuer != null && i < partyIdentifierPrvtIdOthrIssuer.size())
				gen.setIssr(partyIdentifierPrvtIdOthrIssuer.get(i));
			if (partyIdentifierPrvtIdCD != null && i < partyIdentifierPrvtIdCD.size())
				gen.setSchmeNm(new PersonIdentificationSchemeName1Choice(partyIdentifierPrvtIdCD.get(i), null));

			listPrvIds.add(gen);
		}

		orgId.setAnyBIC(AnyBic);
		partyChoice.setOrgId(orgId);
		party.setId(partyChoice);
		orgId.setOthr(listOrgIds);

		PersonIdentification13 person = new PersonIdentification13();
		DateAndPlaceOfBirth1 date = null;
		if (BirthDate != null || Citybirth != null) {
			date = new DateAndPlaceOfBirth1();
			if (BirthDate != null) {
				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-mm-dd", Locale.ENGLISH);
				String dateInString = BirthDate;
				try {
					Date date2 = formatter.parse(dateInString);
					date.setBirthDt(date2);
				} catch (Exception e) {

				}
			}
			date.setCityOfBirth(Citybirth);
		}
		person.setOthr(listPrvIds);
		person.setDtAndPlcOfBirth(date);
		partyChoice.setPrvtId(person);

		CashAccount38 cash = null;
		if (ID != null || IBAN != null) {
			cash = new CashAccount38();
			AccountIdentification4Choice account = new AccountIdentification4Choice();
			account.setIban(IBAN);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(ID);
			account.setOthr(generic);
			cash.setId(account);
		}
		party.setPstlAdr(new PostalAddress24(department, subDepartment, streetName, buildingNumber, buildingName, floor, postBox, postCode, room, townLocationName, townName, districtName, countrySubDivision, Ctry, addressLine));

		if (AnyBic != null) {
			String ans = "";
			ans += MX_To_MTAnyBIC(party);
			if (IBAN != null || ID != null)
				ans = MX_To_MTAccount(cash) + "\n" + ans;
			return ans;
		}


		if (Ctry != null) {
			String nameAndAddress = MX_To_MTPartyNameAndAddressLEI1(party);
			String ans = "";
			if (ID != null || IBAN != null) {
				ans = MX_To_MTAccount(cash);
				return ans += "\n" + nameAndAddress;
			}

			return nameAndAddress;
		}

		if (addressLine != null) {
			boolean structured = MX_To_MTAddressLineType(party);
			if (structured) {
				String nameAndAddress = MX_To_MTPartyNameAndAddressLEI2(party);
				if (ID != null || IBAN != null) {
					String identifier = MX_To_MTAccount(cash);
					return identifier + "\n" + nameAndAddress;
				}
			} else {
				String nameAndAddress = MX_To_MTPartyNameAndUnstructuredAddress(party).toString();
				if (ID != null || IBAN != null) {
					return MX_To_MTAccount(cash) + "\n" + nameAndAddress;
				}
				return nameAndAddress;
			}
		}

		if (Name != null) {
			String nameAndAddress = MX_To_MTPartyNameAndUnstructuredAddress(party);
			if (ID != null || IBAN != null) {
				return MX_To_MTAccount(cash) + "\n" + nameAndAddress;
			}
			return nameAndAddress;
		}

		return "";
	}


	public String convert_52a_Pacs009_001_08(List<String> list12) {
		String BIC = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/DstrctNm");

		String Dept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/PstlAdr/Room");




		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/Dbtr/FinInstnId/ClrSysMmbId/MmbId");

		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");


		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);

		CashAccount38 cash = null;

		if (AccountIbanAcct != null || AccountOthrAcct != null || schmeNmCdAcct != null) {
			AccountIdentification4Choice account = null;
			account = new AccountIdentification4Choice();
			cash = new CashAccount38();
			account.setIban(AccountIbanAcct);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthrAcct);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCdAcct);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}


		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(pathClearingChannel, cash, pathAgentIn, false, false,
				false, pathOUt);
	}

	public String convert_52aCove_Pacs009_001_08(List<String> list12) {
		String BIC = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/DstrctNm");

		String Dept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/PstlAdr/Room");

		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgt/FinInstnId/ClrSysMmbId/MmbId");

		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgtAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgtAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/DbtrAgtAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");

		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);

		CashAccount38 cash = null;

		if (AccountIbanAcct != null || AccountOthrAcct != null || schmeNmCdAcct != null) {
			AccountIdentification4Choice account = null;
			account = new AccountIdentification4Choice();
			cash = new CashAccount38();
			account.setIban(AccountIbanAcct);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthrAcct);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCdAcct);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}


		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(null, cash, pathAgentIn, false, false,
				false, pathOUt);
	}


	public String convert_52a_Pacs008_001_08(List<String> list12) {

		String BIC = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/DstrctNm");

		String Dept = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/Room");




		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/ClrSysMmbId/MmbId");

		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgtAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgtAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgtAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");



		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);

		CashAccount38 cash = null;

		if (AccountIbanAcct != null || AccountOthrAcct != null || schmeNmCdAcct != null) {
			AccountIdentification4Choice account = null;
			account = new AccountIdentification4Choice();
			cash = new CashAccount38();
			account.setIban(AccountIbanAcct);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthrAcct);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCdAcct);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}


		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTStartingLineCharacter(MX_To_MTAgentGeneric(pathClearingChannel, cash, pathAgentIn, false, false,
				false, pathOUt));
	}


	public String convert_57a_Pacs008_001_08(List<String> list12) {

		String BIC = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/DstrctNm");

		String Dept = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Room");




		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/ClrSysMmbId/MmbId");

		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgtAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgtAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgtAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");



		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);

		CashAccount38 cash = null;

		if (AccountIbanAcct != null || AccountOthrAcct != null || schmeNmCdAcct != null) {
			AccountIdentification4Choice account = null;
			account = new AccountIdentification4Choice();
			cash = new CashAccount38();
			account.setIban(AccountIbanAcct);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthrAcct);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCdAcct);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}

		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTStartingLineCharacter(MX_To_MTAgentGeneric(pathClearingChannel, cash, pathAgentIn, true, true,
				true, pathOUt));
	}

	public String convert_57a_Pacs009_001_08(List<String> list12) {
		String BIC = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/DstrctNm");

		String Dept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Room");




		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/ClrSysMmbId/MmbId");

		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgtAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgtAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgtAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");

		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);

		CashAccount38 cash = null;

		if (AccountIbanAcct != null || AccountOthrAcct != null || schmeNmCdAcct != null) {
			AccountIdentification4Choice account = null;
			account = new AccountIdentification4Choice();
			cash = new CashAccount38();
			account.setIban(AccountIbanAcct);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthrAcct);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCdAcct);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}

		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(pathClearingChannel, cash, pathAgentIn, true, false,
				true, pathOUt);
	}

	public String convert_57aCove_Pacs009_001_08(List<String> list12) {
		String BIC = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/DstrctNm");

		String Dept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/PstlAdr/Room");

		System.out.println("IN CONV57A");
		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgt/FinInstnId/ClrSysMmbId/MmbId");

		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgtAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgtAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/CdtrAgtAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");
		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);

		CashAccount38 cash = null;

		if (AccountIbanAcct != null || AccountOthrAcct != null || schmeNmCdAcct != null) {
			AccountIdentification4Choice account = null;
			account = new AccountIdentification4Choice();
			cash = new CashAccount38();
			account.setIban(AccountIbanAcct);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthrAcct);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCdAcct);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}

		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(pathClearingChannel, cash, pathAgentIn, true, false,
				true, pathOUt);
	}


	public String convert_58a_Pacs009_001_08(List<String> list12) {
		String BIC = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/DstrctNm");

		String Dept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/PstlAdr/Room");




		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/Cdtr/FinInstnId/ClrSysMmbId/MmbId");

		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAcct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAcct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAcct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");

		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);

		CashAccount38 cash = null;

		if (AccountIbanAcct != null || AccountOthrAcct != null || schmeNmCdAcct != null) {
			AccountIdentification4Choice account = null;
			account = new AccountIdentification4Choice();
			cash = new CashAccount38();
			account.setIban(AccountIbanAcct);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthrAcct);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCdAcct);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}

		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(pathClearingChannel, cash, pathAgentIn, false, false,
				true, pathOUt);
	}

	public String convert_58a_Pacs004_001_09(List<String> list12) {
		String BIC = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/DstrctNm");

		String Dept = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Room");




		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/MmbId");

//     ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
//     pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);


		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(null, null, pathAgentIn, false, false,
				true, pathOUt);
	}


	public String convert_56a_Pacs008_001_08(List<String> list12) {
		String BIC = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/DstrctNm");
		String Dept = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Room");




		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/ClrSysMmbId/MmbId");

		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1Acct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1Acct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt1Acct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");



		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);

		CashAccount38 cash = null;

		if (AccountIbanAcct != null || AccountOthrAcct != null || schmeNmCdAcct != null) {
			AccountIdentification4Choice account = null;
			account = new AccountIdentification4Choice();
			cash = new CashAccount38();
			account.setIban(AccountIbanAcct);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthrAcct);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCdAcct);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}



		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTStartingLineCharacter(MX_To_MTAgentGeneric(pathClearingChannel, cash, pathAgentIn, false, true,
				true, pathOUt));
	}

	public String convert_56a_Pacs009_001_08(List<String> list12) {
		String BIC = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/ntrmyAgt1/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/DstrctNm");
		String Dept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/PstlAdr/Room");




		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1/FinInstnId/ClrSysMmbId/MmbId");

		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1Acct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1Acct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt1Acct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");



		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);

		CashAccount38 cash = null;

		if (AccountIbanAcct != null || AccountOthrAcct != null || schmeNmCdAcct != null) {
			AccountIdentification4Choice account = null;
			account = new AccountIdentification4Choice();
			cash = new CashAccount38();
			account.setIban(AccountIbanAcct);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthrAcct);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCdAcct);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}



		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(pathClearingChannel, cash, pathAgentIn, false, false,
				true, pathOUt);
	}

	public String convert_56aCove_Pacs009_001_08(List<String> list12) {
		String BIC = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/DstrctNm");
		String Dept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/PstlAdr/Room");


		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1/FinInstnId/ClrSysMmbId/MmbId");

		String AccountIbanAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1Acct/Id/IBAN");
		String AccountOthrAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1Acct/Id/Othr/Id");
		String schmeNmCdAcct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt1Acct/Id/Othr/SchmeNm/Cd");
		String clrChannel = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/ClrChanl");


		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		pathClearingChannel.setClrChanl(clrChannel);
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);

		CashAccount38 cash = null;

		if (AccountIbanAcct != null || AccountOthrAcct != null || schmeNmCdAcct != null) {
			AccountIdentification4Choice account = null;
			account = new AccountIdentification4Choice();
			cash = new CashAccount38();
			account.setIban(AccountIbanAcct);
			GenericAccountIdentification1 generic = new GenericAccountIdentification1();
			generic.setId(AccountOthrAcct);
			AccountSchemeName1Choice scheme = new AccountSchemeName1Choice();
			scheme.setCd(schmeNmCdAcct);
			generic.setSchmeNm(scheme);
			account.setOthr(generic);
			cash.setId(account);
		}



		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(null, cash, pathAgentIn, false, true,
				false, pathOUt);
	}


	public String convert_50A_Pacs004_001_09(List<String> list12) {
		String Bic = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/Id/OrgId/AnyBIC");

		if (Bic != null)
			return Bic;
		return "";
	}
	public String convert_53b(List<String> list12) {
		String sttlmMtd = getValueByPath(list12, "Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmMtd");
		String sttlmAcctIBAN = getValueByPath(list12, "Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/IBAN");
		String sttlmAcctId = getValueByPath(list12, "Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/Id");
		String sttlmAcctSchmeNmCd = getValueByPath(list12, "Envelope/Document/PmtRtr/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/SchmeNm/Cd");

		// Initialize all nested objects before setting properties
		CashAccount38 mxSettlementAccount = new CashAccount38();
		AccountIdentification4Choice accountIdChoice = new AccountIdentification4Choice();

		// Set IBAN if present
		Optional.ofNullable(sttlmAcctIBAN).ifPresent(accountIdChoice::setIban);

		// Populate 'Other' identification if data exists
		if (sttlmAcctId != null || sttlmAcctSchmeNmCd != null) {
			GenericAccountIdentification1 otherId = new GenericAccountIdentification1();
			Optional.ofNullable(sttlmAcctId).ifPresent(otherId::setId);

			if (sttlmAcctSchmeNmCd != null) {
				AccountSchemeName1Choice schmeNm = new AccountSchemeName1Choice();
				schmeNm.setCd(sttlmAcctSchmeNmCd);
				otherId.setSchmeNm(schmeNm);
			}
			accountIdChoice.setOthr(otherId);
		}

		// Set the AccountIdentification4Choice to the CashAccount38 object
		// only if it has meaningful data (e.g., IBAN or Other ID is set).
		boolean isAccountPresent = Optional.ofNullable(accountIdChoice.getIban()).isPresent()
				|| Optional.ofNullable(accountIdChoice.getOthr()).map(GenericAccountIdentification1::getId).isPresent();

		if (isAccountPresent) {
			mxSettlementAccount.setId(accountIdChoice);
		} else {
			// If no account identification (IBAN or Other) is present,
			// then mxSettlementAccount might not be valid for conversion.
			// You might want to log a warning or return null early here
			// if an account is mandatory for this field.
			System.err.println("Warning: No valid account identification found for 53b settlement account.");
			// In some cases, if the account is truly optional, you might proceed with a
			// null mxSettlementAccount
			// and let MX_To_MTSettlementAccount handle it, but it's often better to prevent
			// errors early.
			// For now, we'll proceed and let MX_To_MTSettlementAccount potentially return
			// null.
		}

		// Call MX_To_MTSettlementAccount with both the method and the account
		return MX_To_MTSettlementAccount(sttlmMtd, mxSettlementAccount);
	}





	public String function_TR001(List<String> list12) {
		String msgid = getValueByPath(list12, "Envelope/Document/FIToFIPmtStsRpt/GrpHdr/MsgId");
		String msgid2 = getValueByPath(list12, "Envelope/Document/PmtRtr/GrpHdr/MsgId");

		if (msgid != null) {

			if (msgid.length() > 16) {
				msgid = msgid.substring(0, 15) + "+";
			}

			if (!msgid.matches("(/.*)|(.*/)|(.*//.*)")) {
				return msgid;
			} else {
				return "NOTPROVIDED";
			}
		} else if (msgid2 != null) {
			if (msgid2.length() > 16) {
				msgid2 = msgid2.substring(0, 15) + "+";
			}

			if (!msgid2.matches("(/.*)|(.*/)|(.*//.*)")) {
				return msgid2;
			} else {
				return "NOTPROVIDED";
			}
		} else {
			return null;
		}
	}



	public static String MX_To_MTDateTimeOffset(String MXDateTime) {
		String MxDate = MXDateTime.substring(0, 10);
		String MXTimeOffset = MXDateTime.substring(11);
		String MTDate = MX_To_MTDate(MxDate);
		String MTTimeOffset = MX_To_MTTimeOffset(MXTimeOffset);
		return MTDate + "\n" + MTTimeOffset;
	}

	public static String MX_To_MTTimeOffset(String MXTimeOffset) {
		String MTTime = MXTimeOffset.substring(0, 5);
		String temp = "";
		for (int i = 0; i < MTTime.length(); i++)
			if (MTTime.charAt(i) != ':')
				temp += MTTime.charAt(i);

		MTTime = temp;
		String MTOffset = MXTimeOffset.substring(9, 14);
		temp = "";
		for (int i = 0; i < MTOffset.length(); i++)
			if (MTOffset.charAt(i) != ':')
				temp += MTOffset.charAt(i);

		MTOffset = temp;

		String MTOffsetSign = MXTimeOffset.substring(8, 9);

		return MTTime + MTOffsetSign + MTOffset;

	}

	public String function_TR006(List<String> list12) {
		String OrgEndToEndIdentification = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/OrgnlEndToEndId");

		if (OrgEndToEndIdentification.length() > 16) {
			OrgEndToEndIdentification = OrgEndToEndIdentification.substring(1, 15) + "+";
		}
		if (OrgEndToEndIdentification != null && !OrgEndToEndIdentification.matches("(/.*)|(.*/)|(.*//.*)")) {
			return OrgEndToEndIdentification;
		} else {
			return "NOTPROVIDED";
		}

	}

	public String convert_21_Pacs_004_001_09(List<String> list12) {
		String EndToEndId = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/OrgnlEndToEndId");
		if (EndToEndId.length() > 16) {
			EndToEndId = EndToEndId.substring(0, 15) + "+";
		}

		if (!EndToEndId.matches("(/.*)|(.*/)|(.*//.*)")) {
			return EndToEndId;
		} else {
			return "NOTPROVIDED";
		}
	}

	public String convert_21_Pacs_009_001_08(List<String> list12) {
		String EndToEndId = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtId/EndToEndId");
		if (EndToEndId.length() > 16) {
			EndToEndId = EndToEndId.substring(0, 15) + "+";
		}

		if (!EndToEndId.matches("(/.*)|(.*/)|(.*//.*)")) {
			return EndToEndId;
		} else {
			return "NOTPROVIDED";
		}
	}



	public String function_TR005(List<String> list12) {
		String SNDTIME = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/SttlmTmIndctn/DbtDtTm");
		String RNCTIME = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/SttlmTmIndctn/CdtDtTm");

		String result = null;
		if (SNDTIME != null) {
			result = "/SNDTIME/" + MX_To_MTDateTimeOffset(SNDTIME);
			return result;
		}

		if (RNCTIME != null) {
			result = "/RNCTIME/" + MX_To_MTDateTimeOffset(RNCTIME);
			return result;
		}
		return "SNDTIME et RNCTIME non disponible";
	}


	public String convert_33b_Pacs004_001_09(List<String> list12) {
//     update by mortadha
		String RtrdIntrBkSttlmAmt = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrdIntrBkSttlmAmt");
		String BICFIFrom = getValueByPath(list12, "Envelope/AppHdr/Fr/FIId/FinInstnId/BICFI");
		String BICFITo = getValueByPath(list12, "Envelope/AppHdr/To/FIId/FinInstnId/BICFI");
		String RtrdInstdAmt = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrdInstdAmt");
		List<String> MXEUCountryList =  List.of("AD", "AT", "BE", "BG", "BV", "CH", "CY", "CZ", "DE", "DK", "ES", "EE", "FI", "FR", "GB", "GF", "GI", "GP", "GR", "HU", "IE", "IS", "IT", "LI", "LT", "LU", "LV", "MC", "MQ", "MT", "NL", "NO", "PL", "PM", "PT", "RE", "RO", "SE", "SI", "SJ", "SK", "SM", "TF", "VA");
		if (RtrdInstdAmt == null && MXEUCountryList.contains(BICFIFrom.substring(4, 6)) && MXEUCountryList.contains(BICFITo.substring(4, 6))) {
			ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
			amount.setAmount(new BigDecimal((RtrdIntrBkSttlmAmt.split("--")[0])));
			amount.setCurrency(RtrdIntrBkSttlmAmt.split("--")[1]);
			CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
			return obj.getCurrency() + obj.getFormattedAmount();
		} else if (RtrdInstdAmt != null) {
			ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
			amount.setAmount(new BigDecimal((RtrdInstdAmt.split("--")[0])));
			amount.setCurrency(RtrdInstdAmt.split("--")[1]);
			CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
			return obj.getCurrency() + obj.getFormattedAmount();
		}
		return null;
	}

	public String convert_33b_Pacs_008_001_01(List<String> list12) {
		String RtrdIntrBkSttlmAmt = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstdAmt");
		String BICFIFrom = getValueByPath(list12, "Envelope/AppHdr/Fr/FIId/FinInstnId/BICFI");
		String BICFITo = getValueByPath(list12, "Envelope/AppHdr/To/FIId/FinInstnId/BICFI");
		String RtrdInstdAmt = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrBkSttlmAmt");
		List<String> MXEUCountryList =  List.of("AD", "AT", "BE", "BG", "BV", "CH", "CY", "CZ", "DE", "DK", "ES", "EE", "FI", "FR", "GB", "GF", "GI", "GP", "GR", "HU", "IE", "IS", "IT", "LI", "LT", "LU", "LV", "MC", "MQ", "MT", "NL", "NO", "PL", "PM", "PT", "RE", "RO", "SE", "SI", "SJ", "SK", "SM", "TF", "VA");
		if (RtrdIntrBkSttlmAmt == null && MXEUCountryList.contains(BICFIFrom.substring(4, 6)) && MXEUCountryList.contains(BICFITo.substring(4, 6))) {
			ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
			amount.setAmount(new BigDecimal((RtrdInstdAmt.split("--")[0])));
			amount.setCurrency(RtrdInstdAmt.split("--")[1]);
			CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
			return obj.getCurrency() + obj.getFormattedAmount();
		} else {
			ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
			amount.setAmount(new BigDecimal((RtrdIntrBkSttlmAmt.split("--")[0])));
			amount.setCurrency(RtrdIntrBkSttlmAmt.split("--")[1]);
			CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
			return obj.getCurrency() + obj.getFormattedAmount();
		}
	}

	public String convert_33bCove_Pacs_009_001_01(List<String> list12) {
		String RtrdIntrBkSttlmAmt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/InstdAmt");
		ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
		amount.setAmount(new BigDecimal((RtrdIntrBkSttlmAmt.split("--")[0])));
		amount.setCurrency(RtrdIntrBkSttlmAmt.split("--")[1]);
		CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
		return obj.getCurrency() + obj.getFormattedAmount();
	}


	public String convert_36(List<String> list12) {
		String XchgRate = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/XchgRate");
		return MX_To_MTRate(XchgRate);
	}

	public String convert_36_Pacs_008_001_08(List<String> list12) {
		String XchgRate = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/XchgRate");
		return MX_To_MTRate(XchgRate);
	}

	public String convert_77B(List<String> list12) {
		String CountryOfResCdtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/CtryOfRes");
		String CountryOfResDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Pty/CtryOfRes");

		if (CountryOfResCdtr != null) {
			return "/BENEFRES/" + CountryOfResCdtr;
		}
		return "/ORDERRES/" + CountryOfResDbtr;
	}

	public String convert_77B_Pacs_008_001_08(List<String> list12) {
		List<String> codes = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/RgltryRptg/Dtls/Cd");
		List<String> tps = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/RgltryRptg/Dtls/Tp");
		List<String> infos = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/RgltryRptg/Dtls/Inf");

		String CtryOfResCrdtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/CtryOfRes");
		String CtryOfResDbtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/CtryOfRes");

		PartyIdentification135 Cdtr = null;
		if (CtryOfResCrdtr != null) {
			Cdtr = new PartyIdentification135();
			Cdtr.setCtryOfRes(CtryOfResCrdtr);
		}
		PartyIdentification135 Dbtr = null;
		if (CtryOfResDbtr != null) {
			Dbtr = new PartyIdentification135();
			Dbtr.setCtryOfRes(CtryOfResDbtr);
		}

		RegulatoryReporting3 list = new RegulatoryReporting3();
		int size = 0;
		if (codes != null)
			size = codes.size();
		if (tps != null)
			size = Math.max(size, tps.size());
		if (infos != null)
			size = Math.max(size, infos.size());

		for (int i = 0; i < size; i++) {
			StructuredRegulatoryReporting3 structured = new StructuredRegulatoryReporting3();
			if (codes != null && i < codes.size()) {
				structured.setCd(codes.get(i));
			}
			if (tps != null && i < tps.size())
				structured.setTp(tps.get(i));
//        if (infos != null && i < infos.size())
//           structured.setInf();
		}
		return null;
	}

	public String convert_77B_Pacs_008_001_08(List<String> list12, List<RegulatoryReporting3> reportings) {
		String CtryOfResCrdtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Cdtr/CtryOfRes");
		String CtryOfResDbtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Dbtr/CtryOfRes");

		PartyIdentification135 Cdtr = null;
		if (CtryOfResCrdtr != null) {
			Cdtr = new PartyIdentification135();
			Cdtr.setCtryOfRes(CtryOfResCrdtr);
		}
		PartyIdentification135 Dbtr = null;
		if (CtryOfResDbtr != null) {
			Dbtr = new PartyIdentification135();
			Dbtr.setCtryOfRes(CtryOfResDbtr);
		}
		MX_To_MTRegulatoryReporting2(reportings, Dbtr, Cdtr);
		return null;
	}


	public String convert_71A(List<String> list12) {
		String ChrgBr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/ChrgBr");
		if (ChrgBr.equals("CRED"))
			return "BEN";
		if (ChrgBr.equals("DEBT"))
			return "OUR";
		if (ChrgBr.equals("SHAR"))
			return "SHA";
		return "";
	}


	public String convert_71A_Pacs_008_001_08(List<String> list12) {
		String ChrgBr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/ChrgBr");
		if (ChrgBr.equals("CRED"))
			return "BEN";
		if (ChrgBr.equals("DEBT"))
			return "OUR";
		if (ChrgBr.equals("SHAR"))
			return "SHA";
		return "";
	}

	public String convert_72_Pacs_004_001_09(List<String> list12) {
		String MREF = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/OrgnlInstrId");
		String TREF = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/OrgnlEndToEndId");
		String CHGS = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/ChrgsInf/Amt");
//     String Name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/ChrgsInf/Agt/FinInstnId/Nm");
//     List<String> AdressLine = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/ChrgsInf/Agt/FinInstnId/PstlAdr/AdrLine");
		String reasonCd = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrRsnInf/Rsn/Cd");
		String TEXT = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrRsnInf/AddtlInf");
		List<String> AddtlInf = List.of(TEXT.split("\n"));
		PaymentReturnReason6 payment1 = new PaymentReturnReason6();
		payment1.setAddtlInf(AddtlInf);
		ReturnReason5Choice rsn = new ReturnReason5Choice();
		rsn.setCd(reasonCd);
		payment1.setRsn(rsn);
//     PartyIdentification135 party = new PartyIdentification135();
//     party.setNm(Name);
//     PostalAddress24 Pstl = new PostalAddress24();
//     Pstl.setAdrLine(AdressLine);
//     party.setPstlAdr(Pstl);
//     payment1.setOrgtr(party);


		PaymentTransaction112 payment2 = new PaymentTransaction112();
		payment2.setOrgnlInstrId(MREF);
		payment2.setOrgnlEndToEndId(TREF);
		List<Charges7> charges7List = new ArrayList<>();
		Charges7 charges7 = new Charges7();
		CBPR_Amount Amt = new CBPR_Amount();
		Amt.setAmt(new BigDecimal(CHGS.split("--")[0]));
		Amt.setCcy(CHGS.split("--")[1]);
		charges7.setAmt(Amt);
		charges7List.add(charges7);
		payment2.setChrgsInf(charges7List);
		return MX_To_MT72RETN(payment1, payment2, "MT2");
	}

	public String convert_72(List<String> list12) {
		String MREF = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/OrgnlInstrId");
		String TREF = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/OrgnlEndToEndId");
		String CHGS = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/ChrgsInf/Amt");
		String Name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/ChrgsInf/Agt/FinInstnId/Nm");
		List<String> AdressLine = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/ChrgsInf/Agt/FinInstnId/PstlAdr/AdrLine");
		String reasonCd = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrRsnInf/Rsn/Cd");
		List<String> AddtlInf = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrRsnInf/AddtlInf");
//     List<String> AddtlInf = null;
//     List.of(TEXT.split("\n"));
		PaymentReturnReason6 payment1 = new PaymentReturnReason6();
		payment1.setAddtlInf(AddtlInf);
		ReturnReason5Choice rsn = new ReturnReason5Choice();
		rsn.setCd(reasonCd);
		payment1.setRsn(rsn);
		PartyIdentification135 party = new PartyIdentification135();
		party.setNm(Name);
		PostalAddress24 Pstl = new PostalAddress24();
		Pstl.setAdrLine(AdressLine);
		party.setPstlAdr(Pstl);
		payment1.setOrgtr(party);


		PaymentTransaction112 payment2 = new PaymentTransaction112();
		payment2.setOrgnlInstrId(MREF);
		payment2.setOrgnlEndToEndId(TREF);
		List<Charges7> charges7List = new ArrayList<>();
		Charges7 charges7 = null;
		CBPR_Amount Amt = null;
		if (CHGS != null) {
			Amt = new CBPR_Amount();
			charges7 = new Charges7();
			Amt.setAmt(new BigDecimal(CHGS.split("--")[0]));
			Amt.setCcy(CHGS.split("--")[1]);
			charges7.setAmt(Amt);
		}
		charges7List.add(charges7);
		payment2.setChrgsInf(charges7List);
		return MX_To_MT72RETN(payment1, payment2, "MT1");
	}


	public String convert_70_Pacs004_001_09(List<String> list12) {
		String NmDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtDbtr/Nm");
		String countryDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtDbtr/PstlAdr/Ctry");
		String townNameDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtDbtr/PstlAdr/TwnNm");
		String IdDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtDbtr/Id/OrgId/Othr/Id");
		String AnyBicDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtDbtr/Id/OrgId/AnyBic");
		if (IdDbtr == null) {
			IdDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtDbtr/Id/PrvtId/Othr/Id");
//        AnyBicDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtDbtr/Id/PrvtId/AnyBic");
		}


		String NmCdtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtCdtr/Nm");
		String countryCdtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtCdtr/PstlAdr/Ctry");
		String townNameCdtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtCdtr/PstlAdr/TwnNm");
		String IdCdtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtCdtr/Id/OrgId/Othr/Id");
		String AnyBicCdtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmCdtr/Id/OrgId/AnyBIC");
		if (IdCdtr == null) {
			IdCdtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtCdtr/Id/PrvtId/Othr/Id");
//        AnyBicCdtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/UltmtCdtr/Id/PrvtId/AnyBic");
		}

		PartyIdentification135 MXReturnUltimateCreditor = new PartyIdentification135();
		MXReturnUltimateCreditor.setNm(NmCdtr);
		PostalAddress24 PstlAdrCdtr = new PostalAddress24();
		PstlAdrCdtr.setCtry(countryCdtr);
		PstlAdrCdtr.setTwnNm(townNameCdtr);

		MXReturnUltimateCreditor.setPstlAdr(PstlAdrCdtr);
		Party38Choice partyCdtr = new Party38Choice();
		OrganisationIdentification29 orgCdtr = new OrganisationIdentification29();
		orgCdtr.setAnyBIC(AnyBicCdtr);
		List<GenericOrganisationIdentification1> listCdtr = new ArrayList<>();
		GenericOrganisationIdentification1 genericCdtr = new GenericOrganisationIdentification1();
		genericCdtr.setId(IdCdtr);
		listCdtr.add(genericCdtr);
		orgCdtr.setOthr(listCdtr);
		partyCdtr.setOrgId(orgCdtr);
		MXReturnUltimateCreditor.setId(partyCdtr);



		PartyIdentification135 MXReturnUltimateDebtor = new PartyIdentification135();
		MXReturnUltimateDebtor.setNm(NmDbtr);
		PostalAddress24 PstlAdrDbtr = new PostalAddress24();
		PstlAdrDbtr.setCtry(countryDbtr);
		PstlAdrDbtr.setTwnNm(townNameDbtr);

		MXReturnUltimateDebtor.setPstlAdr(PstlAdrDbtr);
		Party38Choice partyDbtr = new Party38Choice();
		OrganisationIdentification29 orgDbtr = new OrganisationIdentification29();
		orgCdtr.setAnyBIC(AnyBicDbtr);
		List<GenericOrganisationIdentification1> listDbtr = new ArrayList<>();
		GenericOrganisationIdentification1 genericDbtr = new GenericOrganisationIdentification1();
		genericDbtr.setId(IdDbtr);
		listDbtr.add(genericDbtr);
		orgDbtr.setOthr(listDbtr);
		partyDbtr.setOrgId(orgDbtr);
		MXReturnUltimateDebtor.setId(partyDbtr);


		return MX_To_MTRemittanceInformation2(MXReturnUltimateCreditor, MXReturnUltimateDebtor);


	}

	public String convert_70_Pacs009_001_08Cove(List<String> list12) {
		String EndToEndId = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtId/EndToEndId");
		String mxRemittanceId = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/RltdRmtInf/RmtId");
		String unstructured = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/RmtInf/Ustrd");
		String PurpCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Purp/Cd");
		String PurpPrtry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Purp/Prtry");
		String NmDbtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtDbtr/Nm");
		String countryDbtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtDbtr/PstlAdr/Ctry");
		String townNameDbtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtDbtr/PstlAdr/TwnNm");
		String IdDbtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtDbtr/Id/OrgId/Othr/Id");
		String AnyBicDbtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtDbtr/Id/OrgId/AnyBIC");
		List<String> relatedId = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/RltdRmtInf/RmtId");
		List<String> related = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/RltdRmtInf/RmtLctnDtls/Mtd");
		if (IdDbtr == null) {
			IdDbtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtDbtr/Id/PrvtId/Othr/Id");
// AnyBicDbtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtDbtr/Id/PrvtId/AnyBIC");
		}


		String NmCdtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtCdtr/Nm");
		String countryCdtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtCdtr/PstlAdr/Ctry");
		String townNameCdtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtCdtr/PstlAdr/TwnNm");
		String IdCdtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtCdtr/Id/OrgId/Othr/Id");
		String AnyBicCdtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtCdtr/Id/OrgId/AnyBIC");
		if (IdCdtr == null) {
			IdCdtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtCdtr/Id/PrvtId/Othr/Id");
// AnyBicCdtr = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/UltmtCdtr/Id/PrvtId/AnyBIC");
		}

		String categoryPurposeCd = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Cd");
		String categoryPurposePrtry = getValueByPath(list12,
				"Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Prtry");

		CategoryPurpose1Choice categoryPurpose = null;
		if (categoryPurpose != null || categoryPurpose != null) {
			categoryPurpose = new CategoryPurpose1Choice();
			Optional.ofNullable(categoryPurposeCd).ifPresent(categoryPurpose::setCd);
			Optional.ofNullable(categoryPurposePrtry).ifPresent(categoryPurpose::setPrtry);
		}
		PartyIdentification135 MXReturnUltimateCreditor = null;
		if (NmCdtr != null || countryCdtr != null) {
			MXReturnUltimateCreditor = new PartyIdentification135();
			MXReturnUltimateCreditor.setNm(NmCdtr);
			PostalAddress24 PstlAdrCdtr = new PostalAddress24();
			PstlAdrCdtr.setCtry(countryCdtr);
			PstlAdrCdtr.setTwnNm(townNameCdtr);
			MXReturnUltimateCreditor.setPstlAdr(PstlAdrCdtr);
		}
		Party38Choice partyCdtr = null;
		OrganisationIdentification29 orgCdtr = null;
		if (AnyBicCdtr != null || IdCdtr != null) {
			if (MXReturnUltimateCreditor == null)
				MXReturnUltimateCreditor = new PartyIdentification135();
			orgCdtr = new OrganisationIdentification29();
			orgCdtr.setAnyBIC(AnyBicCdtr);
			partyCdtr = new Party38Choice();
			List<GenericOrganisationIdentification1> listCdtr = new ArrayList<>();
			GenericOrganisationIdentification1 genericCdtr = new GenericOrganisationIdentification1();
			genericCdtr.setId(IdCdtr);
			listCdtr.add(genericCdtr);
			orgCdtr.setOthr(listCdtr);
			partyCdtr.setOrgId(orgCdtr);
			MXReturnUltimateCreditor.setId(partyCdtr);
		}

		PartyIdentification135 MXReturnUltimateDebtor = null;
		if (NmDbtr != null || countryDbtr != null || townNameDbtr != null) {
			MXReturnUltimateDebtor = new PartyIdentification135();
			MXReturnUltimateDebtor.setNm(NmDbtr);
			PostalAddress24 PstlAdrDbtr = new PostalAddress24();
			PstlAdrDbtr.setCtry(countryDbtr);
			PstlAdrDbtr.setTwnNm(townNameDbtr);
			MXReturnUltimateDebtor.setPstlAdr(PstlAdrDbtr);
		}

		Party38Choice partyDbtr = null;
		if (AnyBicDbtr != null || IdDbtr != null) {
			partyDbtr = new Party38Choice();
			if (MXReturnUltimateDebtor == null)
				MXReturnUltimateDebtor = new PartyIdentification135();
			OrganisationIdentification29 orgDbtr = new OrganisationIdentification29();
			orgDbtr.setAnyBIC(AnyBicDbtr);
			List<GenericOrganisationIdentification1> listDbtr = new ArrayList<>();
			GenericOrganisationIdentification1 genericDbtr = new GenericOrganisationIdentification1();
			genericDbtr.setId(IdDbtr);
			listDbtr.add(genericDbtr);
			orgDbtr.setOthr(listDbtr);
			partyDbtr.setOrgId(orgDbtr);
			MXReturnUltimateDebtor.setId(partyDbtr);
		}
		RemittanceInformation16 remittanceInfo = null;
		if (unstructured != null) {
			remittanceInfo = new RemittanceInformation16();
			remittanceInfo.setUstrd(unstructured);
		}

		Purpose2Choice purpose = null;
		if (PurpCd != null || PurpPrtry != null) {
			purpose = new Purpose2Choice();
			purpose.setCd(PurpCd);
			purpose.setPrtry(PurpPrtry);
		}

		return MX_To_MTRemittanceInformation(null, MXReturnUltimateCreditor, MXReturnUltimateDebtor, mxRemittanceId, remittanceInfo, purpose, relatedId, related);
	}

	public String convert_71F(List<String> list12) {
		String ChrgBr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/ChrgBr");
		List<String> Amt = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/ChrgsInf/Amt");
		String RtrdInstdAmt = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrdIntrBkSttlmAmt");
		if (ChrgBr == null || ChrgBr.equals("CRED") || ChrgBr.equals("SHAR")) {
			if (Amt.get(0).split("--")[1].equals(RtrdInstdAmt.split("--")[1])) {
				return null;
			}
			String ans = "";
			for (int i = 0; i < Amt.size(); i++) {
				ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
				amount.setAmount(new BigDecimal(Amt.get(i).split("--")[0]));
				amount.setCurrency(Amt.get(i).split("--")[1]);
				CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
				if (!ans.isEmpty())
					ans += "\n";
				ans += obj.getCurrency() + obj.getFormattedAmount();
			}
			return ans;
		}
		return "";
	}

	public String convert_71F_Pacs_008_001_08(List<String> list12) {
		String ChrgBr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/ChrgBr");
		List<String> Amt = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/ChrgsInf/Amt");
		if (ChrgBr == null || ChrgBr.equals("CRED") || ChrgBr.equals("SHAR")) {
			String ans = "";
			for (int i = 0; i < Amt.size(); i++) {
				ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
				amount.setAmount(new BigDecimal(Amt.get(i).split("--")[0]));
				amount.setCurrency(Amt.get(i).split("--")[1]);
				CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
				if (!ans.isEmpty())
					ans += "\n";
				ans += obj.getCurrency() + obj.getFormattedAmount();
				return ans;
			}
		}
		return null;
	}

	public String convert_71G(List<String> list12) {
		String ChrgBr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/ChrgBr");
		List<String> Amt = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/ChrgsInf/Amt");

		if (ChrgBr == null || ChrgBr.equals("CRED") || ChrgBr.equals("SHAR")) {

			BigDecimal big = new BigDecimal("0");
			for (int i = 0; i < Amt.size(); i++) {
				if (!Amt.get(i).split("--")[1].equals(Amt.get(0).split("--")[1]))
					return null;
				big = big.add(new BigDecimal(Amt.get(i).split("--")[0]));
			}
			if (big.toString().length() > 15)
				return null;
			ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
			amount.setAmount(big);
			amount.setCurrency(Amt.get(0).split("--")[1]);
			CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
			return obj.getCurrency() + obj.getFormattedAmount();
		}
		return "";
	}

	public String convert_71G_Pacs_008_001_08(List<String> list12) {
		String ChrgBr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/ChrgBr");
		List<String> Amt = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/ChrgsInf/Amt");
		String IntrBkSttlmAmt = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrBkSttlmAmt");

		if (ChrgBr != null && ChrgBr.equals("DEBT") ) {
			BigDecimal big = new BigDecimal("0");
			for (int i = 0; i < Amt.size(); i++) {
				if (!Amt.get(i).split("--")[1].equals(Amt.get(0).split("--")[1]))
					return null;
				big = big.add(new BigDecimal(Amt.get(i).split("--")[0]));
			}
			if (big.toString().length() > 15)
				return null;
//        POSTC006
			if (!Amt.get(0).split("--")[1].equals(IntrBkSttlmAmt.split("--")[1]))
				return null;
			ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
			amount.setAmount(big);
			amount.setCurrency(Amt.get(0).split("--")[1]);
			CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
			return obj.getCurrency() + obj.getFormattedAmount();
		}
		return "";
	}

	public String convert_32A(List<String> list12) {
		String MXDate = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/IntrBkSttlmDt");
		String RtrdInstdAmt = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrdIntrBkSttlmAmt");
		ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
		amount.setCurrency(RtrdInstdAmt.split("--")[1]);
		amount.setAmount(new BigDecimal((RtrdInstdAmt.split("--")[0])));
		CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
		String MtDate = MX_To_MTDate(MXDate).substring(2, 6);
		return MtDate + obj.getCurrency() + obj.getFormattedAmount();
	}

	public String convert_32A_Pacs_004_001_09(List<String> list12) {
		String MXDate = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/IntrBkSttlmDt");
		String RtrdInstdAmt = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrdIntrBkSttlmAmt");
		ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
		amount.setCurrency(RtrdInstdAmt.split("--")[1]);
		amount.setAmount(new BigDecimal((RtrdInstdAmt.split("--")[0])));
		CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
		String MtDate = MX_To_MTDate(MXDate).substring(2, 6);
		return MtDate + obj.getCurrency() + obj.getFormattedAmount();
	}

	public String convert_13C(List<String> list12) {
		String DebitDate = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/SttlmTmIndctn/DbtDtTm");
		String ans = "";
		if (DebitDate != null) {
			ans = "/SNDTIME/" + MX_To_MTDateTimeOffset(DebitDate);
			return ans;
		}

		String CreditDate = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/SttlmTmIndctn/CdtDtTm");

		if (CreditDate != null) {
			return "/RNCTIME/" + MX_To_MTDateTimeOffset(CreditDate);
		}
		return "";
	}

	public String convert_13C_Pacs_004_001_09(List<String> list12) {
		String DebitDate = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/SttlmTmIndctn/DbtDtTm");
		String ans = "";
		if (DebitDate != null) {
			ans = "/SNDTIME/" + MX_To_MTDateTimeOffset(DebitDate);
			return ans;
		}

		String CreditDate = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/SttlmTmIndctn/CdtDtTm");

		if (CreditDate != null) {
			return "/RNCTIME/" + MX_To_MTDateTimeOffset(CreditDate);
		}
		return null;
	}

	public String convert_13C_Pacs_009_001_08(List<String> list12) {
		String DebitDate = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/SttlmTmIndctn/DbtDtTm");
		String CreditDate = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/SttlmTmIndctn/CdtDtTm");
		String CLSTm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/SttlmTmReq/CLSTm");
		String TillTm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/SttlmTmReq/TillTm");
		String FrTm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/SttlmTmReq/FrTm");
		String RjctTm = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/SttlmTmReq/RjctTm");

		String ans = "";
		if (DebitDate != null) {
			ans = "/SNDTIME/" + MX_To_MTDateTimeOffset(DebitDate).split("\n")[1];
		}


		if (CreditDate != null) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += "/RNCTIME/" + MX_To_MTDateTimeOffset(CreditDate).split("\n")[1];
		}
		if (CLSTm != null) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += "/CLSTIME/" + MX_To_MTTimeOffset(CLSTm).split("\n")[1];
		}

		if (TillTm != null) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += "/TILTIME/" + MX_To_MTTimeOffset(TillTm).split("\n")[1];
		}

		if (FrTm != null) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += "/FROMTIME/" + MX_To_MTTimeOffset(FrTm).split("\n")[1];
		}
		if (RjctTm != null) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += "/REJTIME/" + MX_To_MTTimeOffset(RjctTm).split("\n")[1];
		}
		return ans;
	}

	public String convert_13C_Pacs_008_001_08(List<String> list12) {
		String DebitDate = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/SttlmTmIndctn/DbtDtTm");
		String CreditDate = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/SttlmTmIndctn/CdtDtTm");
		String CLSTm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/SttlmTmReq/CLSTm");
		String TillTm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/SttlmTmReq/TillTm");
		String FrTm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/SttlmTmReq/FrTm");
		String RjctTm = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/SttlmTmReq/RjctTm");

		String ans = "";
		if (DebitDate != null) {
			ans = "/SNDTIME/" + MX_To_MTDateTimeOffset(DebitDate).split("\n")[1];
		}


		if (CreditDate != null) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += "/RNCTIME/" + MX_To_MTDateTimeOffset(CreditDate).split("\n")[1];
		}
		if (CLSTm != null) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += "/CLSTIME/" + MX_To_MTTimeOffset(CLSTm);
		}

		if (TillTm != null) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += "/TILTIME/" + MX_To_MTTimeOffset(TillTm);
		}

		if (FrTm != null) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += "/FROMTIME/" + MX_To_MTTimeOffset(FrTm);
		}
		if (RjctTm != null) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += "/REJTIME/" + MX_To_MTTimeOffset(RjctTm);
		}
		return ans;
	}

	public String convert_52a_Pacs004_001_09(List<String> list12) {
		boolean IsAllowedOptionB = false;
		boolean IsAllowedOptionC = false;
		boolean IsAllowedClearingChannel = false;

		String BIC = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/AdrLine");

		String Ctry = getValueByPath(list12 , "Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/Ctry");

		String AccountIban = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAcct/Id/IBAN");
		String AccountOthr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAcct/Id/Othr/Id");
		String schmeNmCd = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAcct/Id/Othr/SchmeNm/Cd");
		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/ClrSysMmbId/MmbId");

		String townName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAgt/FinInstnId/SubDept");

		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		if (AccountOthr != null || schmeNmCd != null) {
			GenericAccountIdentification1 othrId = new GenericAccountIdentification1();
			if (AccountOthr != null) {
				othrId.setId(AccountOthr);
			}
			if (schmeNmCd != null) {
				AccountSchemeName1Choice schmeNm = new AccountSchemeName1Choice();
				schmeNm.setCd(schmeNmCd);
				othrId.setSchmeNm(schmeNm);
			}
			pathAccountIn.getId().setOthr(othrId);
		}

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setAdrLine(AddressLine);
		PstlAdr.setAdrLine(AddressLine);
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(townName);
		PstlAdr.setRoom(room);
		PstlAdr.setFlr(floor);
		PstlAdr.setDept(department);
		PstlAdr.setSubDept(subDepartment);
		PstlAdr.setPstBx(postBox);
		PstlAdr.setTwnLctnNm(townLocationName);
		PstlAdr.setDstrctNm(districtName);
		PstlAdr.setPstCd(postCode);
		PstlAdr.setBldgNm(buildingName);
		PstlAdr.setBldgNb(buildingNumber);
		PstlAdr.setStrtNm(streetName);
		PstlAdr.setTwnNm(townName);
		PstlAdr.setCtrySubDvsn(countrySubDivision);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);


		if (AccountIban != null) {
			pathAccountIn.getId().setIban(AccountIban);
		}

		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(pathClearingChannel, null, pathAgentIn, IsAllowedOptionB, IsAllowedOptionC, IsAllowedClearingChannel, pathOUt);
	}

	public String convert_52a_Pacs004_001_09V2(List<String> list12) {
		boolean IsAllowedOptionB = false;
		boolean IsAllowedOptionC = false;
		boolean IsAllowedClearingChannel = false;

		String BIC = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/AdrLine");

		String Ctry = getValueByPath(list12 , "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Ctry");

		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/ClrSysMmbId/MmbId");

		String townName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/SubDept");
		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());


		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setAdrLine(AddressLine);
		PstlAdr.setAdrLine(AddressLine);
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(townName);
		PstlAdr.setRoom(room);
		PstlAdr.setFlr(floor);
		PstlAdr.setDept(department);
		PstlAdr.setSubDept(subDepartment);
		PstlAdr.setPstBx(postBox);
		PstlAdr.setTwnLctnNm(townLocationName);
		PstlAdr.setDstrctNm(districtName);
		PstlAdr.setPstCd(postCode);
		PstlAdr.setBldgNm(buildingName);
		PstlAdr.setBldgNb(buildingNumber);
		PstlAdr.setStrtNm(streetName);
		PstlAdr.setTwnNm(townName);
		PstlAdr.setCtrySubDvsn(countrySubDivision);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);


		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(null, null, pathAgentIn, IsAllowedOptionB, IsAllowedOptionC, IsAllowedClearingChannel, pathOUt);
	}

	public String convert_56d(List<String> list12) {
		// Initialize flags, consider if these should be parameters or derived
		// internally
		boolean isAllowedOptionB = false;
		boolean isAllowedOptionC = false;
		boolean isAllowedClearingChannel = false;

		// --- Data Extraction (Readability Improvement) ---
		// Group related data extractions for better readability.
		// Use Optional to handle potential nulls from getValueByPath more gracefully,
		// although direct null checks are also used where appropriate for brevity in
		// setters.

		// Financial Institution Identification
		String bic = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/BICFI");

		// Clearing System Member Identification
		String clrSysMmbIdCd = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstInd/ClrSysMmbId/ClrSysId/Cd");
		String clrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstInd/ClrSysMmbId/MmbId");

		// Account Information
		String accountIban = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1Acct/Id/IBAN");
		String accountOthr = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1Acct/Id/Othr/Id");
		String schemeNmCd = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1Acct/Id/Othr/SchmeNm/Cd");

		// Postal Address
		String country = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/Ctry");
		String townName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/SubDept");

		// --- Object Instantiation and Population ---
		// Initialize objects once at the beginning of their respective sections.

		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code(); // No fields are set for this object in
		// your original code
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		// Financial Institution Identification
		FinancialInstitutionIdentification18 finInstnId = new FinancialInstitutionIdentification18();
		Optional.ofNullable(bic).ifPresent(finInstnId::setBICFI);

		// Clearing System Member Identification
		if (clrSysMmbIdCd != null || clrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			Optional.ofNullable(clrSysMmbIdMmbId).ifPresent(clrSysMmbId::setMmbId);

			if (clrSysMmbIdCd != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(clrSysMmbIdCd);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			finInstnId.setClrSysMmbId(clrSysMmbId);
		}

		// Postal Address
		PostalAddress24 postalAddress = new PostalAddress24();
		Optional.ofNullable(country).ifPresent(postalAddress::setCtry);
		Optional.ofNullable(townName).ifPresent(postalAddress::setTwnNm);
		Optional.ofNullable(postCode).ifPresent(postalAddress::setPstCd);
		Optional.ofNullable(countrySubDivision).ifPresent(postalAddress::setCtrySubDvsn);
		Optional.ofNullable(townLocationName).ifPresent(postalAddress::setTwnLctnNm);
		Optional.ofNullable(districtName).ifPresent(postalAddress::setDstrctNm);
		Optional.ofNullable(addressLine).filter(list -> !list.isEmpty()).ifPresent(postalAddress::setAdrLine);
		Optional.ofNullable(streetName).ifPresent(postalAddress::setStrtNm);
		Optional.ofNullable(buildingNumber).ifPresent(postalAddress::setBldgNb);
		Optional.ofNullable(buildingName).ifPresent(postalAddress::setBldgNm);
		Optional.ofNullable(floor).ifPresent(postalAddress::setFlr);
		Optional.ofNullable(postBox).ifPresent(postalAddress::setPstBx);
		Optional.ofNullable(room).ifPresent(postalAddress::setRoom);
		Optional.ofNullable(department).ifPresent(postalAddress::setDept);
		Optional.ofNullable(subDepartment).ifPresent(postalAddress::setSubDept);

		// Only set postal address if at least one field is present
		if (Stream
				.of(country, townName, postCode, countrySubDivision, townLocationName, districtName, streetName,
						buildingNumber, buildingName, floor, postBox, room, department, subDepartment)
				.anyMatch(Objects::nonNull) || (addressLine != null && !addressLine.isEmpty())) {
			finInstnId.setPstlAdr(postalAddress);
		}

		pathAgentIn.setFinInstnId(finInstnId);

		// Account Identification
		AccountIdentification4Choice accountIdChoice = new AccountIdentification4Choice();
		Optional.ofNullable(accountIban).ifPresent(accountIdChoice::setIban);

		if (accountOthr != null || schemeNmCd != null) {
			GenericAccountIdentification1 otherId = new GenericAccountIdentification1();
			Optional.ofNullable(accountOthr).ifPresent(otherId::setId);

			if (schemeNmCd != null) {
				AccountSchemeName1Choice schemeNm = new AccountSchemeName1Choice();
				schemeNm.setCd(schemeNmCd);
				otherId.setSchmeNm(schemeNm);
			}
			accountIdChoice.setOthr(otherId);
		}
		pathAccountIn.setId(accountIdChoice);

		// --- Redundant Assignments Removal ---
		// Your original code had many redundant assignments like:
		// pathAgentIn.finInstnId.setBICFI(BIC);
		// pathAccountIn.id.setIban(AccountIban);
		// These are removed because the values are already set via the structured
		// approach above.
		return null;
//     return MX_To_MTAgentGeneric(pathClearingChannel, pathAccountIn, pathAgentIn, isAllowedOptionB, isAllowedOptionC,
//           isAllowedClearingChannel);
	}

	public String convert_56a_Pacs004_001_09(List<String> list12) {
		boolean IsAllowedOptionB = false;
		boolean IsAllowedOptionC = false;
		boolean IsAllowedClearingChannel = false;

		String BIC = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/BICFI");
		String Name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/AdrLine");
		String Ctry = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/DstrctNm");

		String Dept = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/PstlAdr/Room");




		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/IntrmyAgt1/FinInstnId/ClrSysMmbId/MmbId");

		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		pathAgentIn.setFinInstnId(new FinancialInstitutionIdentification18());

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			pathAgentIn.getFinInstnId().setClrSysMmbId(clrSysMmbId);
		}

		pathAccountIn.setId(new AccountIdentification4Choice());

		pathAgentIn.finInstnId.setBICFI(BIC);
		pathAgentIn.finInstnId.setNm(Name);
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(TwnNm);
		PstlAdr.setPstCd(PstCd);
		PstlAdr.setCtrySubDvsn(CtrySubDvsn);
		PstlAdr.setTwnLctnNm(TwnLctnNm);
		PstlAdr.setDstrctNm(DstrctNm);
		PstlAdr.setDept(Dept);
		PstlAdr.setSubDept(SubDept);
		PstlAdr.setStrtNm(StrtNm);
		PstlAdr.setBldgNb(BldgNb);
		PstlAdr.setBldgNm(BldgNm);
		PstlAdr.setFlr(Flr);
		PstlAdr.setPstBx(PstBx);
		PstlAdr.setRoom(Room);
		PstlAdr.setAdrLine(AddressLine);
		pathAgentIn.finInstnId.setPstlAdr(PstlAdr);



		FinancialInstitutionIdentification18 pathOUt = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(pathClearingChannel, null, pathAgentIn, IsAllowedOptionB, true,
				IsAllowedClearingChannel, pathOUt);
	}

	public String convert_59A_Pac(List<String> list12) {
		String Name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Nm");
		List<String> AdressLine = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine");
		String Bic = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Id/OrgId/AnyBIC");
		String TwnNmPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/TwnNm");
		String CtryPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/Ctry");
		List<String> orgOthrCd = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/orgId/Othr/SchmeNm/Cd");
		List<String> orgOthrIssr = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/orgId/Othr/Issr");
		List<String> orgIds = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/orgId/Othr/Id");
		List<String> prvOthrCd = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PrvId/Othr/SchmeNm/Cd");
		List<String> prvOthrIssr = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PrvId/Othr/Issr");
		List<String> prvIds = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PrvId/Othr/Id");


		String townName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/SubDept");



//     for dbtr Agt
		String BICFI = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/BICFI");
		String CtryDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Ctry");
		String TwnNmDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/TwnNm");
		List<String> AdressLineDbtr = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/AdrLine");
		String ClrSysMmbId = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/MmbId");
		String ClrSysCd = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String NameDbtr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/Nm");

		String townNamePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/TwnNm");
		String postCodePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/PstCd");
		String countrySubDivisionPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/CtrySubDvsn");
		String townLocationNamePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/TwnLctnNm");
		String districtNamePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/DstrctNm");
		List<String> addressLinePty = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine");
		String streetNamePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/StrtNm");
		String buildingNumberPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/BldgNb");
		String buildingNamePty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/BldgNm");
		String floorPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/Flr");
		String postBoxPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/PstBx");
		String roomPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/Room");
		String departmentPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/Dept");
		String subDepartmentPty = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/SubDept");


		return getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/ID/OrgId/AnyBic");



	}

	public String convert_59F(List<String> list12) {
		String AccountOthr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Id/OrgId/Othr/Id");
		String NamePty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Nm");
		List<String> AdressLinePty = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine");
		String Lei = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Id/OrgId/LEI");

		PartyIdentification135 party = new PartyIdentification135();
		party.setNm(NamePty);
		PostalAddress24 Pstl = new PostalAddress24();
		Pstl.setAdrLine(AdressLinePty);
		party.setPstlAdr(Pstl);
		Party38Choice partyCh = new Party38Choice();
		OrganisationIdentification29 orgId = new OrganisationIdentification29();
		orgId.setLei(Lei);
		List<GenericOrganisationIdentification1> othr = new ArrayList<>();
		GenericOrganisationIdentification1 generic = new GenericOrganisationIdentification1();
		generic.setId(AccountOthr);
		othr.add(generic);
		orgId.setOthr(othr);
		partyCh.setOrgId(orgId);
		party.setId(partyCh);

		if (Lei != null) {
			return MX_To_MTPartyNameAndAddressLEI1(party);
		}

		if (AdressLinePty != null && !AdressLinePty.isEmpty() && !AdressLinePty.get(0).equals("NOTPROVIDED")) {
			boolean StructuredAddressIndicator = MX_To_MTAddressLineType(party);

			if (StructuredAddressIndicator) {
				return MX_To_MTPartyNameAndAddressLEI2(party);
			} else {
				return MX_To_MTPartyNameAndUnstructuredAddress(party);
			}
		}

		return "";
	}

	public String convert_59_Pacs004_001_09(List<String> list12) {
//     Dbtr/Agt/
		String BICFI = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/BICFI");
		String Ctry = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Ctry");
		String TwnNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/TwnNm");
		String PstCd = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/PstCd");
		String CtrySubDvsn = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/CtrySubDvsn");
		String TwnLctnNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/TwnLctnNm");
		String DstrctNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/DstrctNm");
		List<String> AddressLine = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/AdrLine");
		String NameAgt = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/Nm");
		String Dept = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Dept");
		String SubDept = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/SubDept");
		String StrtNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/StrtNm");
		String BldgNb = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/BldgNb");
		String BldgNm = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/BldgNm");
		String Flr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Flr");;
		String PstBx = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/PstBx");
		String Room = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/Room");
		String ClrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/MmbId");
// Dbtr/Pty
		String NamePty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Nm");
		String AnyBic = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Id/OrgId/AnyBic");
		List<String> AddressLinePty = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine");
		String CtryPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/Ctry");
		String TwnNmPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/TwnNm");
		String PstCdPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/PstCd");
		String CtrySubDvsnPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/CtrySubDvsn");
		String TwnLctnNmPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/TwnLctnNm");
		String DstrctNmPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/DstrctNm");
		String DeptPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/Dept");
		String SubDeptPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/SubDept");
		String StrtNmPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/StrtNm");
		String BldgNbPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/BldgNb");
		String BldgNmPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/BldgNm");
		String FlrPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/Flr");;
		String PstBxPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/PstBx");
		String RoomPty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/Room");
//     handle the case of 59A
		if (BICFI != null)
			return BICFI;
		if (AnyBic != null)
			return AnyBic;

//     handle the case of 59
		FinancialInstitutionIdentification18 fid = new FinancialInstitutionIdentification18();
		PostalAddress24 pstAdr = new PostalAddress24();
		pstAdr.setRoom(Room);
		pstAdr.setPstBx(PstBx);
		pstAdr.setBldgNm(BldgNm);
		pstAdr.setBldgNb(BldgNb);
		pstAdr.setDept(Dept);
		pstAdr.setSubDept(SubDept);
		pstAdr.setStrtNm(StrtNm);
		pstAdr.setDstrctNm(DstrctNm);
		pstAdr.setCtrySubDvsn(CtrySubDvsn);
		pstAdr.setPstCd(PstCd);
		pstAdr.setTwnNm(TwnNm);
		pstAdr.setFlr(Flr);
		pstAdr.setTwnLctnNm(TwnLctnNm);
		pstAdr.setAdrLine(AddressLine);
		pstAdr.setCtry(Ctry);
		fid.setPstlAdr(pstAdr);
		fid.setNm(NameAgt);
		BranchAndFinancialInstitutionIdentification6 msg = new BranchAndFinancialInstitutionIdentification6();
		msg.setFinInstnId(fid);
		if (Ctry != null)
			return MX_To_MTFinancialInstitutionNameAndStructuredAddress(msg);
		if (NameAgt != null || AddressLine != null) {
			return MX_To_MTFinancialInstitutionNameAndUnstructuredAddress(msg);
		}

		if (ClrSysMmbIdCD != null || ClrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			if (ClrSysMmbIdMmbId != null) {
				clrSysMmbId.setMmbId(ClrSysMmbIdMmbId);
			}
			if (ClrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(ClrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			fid.setClrSysMmbId(clrSysMmbId);
			return "/NOTPROVIDED\n" + MX_To_MTClearingIdentifier(msg);
		}

//     handle the case of 59F
		PartyIdentification135 party = new PartyIdentification135();
		pstAdr.setRoom(RoomPty);
		pstAdr.setPstBx(PstBxPty);
		pstAdr.setBldgNm(BldgNmPty);
		pstAdr.setBldgNb(BldgNbPty);
		pstAdr.setDept(DeptPty);
		pstAdr.setSubDept(SubDeptPty);
		pstAdr.setStrtNm(StrtNmPty);
		pstAdr.setDstrctNm(DstrctNmPty);
		pstAdr.setCtrySubDvsn(CtrySubDvsnPty);
		pstAdr.setPstCd(PstCdPty);
		pstAdr.setTwnNm(TwnNmPty);
		pstAdr.setFlr(FlrPty);
		pstAdr.setTwnLctnNm(TwnLctnNmPty);
		pstAdr.setAdrLine(AddressLinePty);
		pstAdr.setCtry(CtryPty);
		party.setPstlAdr(pstAdr);
		party.setNm(NamePty);
		if (CtryPty != null) {
			return MX_To_MTPartyNameAndAddressLEI1(party);
		}

		if (AddressLinePty != null && AddressLinePty.size() > 0 && AddressLinePty.get(0) != null && AddressLinePty.get(0).equals("NOTPROVIDED")) {
			boolean structuredAdressIndicator = MX_To_MTAddressLineType(party);
			if (structuredAdressIndicator) {
				return MX_To_MTPartyNameAndAddressLEI2(party);
			}
			return MX_To_MTPartyNameAndUnstructuredAddress(party);
		}

		return MX_To_MTPartyNameAndUnstructuredAddress(party);

	}

	public String convert_59(List<String> list12) {
		String ClrSysMmbIdCDAgt = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClrSysMmbIdMmbIdAgt = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/MmbId");
		String NameAgt = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/Nm");
		List<String> AdressLineAgt = getValueByPath2(list12,"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/PstlAdr/AdrLine");
		String AccountOthr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Id/OrgId/Othr/Id");
		String NamePty = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/Nm");
		List<String> AdressLinePty = getValueByPath2(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Pty/PstlAdr/AdrLine");


		PartyIdentification135 party = new PartyIdentification135();
		party.setNm(NamePty);
		PostalAddress24 Pstl = new PostalAddress24();
		Pstl.setAdrLine(AdressLinePty);
		party.setPstlAdr(Pstl);
		Party38Choice partyCh = new Party38Choice();
		OrganisationIdentification29 orgId = new OrganisationIdentification29();
		List<GenericOrganisationIdentification1> othr = new ArrayList<>();
		GenericOrganisationIdentification1 generic = new GenericOrganisationIdentification1();
		generic.setId(AccountOthr);
		othr.add(generic);
		orgId.setOthr(othr);
		partyCh.setOrgId(orgId);
		party.setId(partyCh);


		BranchAndFinancialInstitutionIdentification6 branch = new BranchAndFinancialInstitutionIdentification6();
		FinancialInstitutionIdentification18 fin = new FinancialInstitutionIdentification18();
		ClearingSystemMemberIdentification2 clr = new ClearingSystemMemberIdentification2();
		clr.setMmbId(ClrSysMmbIdMmbIdAgt);
		ClearingSystemIdentification2Choice clrSys = new ClearingSystemIdentification2Choice();
		clrSys.setCd(ClrSysMmbIdCDAgt);
		clr.setClrSysId(clrSys);
		fin.setClrSysMmbId(clr);

		fin.setNm(NameAgt);
		PostalAddress24 PstlAgt = new PostalAddress24();
		PstlAgt.setAdrLine(AdressLineAgt);
		fin.setPstlAdr(PstlAgt);
		branch.setFinInstnId(fin);

		if (NameAgt != null || PstlAgt != null) {
			return MX_To_MTFinancialInstitutionNameAndUnstructuredAddress(branch);
		} else if (ClrSysMmbIdMmbIdAgt != null) {
			return MX_To_MTClearingIdentifier(branch);
		} else if (NamePty != null) {
			return MX_To_MTPartyNameAndUnstructuredAddress(party);
		}
		return "";
	}

	public String convert_57a(List<String> list12) {
		// --- Data Extraction ---
		// Group related data extractions for better readability.
		String bic = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/BICFI");
		String clrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstInd/ClrSysMmbId/ClrSysId/Cd");
		String clrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstInd/ClrSysMmbId/MmbId");


		String Name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/Nm");
		List<String> AddressLine = getValueByPath2(list12 , "Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/AdrLine");

		String Ctry = getValueByPath(list12 , "Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/Ctry");

		String townName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/SubDept");


		// --- Object Instantiation and Population ---

		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code(); // No fields are set for this object
		// here.

		// Initialize BranchAndFinancialInstitutionIdentification6 and its nested
		// objects
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();
		FinancialInstitutionIdentification18 finInstnId = new FinancialInstitutionIdentification18();
		finInstnId.setNm(Name);
		// Set BICFI if present
		Optional.ofNullable(bic).ifPresent(finInstnId::setBICFI);

		// Populate Clearing System Member Identification if data exists
		if (clrSysMmbIdCD != null || clrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			Optional.ofNullable(clrSysMmbIdMmbId).ifPresent(clrSysMmbId::setMmbId);

			if (clrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(clrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			finInstnId.setClrSysMmbId(clrSysMmbId);
		}
		// Set the populated FinancialInstitutionIdentification to pathAgentIn
		PostalAddress24 PstlAdr = new PostalAddress24();
		PstlAdr.setAdrLine(AddressLine);
		PstlAdr.setAdrLine(AddressLine);
		PstlAdr.setCtry(Ctry);
		PstlAdr.setTwnNm(townName);
		PstlAdr.setRoom(room);
		PstlAdr.setFlr(floor);
		PstlAdr.setDept(department);
		PstlAdr.setSubDept(subDepartment);
		PstlAdr.setPstBx(postBox);
		PstlAdr.setTwnLctnNm(townLocationName);
		PstlAdr.setDstrctNm(districtName);
		PstlAdr.setPstCd(postCode);
		PstlAdr.setBldgNm(buildingName);
		PstlAdr.setBldgNb(buildingNumber);
		PstlAdr.setStrtNm(streetName);
		PstlAdr.setTwnNm(townName);
		PstlAdr.setCtrySubDvsn(countrySubDivision);
		finInstnId.setPstlAdr(PstlAdr);
		pathAgentIn.setFinInstnId(finInstnId);
		FinancialInstitutionIdentification18 pathOut = new FinancialInstitutionIdentification18();
		return MX_To_MTAgentGeneric(pathClearingChannel, null, pathAgentIn, false,true, true,
				pathOut);
	}

	public String ConvertTo71A(List<String> list12) {

		String ChrgBr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/ChrgBr");
		if ("CRED".equals(ChrgBr)) {
			return "BEN";
		} else if ("DEBT".equals(ChrgBr)) {
			return "OUR";
		} else if ("SHAR".equals(ChrgBr)) {
			return "SHA";
		} else {
			return null;
		}
	}

	public String ConvertTo77B(List<String> list12) {

		return null;
	}

	public String ConvertTo23E(List<String> list12) {
		// Extract raw string values
		String serviceLevelCd = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Cd");
		String categoryPurposeCd = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Cd");
		String categoryPurposePrtry = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Prtry");
		String instrForCdtrAgtInfo = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForCdtrAgt/InstrInf");
		String instrForCdtrAgtCdString = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForCdtrAgt/Cd");

		ServiceLevel8Choice serviceLevel = new ServiceLevel8Choice();
		Optional.ofNullable(serviceLevelCd).ifPresent(serviceLevel::setCd);

		CategoryPurpose1Choice categoryPurpose = new CategoryPurpose1Choice();
		Optional.ofNullable(categoryPurposeCd).ifPresent(categoryPurpose::setCd);
		Optional.ofNullable(categoryPurposePrtry).ifPresent(categoryPurpose::setPrtry);

		InstructionForCreditorAgent2 instructionForCreditorAgent = new InstructionForCreditorAgent2();
		Optional.ofNullable(instrForCdtrAgtInfo).ifPresent(instructionForCreditorAgent::setInstrInf);

		if (instrForCdtrAgtCdString != null && !instrForCdtrAgtCdString.isEmpty()) {

			String instrCode = instrForCdtrAgtCdString.toUpperCase();
			instructionForCreditorAgent.setCd(instrCode);
		}

		if (serviceLevel.getCd() != null && !serviceLevel.getCd().isEmpty()) {
			return serviceLevel.getCd();
		} else if (categoryPurpose.getCd() != null && !categoryPurpose.getCd().isEmpty()) {
			return categoryPurpose.getCd();
		} else if (categoryPurpose.getPrtry() != null && !categoryPurpose.getPrtry().isEmpty()) {

			return categoryPurpose.getPrtry();
		}

		return null;
	}

	public String ConvertTo36(List<String> list12) {

		return null;
	}

	public String ConvertTo26T(List<String> list12) {

		return null;
	}

	public String convert_52d_54a_53a(List<String> list12) {
		// Initialize flags. Consider if these should be parameters or derived
		// internally.
		boolean isAllowedOptionB = false;
		boolean isAllowedOptionC = false;
		boolean isAllowedClearingChannel = false;

		// --- Data Extraction: Grouping related fields for clarity ---

		// Debtor Agent Financial Institution Identification
		String bic = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/BICFI");
		String name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/Nm");

		// Debtor Agent Clearing System Member Identification
		String clrSysMmbIdCd = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstInd/ClrSysMmbId/ClrSysId/Cd");
		String clrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstInd/ClrSysMmbId/MmbId");

		// Debtor Account Information
		String accountIban = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAcct/Id/IBAN");
		String accountOthr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAcct/Id/Othr/Id");
		String schmeNmCd = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAcct/Id/Othr/SchmeNm/Cd");

		// Debtor Agent Postal Address
		String country = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Ctry");
		String townName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/DstrctNm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/SubDept");

		// --- Object Instantiation and Population ---
		// Initialize objects at the start of their respective sections.

		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code(); // No fields are set for this object in
		// your original code.
		CashAccount38 pathAccountIn = new CashAccount38();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		// 1. Populate Financial Institution Identification (pathAgentIn.finInstnId)
		FinancialInstitutionIdentification18 finInstnId = new FinancialInstitutionIdentification18();
		Optional.ofNullable(bic).ifPresent(finInstnId::setBICFI);
		Optional.ofNullable(name).ifPresent(finInstnId::setNm);

		// 1.1. Populate Clearing System Member Identification
		if (clrSysMmbIdCd != null || clrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			Optional.ofNullable(clrSysMmbIdMmbId).ifPresent(clrSysMmbId::setMmbId);

			if (clrSysMmbIdCd != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(clrSysMmbIdCd);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			finInstnId.setClrSysMmbId(clrSysMmbId);
		}

		// 1.2. Populate Postal Address
		PostalAddress24 postalAddress = new PostalAddress24();
		Optional.ofNullable(country).ifPresent(postalAddress::setCtry);
		Optional.ofNullable(townName).ifPresent(postalAddress::setTwnNm);
		Optional.ofNullable(postCode).ifPresent(postalAddress::setPstCd);
		Optional.ofNullable(countrySubDivision).ifPresent(postalAddress::setCtrySubDvsn);
		Optional.ofNullable(townLocationName).ifPresent(postalAddress::setTwnLctnNm);
		Optional.ofNullable(districtName).ifPresent(postalAddress::setDstrctNm);
		Optional.ofNullable(addressLine).filter(list -> list != null && !list.isEmpty())
				.ifPresent(postalAddress::setAdrLine);
		Optional.ofNullable(streetName).ifPresent(postalAddress::setStrtNm);
		Optional.ofNullable(buildingNumber).ifPresent(postalAddress::setBldgNb);
		Optional.ofNullable(buildingName).ifPresent(postalAddress::setBldgNm);
		Optional.ofNullable(floor).ifPresent(postalAddress::setFlr);
		Optional.ofNullable(postBox).ifPresent(postalAddress::setPstBx);
		Optional.ofNullable(room).ifPresent(postalAddress::setRoom);
		Optional.ofNullable(department).ifPresent(postalAddress::setDept);
		Optional.ofNullable(subDepartment).ifPresent(postalAddress::setSubDept);

		// Only set postal address if at least one field is present
		boolean isPostalAddressPresent = Stream
				.of(country, townName, postCode, countrySubDivision, townLocationName, districtName, streetName,
						buildingNumber, buildingName, floor, postBox, room, department, subDepartment)
				.anyMatch(Objects::nonNull) || (addressLine != null && !addressLine.isEmpty());

		if (isPostalAddressPresent) {
			finInstnId.setPstlAdr(postalAddress);
		}

		// Set the populated FinancialInstitutionIdentification to the agent
		pathAgentIn.setFinInstnId(finInstnId);

		// 2. Populate Account Information (pathAccountIn.id)
		AccountIdentification4Choice accountIdChoice = new AccountIdentification4Choice();
		Optional.ofNullable(accountIban).ifPresent(accountIdChoice::setIban);

		if (accountOthr != null || schmeNmCd != null) {
			GenericAccountIdentification1 otherId = new GenericAccountIdentification1();
			Optional.ofNullable(accountOthr).ifPresent(otherId::setId);

			if (schmeNmCd != null) {
				AccountSchemeName1Choice schemeNm = new AccountSchemeName1Choice();
				schemeNm.setCd(schmeNmCd);
				otherId.setSchmeNm(schemeNm);
			}
			accountIdChoice.setOthr(otherId);
		}
		pathAccountIn.setId(accountIdChoice);

		// --- Final Conversion Call ---
		// Removed all redundant direct field assignments (e.g.,
		// pathAgentIn.finInstnId.setBICFI(BIC);)
		// as the objects are now correctly constructed and populated before being set.
		return null;
//     return MX_To_MTAgentGeneric(pathClearingChannel, pathAccountIn, pathAgentIn, isAllowedOptionB, isAllowedOptionC,
//           isAllowedClearingChannel);
	}

	public String convert_57d(List<String> list12) {
		// Flags initialization
		boolean isAllowedOptionB = true; // Kept as true per your input
		boolean isAllowedOptionC = false;
		boolean isAllowedClearingChannel = false;

		// Data Extraction - Adjusted paths to consistently use "CdtrAgt" for agent
		// details
		// Assuming DbtrAcct remains for the account details
		String bic = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/BICFI");
		String accountIban = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAcct/Id/IBAN");
		String accountOthr = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAcct/Id/Othr/Id");
		String schmeNmCd = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/DbtrAcct/Id/Othr/SchmeNm/Cd");
		String clrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstInd/ClrSysMmbId/ClrSysId/Cd");
		String clrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstInd/ClrSysMmbId/MmbId");
		String country = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/Ctry"); // Corrected
		String townName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/TwnNm"); // Corrected
		String postCode = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/PstCd"); // Corrected
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/CtrySubDvsn"); // Corrected
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/TwnLctnNm"); // Corrected
		String districtName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/DstrctNm"); // Corrected
		String name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/Nm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/StrtNm"); // Corrected
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/BldgNb"); // Corrected
		String buildingName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/BldgNm"); // Corrected
		String floor = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/Flr"); // Corrected
		String postBox = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/PstBx"); // Corrected
		String room = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/Room"); // Corrected
		String department = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/Dept"); // Corrected
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/CdtrAgt/FinInstnId/PstlAdr/SubDept"); // Corrected

		// Object Instantiation and Population
		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		// 1. Initialize FinancialInstitutionIdentification18
		FinancialInstitutionIdentification18 finInstnId = new FinancialInstitutionIdentification18();

		// Set BIC
		Optional.ofNullable(bic).ifPresent(finInstnId::setBICFI);
		// Set Name
		Optional.ofNullable(name).ifPresent(finInstnId::setNm);

		// 2. Populate ClearingSystemMemberIdentification if data exists
		if (clrSysMmbIdCD != null || clrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			Optional.ofNullable(clrSysMmbIdMmbId).ifPresent(clrSysMmbId::setMmbId);

			if (clrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(clrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			finInstnId.setClrSysMmbId(clrSysMmbId);
		}

		// 3. Populate PostalAddress24 if any address-related data exists
		PostalAddress24 postalAddress = new PostalAddress24();
		Optional.ofNullable(country).ifPresent(postalAddress::setCtry);
		Optional.ofNullable(townName).ifPresent(postalAddress::setTwnNm);
		Optional.ofNullable(postCode).ifPresent(postalAddress::setPstCd);
		Optional.ofNullable(countrySubDivision).ifPresent(postalAddress::setCtrySubDvsn);
		Optional.ofNullable(townLocationName).ifPresent(postalAddress::setTwnLctnNm);
		Optional.ofNullable(districtName).ifPresent(postalAddress::setDstrctNm);
		Optional.ofNullable(addressLine).filter(list -> !list.isEmpty()).ifPresent(postalAddress::setAdrLine);
		Optional.ofNullable(streetName).ifPresent(postalAddress::setStrtNm);
		Optional.ofNullable(buildingNumber).ifPresent(postalAddress::setBldgNb);
		Optional.ofNullable(buildingName).ifPresent(postalAddress::setBldgNm);
		Optional.ofNullable(floor).ifPresent(postalAddress::setFlr);
		Optional.ofNullable(postBox).ifPresent(postalAddress::setPstBx);
		Optional.ofNullable(room).ifPresent(postalAddress::setRoom);
		Optional.ofNullable(department).ifPresent(postalAddress::setDept);
		Optional.ofNullable(subDepartment).ifPresent(postalAddress::setSubDept);

		// Check if any postal address field was actually set to avoid setting an empty
		// PostalAddress object
		boolean isPostalAddressPresent = Stream
				.of(country, townName, postCode, countrySubDivision, townLocationName, districtName, streetName,
						buildingNumber, buildingName, floor, postBox, room, department, subDepartment)
				.anyMatch(Objects::nonNull) || (addressLine != null && !addressLine.isEmpty());

		if (isPostalAddressPresent) {
			finInstnId.setPstlAdr(postalAddress);
		}

		// Set the fully populated FinancialInstitutionIdentification to the agent
		// object
		pathAgentIn.setFinInstnId(finInstnId);

		// 4. Populate CashAccount38 if account data exists
		CashAccount38 pathAccountIn = new CashAccount38();
		AccountIdentification4Choice accountIdChoice = new AccountIdentification4Choice();
		Optional.ofNullable(accountIban).ifPresent(accountIdChoice::setIban);

		if (accountOthr != null || schmeNmCd != null) {
			GenericAccountIdentification1 otherId = new GenericAccountIdentification1();
			Optional.ofNullable(accountOthr).ifPresent(otherId::setId);

			if (schmeNmCd != null) {
				AccountSchemeName1Choice schmeNm = new AccountSchemeName1Choice();
				schmeNm.setCd(schmeNmCd);
				otherId.setSchmeNm(schmeNm);
			}
			accountIdChoice.setOthr(otherId);
		}
		// Set the AccountIdentification4Choice to the CashAccount38 object only if it
		// has meaningful data
		boolean isAccountPresent = Optional.ofNullable(accountIdChoice.getIban()).isPresent()
				|| Optional.ofNullable(accountIdChoice.getOthr()).map(GenericAccountIdentification1::getId).isPresent();

		if (isAccountPresent) {
			pathAccountIn.setId(accountIdChoice);
		}

		// Call the generic MT agent conversion function
		return null;
//     return MX_To_MTAgentGeneric(pathClearingChannel, pathAccountIn, pathAgentIn, isAllowedOptionB, isAllowedOptionC,
//           isAllowedClearingChannel);
	}

	public String convert_58a(List<String> list12) {
		// Flags initialization
		boolean isAllowedOptionB = false;
		boolean isAllowedOptionC = false;
		boolean isAllowedClearingChannel = false;

		// Data Extraction from list12
		String bic = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/BICFI");
		String clrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String clrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Cdtr/Agt/FinInstnId/ClrSysMmbId/MmbId");

		// Object Instantiation
		// pathClearingChannel is instantiated but no properties are set based on your
		// provided logic for this function.
		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		CashAccount38 pathAccountIn = new CashAccount38(); // No properties are set for CashAccount38 here either for
		// 58a logic.

		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		// Initialize nested objects before setting their properties to avoid
		// NullPointerExceptions
		FinancialInstitutionIdentification18 finInstnId = new FinancialInstitutionIdentification18();

		// Set BICFI if the extracted value is not null
		Optional.ofNullable(bic).ifPresent(finInstnId::setBICFI);

		// Initialize ClearingSystemMemberIdentification and its nested objects if
		// related data is present
		if (clrSysMmbIdCD != null || clrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();

			Optional.ofNullable(clrSysMmbIdMmbId).ifPresent(clrSysMmbId::setMmbId);

			if (clrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(clrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			finInstnId.setClrSysMmbId(clrSysMmbId);
		}

		// Set the fully populated FinancialInstitutionIdentification object to
		// pathAgentIn
		pathAgentIn.setFinInstnId(finInstnId);

		// Call the generic MT agent conversion function
		return null;
//     return MX_To_MTAgentGeneric(pathClearingChannel, pathAccountIn, pathAgentIn, isAllowedOptionB, isAllowedOptionC,
//           isAllowedClearingChannel);
	}

	public String convert_58d(List<String> list12) {
		// Flags initialization (as per your original code)
		boolean isAllowedOptionB = false;
		boolean isAllowedOptionC = false;
		boolean isAllowedClearingChannel = false;

		// Data Extraction
		String clrSysMmbIdCD = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstInd/ClrSysMmbId/ClrSysId/Cd");
		String clrSysMmbIdMmbId = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstInd/ClrSysMmbId/MmbId");
		String country = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Ctry");
		String townName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/TwnNm");
		String postCode = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/PstCd");
		String countrySubDivision = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/CtrySubDvsn");
		String townLocationName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/TwnLctnNm");
		String districtName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/DstrctNm");
		String name = getValueByPath(list12, "Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/Nm");
		List<String> addressLine = getValueByPath2(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/AdrLine");
		String streetName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/StrtNm");
		String buildingNumber = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/BldgNb");
		String buildingName = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/BldgNm");
		String floor = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Flr");
		String postBox = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/PstBx");
		String room = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Room");
		String department = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/Dept");
		String subDepartment = getValueByPath(list12,
				"Envelope/Document/PmtRtr/TxInf/RtrChain/Dbtr/Agt/FinInstnId/PstlAdr/SubDept");

		// Object Instantiation and Population
		ClearingChannel2Code pathClearingChannel = new ClearingChannel2Code();
		CashAccount38 pathAccountIn = new CashAccount38(); // No properties are set for pathAccountIn in this specific
		// method's logic.
		BranchAndFinancialInstitutionIdentification6 pathAgentIn = new BranchAndFinancialInstitutionIdentification6();

		// Initialize FinancialInstitutionIdentification18
		FinancialInstitutionIdentification18 finInstnId = new FinancialInstitutionIdentification18();

		// Set Name
		Optional.ofNullable(name).ifPresent(finInstnId::setNm);

		// Populate ClearingSystemMemberIdentification if data exists
		if (clrSysMmbIdCD != null || clrSysMmbIdMmbId != null) {
			ClearingSystemMemberIdentification2 clrSysMmbId = new ClearingSystemMemberIdentification2();
			Optional.ofNullable(clrSysMmbIdMmbId).ifPresent(clrSysMmbId::setMmbId);

			if (clrSysMmbIdCD != null) {
				ClearingSystemIdentification2Choice clrSysId = new ClearingSystemIdentification2Choice();
				clrSysId.setCd(clrSysMmbIdCD);
				clrSysMmbId.setClrSysId(clrSysId);
			}
			finInstnId.setClrSysMmbId(clrSysMmbId);
		}

		// Populate PostalAddress24 if any address-related data exists
		PostalAddress24 postalAddress = new PostalAddress24();
		Optional.ofNullable(country).ifPresent(postalAddress::setCtry);
		Optional.ofNullable(townName).ifPresent(postalAddress::setTwnNm);
		Optional.ofNullable(postCode).ifPresent(postalAddress::setPstCd);
		Optional.ofNullable(countrySubDivision).ifPresent(postalAddress::setCtrySubDvsn);
		Optional.ofNullable(townLocationName).ifPresent(postalAddress::setTwnLctnNm);
		Optional.ofNullable(districtName).ifPresent(postalAddress::setDstrctNm);
		Optional.ofNullable(addressLine).filter(list -> !list.isEmpty()).ifPresent(postalAddress::setAdrLine); // Check
		// if
		// list
		// is
		// not
		// empty
		Optional.ofNullable(streetName).ifPresent(postalAddress::setStrtNm);
		Optional.ofNullable(buildingNumber).ifPresent(postalAddress::setBldgNb);
		Optional.ofNullable(buildingName).ifPresent(postalAddress::setBldgNm);
		Optional.ofNullable(floor).ifPresent(postalAddress::setFlr);
		Optional.ofNullable(postBox).ifPresent(postalAddress::setPstBx);
		Optional.ofNullable(room).ifPresent(postalAddress::setRoom);
		Optional.ofNullable(department).ifPresent(postalAddress::setDept);
		Optional.ofNullable(subDepartment).ifPresent(postalAddress::setSubDept);

		// Check if any postal address field was actually set to avoid setting an empty
		// PostalAddress object
		boolean isPostalAddressPresent = Stream
				.of(country, townName, postCode, countrySubDivision, townLocationName, districtName, streetName,
						buildingNumber, buildingName, floor, postBox, room, department, subDepartment)
				.anyMatch(Objects::nonNull) || (addressLine != null && !addressLine.isEmpty());

		if (isPostalAddressPresent) {
			finInstnId.setPstlAdr(postalAddress);
		}

		// Set the fully populated FinancialInstitutionIdentification to the agent
		// object
		pathAgentIn.setFinInstnId(finInstnId);

		// Call the generic MT agent conversion function
		return null;
//     return MX_To_MTAgentGeneric(pathClearingChannel, pathAccountIn, pathAgentIn, isAllowedOptionB, isAllowedOptionC,
//           isAllowedClearingChannel);
	}

	public String function_TR004_TR006(List<String> list12) {

		return String;
	}

	public String convert_20_Pacs_008_001_08(List<String> list12) {
		String InstructionIdentification = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtId/InstrId");

		return InstructionIdentification;
	}

	public String convert_20_Pacs_004_001_09(List<String> list12) {
		String InstructionIdentification = getValueByPath(list12, "Envelope/Document/PmtRtr/GrpHdr/MsgId/MsgId");
		return InstructionIdentification;
	}

	public String convert_20_Pacs_009_001_08(List<String> list12) {
		String InstructionIdentification = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtId/InstrId");
		return InstructionIdentification;
	}

	public String convert_70_Pacs_008_001_08(List<String> list12) {
		String EndToEndId = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtId/EndToEndId");
		String mxRemittanceId = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/RltdRmtInf/RmtId");
		String unstructured = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/RltdRmtInf/Ustrd");
		String PurpCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Purp/Cd");
		String PurpPrtry = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/Purp/Prtry");
		String NmDbtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtDbtr/Nm");
		String countryDbtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtDbtr/PstlAdr/Ctry");
		String townNameDbtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtDbtr/PstlAdr/TwnNm");
		String IdDbtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtDbtr/Id/OrgId/Othr/Id");
		String AnyBicDbtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtDbtr/Id/OrgId/AnyBIC");
		List<String> relatedId = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/RltdRmtInf/RmtId");
		List<String> related = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/RltdRmtInf/RmtLctnDtls/Mtd");
		if (IdDbtr == null) {
			IdDbtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtDbtr/Id/PrvtId/Othr/Id");
//        AnyBicDbtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtDbtr/Id/PrvtId/AnyBIC");
		}


		String NmCdtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtCdtr/Nm");
		String countryCdtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtCdtr/PstlAdr/Ctry");
		String townNameCdtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtCdtr/PstlAdr/TwnNm");
		String IdCdtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtCdtr/Id/OrgId/Othr/Id");
		String AnyBicCdtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtCdtr/Id/OrgId/AnyBIC");
		if (IdCdtr == null) {
			IdCdtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtCdtr/Id/PrvtId/Othr/Id");
//        AnyBicCdtr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/UltmtCdtr/Id/PrvtId/AnyBIC");
		}

		String categoryPurposeCd = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Cd");
		String categoryPurposePrtry = getValueByPath(list12,
				"Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Prtry");

		CategoryPurpose1Choice categoryPurpose = null;
		if (categoryPurpose != null || categoryPurpose != null) {
			categoryPurpose = new CategoryPurpose1Choice();
			Optional.ofNullable(categoryPurposeCd).ifPresent(categoryPurpose::setCd);
			Optional.ofNullable(categoryPurposePrtry).ifPresent(categoryPurpose::setPrtry);
		}
		PartyIdentification135 MXReturnUltimateCreditor = null;
		if (NmCdtr != null || countryCdtr != null) {
			MXReturnUltimateCreditor = new PartyIdentification135();
			MXReturnUltimateCreditor.setNm(NmCdtr);
			PostalAddress24 PstlAdrCdtr = new PostalAddress24();
			PstlAdrCdtr.setCtry(countryCdtr);
			PstlAdrCdtr.setTwnNm(townNameCdtr);
			MXReturnUltimateCreditor.setPstlAdr(PstlAdrCdtr);
		}
		Party38Choice partyCdtr = null;
		OrganisationIdentification29 orgCdtr = null;
		if (AnyBicCdtr != null || IdCdtr != null) {
			if (MXReturnUltimateCreditor == null)
				MXReturnUltimateCreditor = new PartyIdentification135();
			orgCdtr = new OrganisationIdentification29();
			orgCdtr.setAnyBIC(AnyBicCdtr);
			partyCdtr = new Party38Choice();
			List<GenericOrganisationIdentification1> listCdtr = new ArrayList<>();
			GenericOrganisationIdentification1 genericCdtr = new GenericOrganisationIdentification1();
			genericCdtr.setId(IdCdtr);
			listCdtr.add(genericCdtr);
			orgCdtr.setOthr(listCdtr);
			partyCdtr.setOrgId(orgCdtr);
			MXReturnUltimateCreditor.setId(partyCdtr);
		}



		PartyIdentification135 MXReturnUltimateDebtor = null;
		if (NmDbtr != null || countryDbtr != null || townNameDbtr != null) {
			MXReturnUltimateDebtor = new PartyIdentification135();
			MXReturnUltimateDebtor.setNm(NmDbtr);
			PostalAddress24 PstlAdrDbtr = new PostalAddress24();
			PstlAdrDbtr.setCtry(countryDbtr);
			PstlAdrDbtr.setTwnNm(townNameDbtr);
			MXReturnUltimateDebtor.setPstlAdr(PstlAdrDbtr);
		}


		Party38Choice partyDbtr = null;
		if (AnyBicDbtr != null || IdDbtr != null) {
			partyDbtr = new Party38Choice();
			if (MXReturnUltimateDebtor == null)
				MXReturnUltimateDebtor = new PartyIdentification135();
			OrganisationIdentification29 orgDbtr = new OrganisationIdentification29();
			orgDbtr.setAnyBIC(AnyBicDbtr);
			List<GenericOrganisationIdentification1> listDbtr = new ArrayList<>();
			GenericOrganisationIdentification1 genericDbtr = new GenericOrganisationIdentification1();
			genericDbtr.setId(IdDbtr);
			listDbtr.add(genericDbtr);
			orgDbtr.setOthr(listDbtr);
			partyDbtr.setOrgId(orgDbtr);
			MXReturnUltimateDebtor.setId(partyDbtr);
		}

		RemittanceInformation16 remittanceInfo = null;
		if (unstructured != null) {
			remittanceInfo = new RemittanceInformation16();
			remittanceInfo.setUstrd(unstructured);
		}

		Purpose2Choice purpose = null;
		if (PurpCd != null || PurpPrtry != null) {
			purpose = new Purpose2Choice();
			purpose.setCd(PurpCd);
			purpose.setPrtry(PurpPrtry);
		}

		String ans =  MX_To_MTRemittanceInformation(EndToEndId, MXReturnUltimateCreditor, MXReturnUltimateDebtor, mxRemittanceId, remittanceInfo, purpose, relatedId, related);
		return MX_To_MTStartingLineCharacter(ans);
	}

	public String convert_23E_Pacs_008_001_08(List<String> list12) {
		String code = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Cd");
		String Prtry = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Prtry");
		List<String> codes = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Cd");
		List<String> Prtrys = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Prtry");
		List<String> instructionInfos = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForCdtrAgt/InstrInf");
		List<String> InstrForCds = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForCdtrAgt/Cd");


		// for instruction for creditor agent
		ArrayList<InstructionForCreditorAgent2> instruction = null;
		String tempAns = "";
		if (InstrForCds != null) {
			instruction = new ArrayList<>();

			for (int i = 0; i < InstrForCds.size(); i++) {
				InstructionForCreditorAgent2 temp = new InstructionForCreditorAgent2();
				temp.setCd(InstrForCds.get(i));
				if (i < instructionInfos.size())
					temp.setInstrInf(instructionInfos.get(i));
				instruction.add(temp);
			}

			tempAns = MX_To_MT23E(instruction);
		}

		if (InstrForCds == null && instructionInfos != null) {
			instruction = new ArrayList<>();

			for (int i = 0; i < instructionInfos.size(); i++) {
				InstructionForCreditorAgent2 temp = new InstructionForCreditorAgent2();
				temp.setInstrInf(instructionInfos.get(i));
				instruction.add(temp);
			}

			tempAns = MX_To_MT23E_BIS(instruction);
		}

		String ans = "";
		for (int i = 0; codes != null && i < codes.size(); i++) {
			if (codes.get(i).equals("SDVA")) {
				if (!ans.isEmpty())
					ans += "\n";
				ans += "SDVA";
			}
		}
		if (code != null && (code.equals("INTC") || code.equals("CORT"))) {
			if (!ans.isEmpty())
				ans += "\n";
			ans += code;
		} else {
			if (Prtry != null && (Prtry.equals("INTC CORT"))) {
				if (!ans.isEmpty())
					ans += "\n";
				ans += "INTC\nCORT";
			}
		}
		if (!ans.isEmpty())
			ans += "\n";
		ans += tempAns;

		if (ans.isEmpty())
			return null;

//     postcondition 1
		String info23E[] = ans.split("\r\n");
		for (int i = 0; i < info23E.length; i++) {
			if (info23E[i].equals("SDVA")) {
				for (int j = 0; j < info23E.length; j++)
					if (info23E[j].equals("HOLD") || info23E[j].equals("CHQB")) {
						info23E[j] = "";
					}
			}
		}
//     post condition 2
		for (int i = 0; i < info23E.length; i++) {
			if (info23E[i].equals("CORT") || info23E[i].equals("INTC")) {
				for (int j = 0; j < info23E.length; j++) {
					if (info23E[j].equals("HOLD") || info23E[j].equals("CHQB")) {
						info23E[j] = "";
					}
				}
				break;
			}
		}
		List<String> temp = new ArrayList<>();
		int nbHold = 0;
		for (int i = 0; i < info23E.length; i++) {
			if (info23E[i].length() >= 4 && info23E[i].substring(0, 4).equals("HOLD")) {
				nbHold++;
			}
		}
//     POSTC005
		deleteDuplicate23E(info23E, "HOLD");
		deleteDuplicate23E(info23E, "CHQB");
		deleteDuplicate23E(info23E, "PHOB");
		deleteDuplicate23E(info23E, "TELB");
//     POSTC010
		for (int i = 0; i < info23E.length; i++) {
			if (info23E[i].equals("HOLD")) {
				for (int j = 0; j < info23E.length; j++) {
					if (info23E[j].equals("CHQB")) {
						info23E[j] = "";
					}
				}
				break;
			}
		}

		for (int i = 0; i < info23E.length; i++) {
			if (info23E[i].equals("PHOB")) {
				for (int j = 0; j < info23E.length; j++) {
					if (info23E[j].equals("TELB")) {
						info23E[j] = "";
					}
				}
				break;
			}
		}
		ans = "";
		for (int i = 0; i < info23E.length; i++) {
			if (!info23E[i].isEmpty()) {
				if (!ans.isEmpty())
					ans += "\n";
				ans += info23E[i];
			}
		}
		return ans;
	}

	private static void deleteDuplicate23E(String[] info23E, String word) {
		boolean found = false;
		for (int j = 0; j < info23E.length; j++) {
			if (info23E[j].length() > 4 && info23E[j].substring(0, 4).equals(word)) {
				for (int i = 0; i < info23E.length; i++) {
					if (i != j && info23E[i].length() > 3 && info23E[i].substring(0, 4).equals(word)) {
						info23E[i] = "";
					}
				}
				found = true;
				break;
			}
		}
		if (!found) {
			for (int j = 0; j < info23E.length; j++) {
				if (info23E[j].length() >= 4 && info23E[j].substring(0, 4).equals(word)) {
					for (int i = 0; i < info23E.length; i++) {
						if (i != j && info23E[i].length() > 3 && info23E[i].substring(0, 4).equals(word)) {
							info23E[i] = "";
						}
					}
					break;
				}
			}
		}
	}

	public String convert_72_Pacs_008_001_08(List<String> list12) {
		String BICFIFrom = getValueByPath(list12, "Envelope/AppHdr/Fr/FIId/FinInstnId/BICFI");
		String BICFITo = getValueByPath(list12, "Envelope/AppHdr/To/FIId/FinInstnId/BICFI");
		String SttlmMtd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmMtd");
		String Prtry = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Prtry");
		String code = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Cd");
		String codeLct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/LclInstrm/Cd");
		String prtryLct = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/LclInstrm/Prtry");
		String BICFIInterAgt2 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/BICFI");
		String CtryInterAgt2 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/PstlAdr/Ctry");
		String NmInterAgt2 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/PstlAdr/Ctry");
		String TwnNmInterAg2 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/PstlAdr/TwnNm");
		String ClearingIdCdInterAgt2 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdInterAgt2 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/ClrSysMmbId/MmbId");
		String BICFIInterAgt3 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/BICFI");
		String CtryInterAgt3 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/PstlAdr/Ctry");
		String NmInterAgt3 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/Nm");
		String TwnNmInterAg3 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/PstlAdr/TwnNm");
		String ClearingIdCdInterAgt3 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdInterAgt3 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/ClrSysMmbId/MmbId");
		List<String> Prtrys = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Prtry");
		List<String> codes = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Cd");
		List<String> codesLvl = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Cd");
		List<String> PrtryLvl = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Prtry");
		List<String> instructionInfos = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForCdtrAgt/InstrInf");
		List<String> InstrForCds = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForCdtrAgt/Cd");
		String IdBranch = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/BrnchId/Id");
		String BICFICdtrAgt = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/BICFI");
		String CtryCdtrAgt = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Ctry");
		String BICFIDbtrAgt = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/BICFI");
		String CtryDbtrAgt = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/Ctry");
		String BICFIPrvAg1 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt1/FinInstnId/BICFI");
		String ClearingIdCdPrvAg1 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt1/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIPrvAg1 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt1/FinInstnId/ClrSysMmbId/MmbId");
		String NamePrvAg1 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt1/FinInstnId/Nm");
		String BICFIPrvAg2 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt2/FinInstnId/BICFI");
		String ClearingIdCdPrvAg2 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt2/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIPrvAg2 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt2/FinInstnId/ClrSysMmbId/MmbId");
		String NamePrvAg2 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt2/FinInstnId/Nm");
		String BICFIPrvAg3 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt3/FinInstnId/BICFI");
		String ClearingIdCdPrvAg3 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt3/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIPrvAg3 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt3/FinInstnId/ClrSysMmbId/MmbId");
		String NamePrvAg3 = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/PrvsInstgAgt3/FinInstnId/Nm");
		List<String> InstrInf = getValueByPath2(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/InstrForNxtAgt/InstrInf");
		String AccountIban = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/IBAN");
		String AccountOthr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/Id");
		String schmeNmCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/SchmeNm/Cd");
		boolean exist = false;
		if (AccountIban != null || AccountOthr != null || schmeNmCd != null)
			exist = true;


		//data for InstructionForNextAgent1
		List<InstructionForNextAgent1> list = null;
		int size = 0;
		if (codesLvl != null)
			size = codesLvl.size();
		if (PrtryLvl != null)
			size = Math.max(size, PrtryLvl.size());

		int size2 = 0;
		if (instructionInfos != null)
			size2 = instructionInfos.size();

		if (InstrForCds != null)
			size2 = InstrForCds.size();

		if (InstrInf != null)
			list = new ArrayList<>();
		for (int i = 0; InstrInf != null && i < InstrInf.size(); i++) {
			InstructionForNextAgent1 next = new InstructionForNextAgent1();
			next.setInstrInf(InstrInf.get(i));
			list.add(next);
		}
		//    data for IntrmyAgt2
		BranchAndFinancialInstitutionIdentification6 fidInterAg2 = null;
		if (BICFIInterAgt2 != null || CtryInterAgt2 != null || TwnNmInterAg2 != null || ClearingIdMmIdInterAgt2 != null || ClearingIdCdInterAgt2 != null || NmInterAgt2 != null) {
			fidInterAg2 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finInterAgt2 = new FinancialInstitutionIdentification18();
			finInterAgt2.setBICFI(BICFIInterAgt2);
			finInterAgt2.setNm(NmInterAgt2);
			PostalAddress24 pstlInterAgt2 = new PostalAddress24();
			pstlInterAgt2.setCtry(CtryInterAgt2);
			pstlInterAgt2.setTwnNm(TwnNmInterAg2);
			finInterAgt2.setPstlAdr(pstlInterAgt2);
			ClearingSystemMemberIdentification2 clrSysMmbIdInterAgt2 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdInterAgt2.setMmbId(ClearingIdMmIdInterAgt2);
			clrSysMmbIdInterAgt2.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdInterAgt2, null));
			finInterAgt2.setClrSysMmbId(clrSysMmbIdInterAgt2);
			fidInterAg2.setFinInstnId(finInterAgt2);
		}
//     data for IntrmyAgt3

		BranchAndFinancialInstitutionIdentification6 fidInterAg3 = null;
		if (BICFIInterAgt3 != null || CtryInterAgt3 != null || TwnNmInterAg3 != null || ClearingIdMmIdInterAgt3 != null || ClearingIdCdInterAgt3 != null || NmInterAgt3 != null) {
			fidInterAg3 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finInterAgt3 = new FinancialInstitutionIdentification18();
			finInterAgt3.setBICFI(BICFIInterAgt3);
			finInterAgt3.setNm(NmInterAgt3);
			PostalAddress24 pstlInterAgt3 = new PostalAddress24();
			pstlInterAgt3.setCtry(CtryInterAgt3);
			pstlInterAgt3.setTwnNm(TwnNmInterAg3);
			finInterAgt3.setPstlAdr(pstlInterAgt3);
			ClearingSystemMemberIdentification2 clrSysMmbIdInterAgt3 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdInterAgt3.setMmbId(ClearingIdMmIdInterAgt3);
			clrSysMmbIdInterAgt3.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdInterAgt3, null));
			finInterAgt3.setClrSysMmbId(clrSysMmbIdInterAgt3);
			fidInterAg3.setFinInstnId(finInterAgt3);
		}

//     for service level
		List<ServiceLevel8Choice> serviceLevel = null;
		if (size > 0)
			serviceLevel = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			ServiceLevel8Choice temp = new ServiceLevel8Choice();
			if (codes != null && i < codesLvl.size())
				temp.setCd(codesLvl.get(i));
			if (PrtryLvl != null && i < PrtryLvl.size())
				temp.setPrtry(PrtryLvl.get(i));
			serviceLevel.add(temp);
		}

//     for local instrument
		LocalInstrument2Choice local = null;
		if (codeLct != null  || prtryLct != null) {
			local = new LocalInstrument2Choice();
			local.setCd(codeLct);
			local.setPrtry(prtryLct);
		}
//     for category purprose
		CategoryPurpose1Choice category = null;
		if (code != null ) {
			category = new CategoryPurpose1Choice();
			category.setCd(code);
			category.setPrtry(Prtry);
		}

// for instruction for creditor agent
		List<InstructionForCreditorAgent2> instruction = null;
		if (InstrForCds != null || instructionInfos != null) {
			instruction = new ArrayList<>();

			for (int i = 0; i < size2; i++) {
				InstructionForCreditorAgent2 temp = new InstructionForCreditorAgent2();
				if (instructionInfos != null && i < instructionInfos.size())
					temp.setInstrInf(instructionInfos.get(i));
				if (InstrForCds != null && i < InstrForCds.size())
					temp.setCd(InstrForCds.get(i));
				instruction.add(temp);
			}
		}

//     for CdtrAgt
		BranchAndFinancialInstitutionIdentification6 fidCdtrAgt = null;
		if (BICFICdtrAgt != null || CtryCdtrAgt != null || IdBranch != null) {
			fidCdtrAgt = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finCdtrAgt = new FinancialInstitutionIdentification18();
			finCdtrAgt.setBICFI(BICFICdtrAgt);
			PostalAddress24 pstlCdtrAgt = new PostalAddress24();
			pstlCdtrAgt.setCtry(CtryCdtrAgt);
			finCdtrAgt.setPstlAdr(pstlCdtrAgt);
			fidCdtrAgt.setFinInstnId(finCdtrAgt);
			BranchData3 branch = new BranchData3(IdBranch);
			fidCdtrAgt.setBrnchId(branch);
		}

		//     for DbtrAgt
		BranchAndFinancialInstitutionIdentification6 fidDbtrAgt = null;
		if (BICFIDbtrAgt != null || CtryDbtrAgt != null ) {
			fidDbtrAgt = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finDbtrAgt = new FinancialInstitutionIdentification18();
			finDbtrAgt.setBICFI(BICFIDbtrAgt);
			PostalAddress24 pstlDbtrAgt = new PostalAddress24();
			pstlDbtrAgt.setCtry(CtryDbtrAgt);
			finDbtrAgt.setPstlAdr(pstlDbtrAgt);
			fidDbtrAgt.setFinInstnId(finDbtrAgt);
		}

//     for prvsInstgAgt1
		BranchAndFinancialInstitutionIdentification6 fidprvsInstgAgt1 = null;
		if (BICFIPrvAg1 != null || NamePrvAg1 != null || ClearingIdMmIdIPrvAg1 != null || ClearingIdCdPrvAg1 != null) {
			fidprvsInstgAgt1 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finprvsInstgAgt1 = new FinancialInstitutionIdentification18();
			finprvsInstgAgt1.setBICFI(BICFIPrvAg1);
			finprvsInstgAgt1.setNm(NamePrvAg1);
			ClearingSystemMemberIdentification2 clrSysMmbIdprvsInstgAgt1 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdprvsInstgAgt1.setMmbId(ClearingIdMmIdIPrvAg1);
			clrSysMmbIdprvsInstgAgt1.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdPrvAg1, null));
			finprvsInstgAgt1.setClrSysMmbId(clrSysMmbIdprvsInstgAgt1);
			fidprvsInstgAgt1.setFinInstnId(finprvsInstgAgt1);
		}

		//    for prvsInstgAgt2
		BranchAndFinancialInstitutionIdentification6 fidprvsInstgAgt2 = null;
		if (BICFIPrvAg2 != null || NamePrvAg2 != null || ClearingIdMmIdIPrvAg2 != null || ClearingIdCdPrvAg2 != null) {
			fidprvsInstgAgt2 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finprvsInstgAgt2 = new FinancialInstitutionIdentification18();
			finprvsInstgAgt2.setBICFI(BICFIPrvAg2);
			finprvsInstgAgt2.setNm(NamePrvAg2);
			ClearingSystemMemberIdentification2 clrSysMmbIdprvsInstgAgt2 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdprvsInstgAgt2.setMmbId(ClearingIdMmIdIPrvAg2);
			clrSysMmbIdprvsInstgAgt2.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdPrvAg2, null));
			finprvsInstgAgt2.setClrSysMmbId(clrSysMmbIdprvsInstgAgt2);
			fidprvsInstgAgt2.setFinInstnId(finprvsInstgAgt2);
		}

		//    for prvsInstgAgt3
		BranchAndFinancialInstitutionIdentification6 fidprvsInstgAgt3 = null;
		if (BICFIPrvAg3 != null || NamePrvAg3 != null || ClearingIdMmIdIPrvAg3 != null || ClearingIdCdPrvAg3 != null) {
			new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finprvsInstgAgt3 = new FinancialInstitutionIdentification18();
			finprvsInstgAgt3.setBICFI(BICFIPrvAg3);
			finprvsInstgAgt3.setNm(NamePrvAg3);
			ClearingSystemMemberIdentification2 clrSysMmbIdprvsInstgAgt3 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdprvsInstgAgt3.setMmbId(ClearingIdMmIdIPrvAg3);
			clrSysMmbIdprvsInstgAgt3.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdPrvAg3, null));
			finprvsInstgAgt3.setClrSysMmbId(clrSysMmbIdprvsInstgAgt3);
			fidprvsInstgAgt3.setFinInstnId(finprvsInstgAgt3);
		}
//     replaced by MX_To_MT72FullField

		return MX_To_MTStartingLineCharacter(MX_To_MT72FullField(fidInterAg2, fidInterAg3, fidprvsInstgAgt1, fidprvsInstgAgt2, fidprvsInstgAgt3, instruction, list, category, serviceLevel, local, fidCdtrAgt, SttlmMtd, fidDbtrAgt,BICFIFrom, BICFITo, exist));
	}

	public String convert_72_Pacs_009_001_08(List<String> list12) {
		String BICFIFrom = getValueByPath(list12, "Envelope/AppHdr/Fr/FIId/FinInstnId/BICFI");
		String BICFITo = getValueByPath(list12, "Envelope/AppHdr/To/FIId/FinInstnId/BICFI");
		String SttlmMtd = getValueByPath(list12, "Envelope/Document/FICdtTrf/GrpHdr/SttlmInf/SttlmMtd");
		String Prtry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Prtry");
		String code = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Cd");
		String codeLct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/LclInstrm/Cd");
		String prtryLct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/LclInstrm/Prtry");
		String BICFIInterAgt2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/BICFI");
		String CtryInterAgt2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/PstlAdr/Ctry");
		List<String> AdrInterAgt2 = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/PstlAdr/AdrLine");
		String NmInterAgt2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/Nm");
		String TwnNmInterAg2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/PstlAdr/TwnNm");
		String ClearingIdCdInterAgt2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdInterAgt2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt2/FinInstnId/ClrSysMmbId/MmbId");
		String BICFIInterAgt3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/BICFI");
		String CtryInterAgt3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/PstlAdr/Ctry");
		String NmInterAgt3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/Nm");
		String TwnNmInterAg3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/PstlAdr/TwnNm");
		String ClearingIdCdInterAgt3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdInterAgt3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrmyAgt3/FinInstnId/ClrSysMmbId/MmbId");
		List<String> Prtrys = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Prtry");
		List<String> codes = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Cd");
		List<String> instructionInfos = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/InstrForCdtrAgt/InstrInf");
		List<String> InstrForCds = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/InstrForCdtrAgt/Cd");
		String IdBranch = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/BrnchId/Id");
		String BICFICdtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/BICFI");
		String CtryCdtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Ctry");
		String BICFIDbtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/BICFI");
		String NmDbtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/Nm");
		String CtryDbtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/Ctry");
		String ClearingIdCdDbtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIDbtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/ClrSysMmbId/MmbId");
		String BICFIPrvAg1 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt1/FinInstnId/BICFI");
		String ClearingIdCdPrvAg1 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt1/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIPrvAg1 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt1/FinInstnId/ClrSysMmbId/MmbId");
		String NamePrvAg1 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt1/FinInstnId/Nm");
		String BICFIPrvAg2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt2/FinInstnId/BICFI");
		String ClearingIdCdPrvAg2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt2/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIPrvAg2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt2/FinInstnId/ClrSysMmbId/MmbId");
		String NamePrvAg2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt2/FinInstnId/Nm");
		String BICFIPrvAg3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt3/FinInstnId/BICFI");
		String ClearingIdCdPrvAg3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt3/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIPrvAg3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt3/FinInstnId/ClrSysMmbId/MmbId");
		String NamePrvAg3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PrvsInstgAgt3/FinInstnId/Nm");
		List<String> InstrInf = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/InstrForNxtAgt/InstrInf");
		String purposeCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Purp/Cd");
		String purposePrtry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Purp/Prtry");
		String unstructured = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/RltdRmtInf/Ustrd");
		String AccountIban = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/IBAN");
		String AccountOthr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/Id");
		String schmeNmCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/SchmeNm/Cd");
		boolean exist = false;
		if (AccountIban != null || AccountOthr != null || schmeNmCd != null)
			exist = true;




		//data for InstructionForNextAgent1
		List<InstructionForNextAgent1> list = null;
		int size = 0;
		if (codes != null)
			size = codes.size();
		if (Prtrys != null)
			size = Math.max(size, Prtrys.size());

		int size2 = 0;
		if (instructionInfos != null)
			size2 = instructionInfos.size();

		if (InstrForCds != null)
			size2 = InstrForCds.size();

		if (InstrInf != null)
			list = new ArrayList<>();
		for (int i = 0; InstrInf != null && i < InstrInf.size(); i++) {
			InstructionForNextAgent1 next = new InstructionForNextAgent1();
			next.setInstrInf(InstrInf.get(i));
			list.add(next);
		}
		//    data for IntrmyAgt2
		BranchAndFinancialInstitutionIdentification6 fidInterAg2 = null;
		if (BICFIInterAgt2 != null || CtryInterAgt2 != null || TwnNmInterAg2 != null || ClearingIdMmIdInterAgt2 != null || ClearingIdCdInterAgt2 != null || NmInterAgt2 != null) {
			fidInterAg2 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finInterAgt2 = new FinancialInstitutionIdentification18();
			finInterAgt2.setBICFI(BICFIInterAgt2);
			finInterAgt2.setNm(NmInterAgt2);
			PostalAddress24 pstlInterAgt2 = new PostalAddress24();
			pstlInterAgt2.setCtry(CtryInterAgt2);
			pstlInterAgt2.setTwnNm(TwnNmInterAg2);
			finInterAgt2.setPstlAdr(pstlInterAgt2);
			ClearingSystemMemberIdentification2 clrSysMmbIdInterAgt2 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdInterAgt2.setMmbId(ClearingIdMmIdInterAgt2);
			clrSysMmbIdInterAgt2.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdInterAgt2, null));
			finInterAgt2.setClrSysMmbId(clrSysMmbIdInterAgt2);
			fidInterAg2.setFinInstnId(finInterAgt2);
		}
//     data for IntrmyAgt3

		BranchAndFinancialInstitutionIdentification6 fidInterAg3 = null;
		if (BICFIInterAgt3 != null || CtryInterAgt3 != null || TwnNmInterAg3 != null || ClearingIdMmIdInterAgt3 != null || ClearingIdCdInterAgt3 != null || NmInterAgt3 != null) {
			fidInterAg3 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finInterAgt3 = new FinancialInstitutionIdentification18();
			finInterAgt3.setBICFI(BICFIInterAgt3);
			finInterAgt3.setNm(NmInterAgt3);
			PostalAddress24 pstlInterAgt3 = new PostalAddress24();
			pstlInterAgt3.setCtry(CtryInterAgt3);
			pstlInterAgt3.setTwnNm(TwnNmInterAg3);
			finInterAgt3.setPstlAdr(pstlInterAgt3);
			ClearingSystemMemberIdentification2 clrSysMmbIdInterAgt3 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdInterAgt3.setMmbId(ClearingIdMmIdInterAgt3);
			clrSysMmbIdInterAgt3.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdInterAgt3, null));
			finInterAgt3.setClrSysMmbId(clrSysMmbIdInterAgt3);
			fidInterAg3.setFinInstnId(finInterAgt3);
		}

//     for service level
		List<ServiceLevel8Choice> serviceLevel = null;
		if (size > 0)
			serviceLevel = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			ServiceLevel8Choice temp = new ServiceLevel8Choice();
			if (codes != null && i < codes.size())
				temp.setCd(codes.get(i));
			if (Prtrys != null && i < Prtrys.size())
				temp.setPrtry(Prtrys.get(i));
			serviceLevel.add(temp);
		}

//     for local instrument
		LocalInstrument2Choice local = null;
		if (codeLct != null ) {
			local = new LocalInstrument2Choice();
			local.setCd(codeLct);
			local.setPrtry(prtryLct);
		}
//     for category purprose
		CategoryPurpose1Choice category = null;
		if (code != null ) {
			category = new CategoryPurpose1Choice();
			category.setCd(code);
			category.setPrtry(Prtry);
		}

// for instruction for creditor agent
		List<InstructionForCreditorAgent2> instruction = null;
		if (InstrForCds != null || instructionInfos != null) {
			instruction = new ArrayList<>();

			for (int i = 0; i < size2; i++) {
				InstructionForCreditorAgent2 temp = new InstructionForCreditorAgent2();
				if (instructionInfos != null && i < instructionInfos.size())
					temp.setInstrInf(instructionInfos.get(i));
				if (InstrForCds != null && i < InstrForCds.size())
					temp.setCd(InstrForCds.get(i));
				instruction.add(temp);
			}
		}

//     for CdtrAgt
		BranchAndFinancialInstitutionIdentification6 fidCdtrAgt = null;
		if (BICFICdtrAgt != null || CtryCdtrAgt != null || IdBranch != null) {
			fidCdtrAgt = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finCdtrAgt = new FinancialInstitutionIdentification18();
			finCdtrAgt.setBICFI(BICFICdtrAgt);
			PostalAddress24 pstlCdtrAgt = new PostalAddress24();
			pstlCdtrAgt.setCtry(CtryCdtrAgt);
			finCdtrAgt.setPstlAdr(pstlCdtrAgt);
			fidCdtrAgt.setFinInstnId(finCdtrAgt);
			BranchData3 branch = new BranchData3(IdBranch);
			fidCdtrAgt.setBrnchId(branch);
		}

		//     for DbtrAgt
		BranchAndFinancialInstitutionIdentification6 fidDbtrAgt = null;
		if (BICFIDbtrAgt != null || CtryDbtrAgt != null || ClearingIdCdDbtrAgt != null || ClearingIdMmIdIDbtrAgt != null) {
			fidDbtrAgt = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finDbtrAgt = new FinancialInstitutionIdentification18();
			finDbtrAgt.setBICFI(BICFIDbtrAgt);
			PostalAddress24 pstlDbtrAgt = new PostalAddress24();
			pstlDbtrAgt.setCtry(CtryDbtrAgt);
			finDbtrAgt.setPstlAdr(pstlDbtrAgt);
			finDbtrAgt.setNm(NmDbtrAgt);
			fidDbtrAgt.setFinInstnId(finDbtrAgt);

			if (ClearingIdCdDbtrAgt != null || ClearingIdMmIdIDbtrAgt != null) {
				ClearingSystemMemberIdentification2 clr = new ClearingSystemMemberIdentification2();
				clr.setMmbId(ClearingIdMmIdIDbtrAgt);
				if (ClearingIdCdDbtrAgt != null)
					clr.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdDbtrAgt, null));
				finDbtrAgt.setClrSysMmbId(clr);
			}
		}

//     for prvsInstgAgt1
		BranchAndFinancialInstitutionIdentification6 fidprvsInstgAgt1 = null;
		if (BICFIPrvAg1 != null || NamePrvAg1 != null || ClearingIdMmIdIPrvAg1 != null || ClearingIdCdPrvAg1 != null) {
			fidprvsInstgAgt1 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finprvsInstgAgt1 = new FinancialInstitutionIdentification18();
			finprvsInstgAgt1.setBICFI(BICFIPrvAg1);
			finprvsInstgAgt1.setNm(NamePrvAg1);
			ClearingSystemMemberIdentification2 clrSysMmbIdprvsInstgAgt1 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdprvsInstgAgt1.setMmbId(ClearingIdMmIdIPrvAg1);
			clrSysMmbIdprvsInstgAgt1.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdPrvAg1, null));
			finprvsInstgAgt1.setClrSysMmbId(clrSysMmbIdprvsInstgAgt1);
			fidprvsInstgAgt1.setFinInstnId(finprvsInstgAgt1);
		}

		//    for prvsInstgAgt2
		BranchAndFinancialInstitutionIdentification6 fidprvsInstgAgt2 = null;
		if (BICFIPrvAg2 != null || NamePrvAg2 != null || ClearingIdMmIdIPrvAg2 != null || ClearingIdCdPrvAg2 != null) {
			fidprvsInstgAgt2 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finprvsInstgAgt2 = new FinancialInstitutionIdentification18();
			finprvsInstgAgt2.setBICFI(BICFIPrvAg2);
			finprvsInstgAgt2.setNm(NamePrvAg2);
			ClearingSystemMemberIdentification2 clrSysMmbIdprvsInstgAgt2 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdprvsInstgAgt2.setMmbId(ClearingIdMmIdIPrvAg2);
			clrSysMmbIdprvsInstgAgt2.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdPrvAg2, null));
			finprvsInstgAgt2.setClrSysMmbId(clrSysMmbIdprvsInstgAgt2);
			fidprvsInstgAgt2.setFinInstnId(finprvsInstgAgt2);
		}

		//    for prvsInstgAgt3
		BranchAndFinancialInstitutionIdentification6 fidprvsInstgAgt3 = null;
		if (BICFIPrvAg3 != null || NamePrvAg3 != null || ClearingIdMmIdIPrvAg3 != null || ClearingIdCdPrvAg3 != null) {
			new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finprvsInstgAgt3 = new FinancialInstitutionIdentification18();
			finprvsInstgAgt3.setBICFI(BICFIPrvAg3);
			finprvsInstgAgt3.setNm(NamePrvAg3);
			ClearingSystemMemberIdentification2 clrSysMmbIdprvsInstgAgt3 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdprvsInstgAgt3.setMmbId(ClearingIdMmIdIPrvAg3);
			clrSysMmbIdprvsInstgAgt3.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdPrvAg3, null));
			finprvsInstgAgt3.setClrSysMmbId(clrSysMmbIdprvsInstgAgt3);
			fidprvsInstgAgt3.setFinInstnId(finprvsInstgAgt3);
		}
//     replaced by MX_To_MT72FullField
//     Ustrd/
		RemittanceInformation16 remittance = null;
		if (unstructured != null) {
			remittance = new RemittanceInformation16();
			remittance.setUstrd(unstructured);
		}
		PaymentTypeInformation28 payment = new PaymentTypeInformation28();
		payment.setSvcLvl(serviceLevel);
		payment.setLclInstrm(local);
		payment.setCtgyPurp(category);
		Purpose2Choice purpose = null;
		if (purposeCd != null || purposePrtry != null) {
			purpose = new Purpose2Choice();
			purpose.setCd(purposeCd);
			purpose.setPrtry(purposeCd);
		}

		return MX_To_MT72FullField2(fidInterAg2, fidInterAg3, fidprvsInstgAgt1, fidprvsInstgAgt2, fidprvsInstgAgt3, instruction, list, category, SttlmMtd, fidDbtrAgt,BICFIFrom,BICFITo, remittance, payment, purpose, exist);
	}

	public String convert_72Cove_Pacs_009_001_08(List<String> list12) {
		String BICFIFrom = getValueByPath(list12, "Envelope/AppHdr/Fr/FIId/FinInstnId/BICFI");
		String BICFITo = getValueByPath(list12, "Envelope/AppHdr/To/FIId/FinInstnId/BICFI");
		String SttlmMtd = getValueByPath(list12, "Envelope/Document/FICdtTrf/GrpHdr/SttlmInf/SttlmMtd");
		String Prtry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Prtry");
		String code = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/CtgyPurp/Cd");
		String codeLct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/LclInstrm/Cd");
		String prtryLct = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/LclInstrm/Prtry");
		String BICFIInterAgt2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt2/FinInstnId/BICFI");
		String CtryInterAgt2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt2/FinInstnId/PstlAdr/Ctry");
		List<String> AdrInterAgt2 = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt2/FinInstnId/PstlAdr/AdrLine");
		String NmInterAgt2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt2/FinInstnId/Nm");
		String TwnNmInterAg2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt2/FinInstnId/PstlAdr/TwnNm");
		String ClearingIdCdInterAgt2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt2/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdInterAgt2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt2/FinInstnId/ClrSysMmbId/MmbId");
		String BICFIInterAgt3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt3/FinInstnId/BICFI");
		String CtryInterAgt3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt3/FinInstnId/PstlAdr/Ctry");
		String NmInterAgt3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt3/FinInstnId/Nm");
		String TwnNmInterAg3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt3/FinInstnId/PstlAdr/TwnNm");
		String ClearingIdCdInterAgt3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt3/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdInterAgt3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/IntrmyAgt3/FinInstnId/ClrSysMmbId/MmbId");
		List<String> Prtrys = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Prtry");
		List<String> codes = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/PmtTpInf/SvcLvl/Cd");
		List<String> instructionInfos = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/InstrForCdtrAgt/InstrInf");
		List<String> InstrForCds = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/InstrForCdtrAgt/Cd");
		String IdBranch = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/BrnchId/Id");
		String BICFICdtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/BICFI");
		String CtryCdtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/CdtrAgt/FinInstnId/PstlAdr/Ctry");
		String BICFIDbtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/BICFI");
		String NmDbtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/Nm");
		String CtryDbtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/PstlAdr/Ctry");
		String ClearingIdCdDbtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIDbtrAgt = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/DbtrAgt/FinInstnId/ClrSysMmbId/MmbId");
		String BICFIPrvAg1 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt1/FinInstnId/BICFI");
		String ClearingIdCdPrvAg1 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt1/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIPrvAg1 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt1/FinInstnId/ClrSysMmbId/MmbId");
		String NamePrvAg1 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt1/FinInstnId/Nm");
		String BICFIPrvAg2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt2/FinInstnId/BICFI");
		String ClearingIdCdPrvAg2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt2/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIPrvAg2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt2/FinInstnId/ClrSysMmbId/MmbId");
		String NamePrvAg2 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt2/FinInstnId/Nm");
		String BICFIPrvAg3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt3/FinInstnId/BICFI");
		String ClearingIdCdPrvAg3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt3/FinInstnId/ClrSysMmbId/ClrSysId/Cd");
		String ClearingIdMmIdIPrvAg3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt3/FinInstnId/ClrSysMmbId/MmbId");
		String NamePrvAg3 = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/PrvsInstgAgt3/FinInstnId/Nm");
		List<String> InstrInf = getValueByPath2(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/UndrlygCstmrCdtTrf/InstrForNxtAgt/InstrInf");
		String purposeCd = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Purp/Cd");
		String purposePrtry = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/Purp/Prtry");
		String unstructured = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/RltdRmtInf/Ustrd");

		String AccountIban = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/IBAN");
		String AccountOthr = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/Id");
		String schmeNmCd = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/GrpHdr/SttlmInf/SttlmAcct/Id/Othr/SchmeNm/Cd");
		boolean exist = false;
		if (AccountIban != null || AccountOthr != null || schmeNmCd != null)
			exist = true;


		//data for InstructionForNextAgent1
		List<InstructionForNextAgent1> list = null;
		int size = 0;
		if (codes != null)
			size = codes.size();
		if (Prtrys != null)
			size = Math.max(size, Prtrys.size());

		int size2 = 0;
		if (instructionInfos != null)
			size2 = instructionInfos.size();

		if (InstrForCds != null)
			size2 = InstrForCds.size();

		if (InstrInf != null)
			list = new ArrayList<>();
		for (int i = 0; InstrInf != null && i < InstrInf.size(); i++) {
			InstructionForNextAgent1 next = new InstructionForNextAgent1();
			next.setInstrInf(InstrInf.get(i));
			list.add(next);
		}
		//    data for IntrmyAgt2
		BranchAndFinancialInstitutionIdentification6 fidInterAg2 = null;
		if (BICFIInterAgt2 != null || CtryInterAgt2 != null || TwnNmInterAg2 != null || ClearingIdMmIdInterAgt2 != null || ClearingIdCdInterAgt2 != null || NmInterAgt2 != null) {
			fidInterAg2 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finInterAgt2 = new FinancialInstitutionIdentification18();
			finInterAgt2.setBICFI(BICFIInterAgt2);
			finInterAgt2.setNm(NmInterAgt2);
			PostalAddress24 pstlInterAgt2 = new PostalAddress24();
			pstlInterAgt2.setCtry(CtryInterAgt2);
			pstlInterAgt2.setTwnNm(TwnNmInterAg2);
			finInterAgt2.setPstlAdr(pstlInterAgt2);
			ClearingSystemMemberIdentification2 clrSysMmbIdInterAgt2 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdInterAgt2.setMmbId(ClearingIdMmIdInterAgt2);
			clrSysMmbIdInterAgt2.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdInterAgt2, null));
			finInterAgt2.setClrSysMmbId(clrSysMmbIdInterAgt2);
			fidInterAg2.setFinInstnId(finInterAgt2);
		}
//     data for IntrmyAgt3

		BranchAndFinancialInstitutionIdentification6 fidInterAg3 = null;
		if (BICFIInterAgt3 != null || CtryInterAgt3 != null || TwnNmInterAg3 != null || ClearingIdMmIdInterAgt3 != null || ClearingIdCdInterAgt3 != null || NmInterAgt3 != null) {
			fidInterAg3 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finInterAgt3 = new FinancialInstitutionIdentification18();
			finInterAgt3.setBICFI(BICFIInterAgt3);
			finInterAgt3.setNm(NmInterAgt3);
			PostalAddress24 pstlInterAgt3 = new PostalAddress24();
			pstlInterAgt3.setCtry(CtryInterAgt3);
			pstlInterAgt3.setTwnNm(TwnNmInterAg3);
			finInterAgt3.setPstlAdr(pstlInterAgt3);
			ClearingSystemMemberIdentification2 clrSysMmbIdInterAgt3 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdInterAgt3.setMmbId(ClearingIdMmIdInterAgt3);
			clrSysMmbIdInterAgt3.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdInterAgt3, null));
			finInterAgt3.setClrSysMmbId(clrSysMmbIdInterAgt3);
			fidInterAg3.setFinInstnId(finInterAgt3);
		}

//     for service level
		List<ServiceLevel8Choice> serviceLevel = null;
		if (size > 0)
			serviceLevel = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			ServiceLevel8Choice temp = new ServiceLevel8Choice();
			if (codes != null && i < codes.size())
				temp.setCd(codes.get(i));
			if (Prtrys != null && i < Prtrys.size())
				temp.setPrtry(Prtrys.get(i));
			serviceLevel.add(temp);
		}

//     for local instrument
		LocalInstrument2Choice local = null;
		if (codeLct != null ) {
			local = new LocalInstrument2Choice();
			local.setCd(codeLct);
			local.setPrtry(prtryLct);
		}
//     for category purprose
		CategoryPurpose1Choice category = null;
		if (code != null ) {
			category = new CategoryPurpose1Choice();
			category.setCd(code);
			category.setPrtry(Prtry);
		}

// for instruction for creditor agent
		List<InstructionForCreditorAgent2> instruction = null;
		if (InstrForCds == null && instructionInfos != null) {
			instruction = new ArrayList<>();

			for (int i = 0; i < size2; i++) {
				InstructionForCreditorAgent2 temp = new InstructionForCreditorAgent2();
				if (instructionInfos != null && i < instructionInfos.size())
					temp.setInstrInf(instructionInfos.get(i));
				instruction.add(temp);
			}
		}

//     for CdtrAgt
		BranchAndFinancialInstitutionIdentification6 fidCdtrAgt = null;
		if (BICFICdtrAgt != null || CtryCdtrAgt != null || IdBranch != null) {
			fidCdtrAgt = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finCdtrAgt = new FinancialInstitutionIdentification18();
			finCdtrAgt.setBICFI(BICFICdtrAgt);
			PostalAddress24 pstlCdtrAgt = new PostalAddress24();
			pstlCdtrAgt.setCtry(CtryCdtrAgt);
			finCdtrAgt.setPstlAdr(pstlCdtrAgt);
			fidCdtrAgt.setFinInstnId(finCdtrAgt);
			BranchData3 branch = new BranchData3(IdBranch);
			fidCdtrAgt.setBrnchId(branch);
		}

		//     for DbtrAgt
		BranchAndFinancialInstitutionIdentification6 fidDbtrAgt = null;
		if (BICFIDbtrAgt != null || CtryDbtrAgt != null || ClearingIdCdDbtrAgt != null || ClearingIdMmIdIDbtrAgt != null) {
			fidDbtrAgt = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finDbtrAgt = new FinancialInstitutionIdentification18();
			finDbtrAgt.setBICFI(BICFIDbtrAgt);
			PostalAddress24 pstlDbtrAgt = new PostalAddress24();
			pstlDbtrAgt.setCtry(CtryDbtrAgt);
			finDbtrAgt.setPstlAdr(pstlDbtrAgt);
			finDbtrAgt.setNm(NmDbtrAgt);
			fidDbtrAgt.setFinInstnId(finDbtrAgt);

			if (ClearingIdCdDbtrAgt != null || ClearingIdMmIdIDbtrAgt != null) {
				ClearingSystemMemberIdentification2 clr = new ClearingSystemMemberIdentification2();
				clr.setMmbId(ClearingIdMmIdIDbtrAgt);
				if (ClearingIdCdDbtrAgt != null)
					clr.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdDbtrAgt, null));
				finDbtrAgt.setClrSysMmbId(clr);
			}
		}

//     for prvsInstgAgt1
		BranchAndFinancialInstitutionIdentification6 fidprvsInstgAgt1 = null;
		if (BICFIPrvAg1 != null || NamePrvAg1 != null || ClearingIdMmIdIPrvAg1 != null || ClearingIdCdPrvAg1 != null) {
			fidprvsInstgAgt1 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finprvsInstgAgt1 = new FinancialInstitutionIdentification18();
			finprvsInstgAgt1.setBICFI(BICFIPrvAg1);
			finprvsInstgAgt1.setNm(NamePrvAg1);
			ClearingSystemMemberIdentification2 clrSysMmbIdprvsInstgAgt1 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdprvsInstgAgt1.setMmbId(ClearingIdMmIdIPrvAg1);
			clrSysMmbIdprvsInstgAgt1.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdPrvAg1, null));
			finprvsInstgAgt1.setClrSysMmbId(clrSysMmbIdprvsInstgAgt1);
			fidprvsInstgAgt1.setFinInstnId(finprvsInstgAgt1);
		}

		//    for prvsInstgAgt2
		BranchAndFinancialInstitutionIdentification6 fidprvsInstgAgt2 = null;
		if (BICFIPrvAg2 != null || NamePrvAg2 != null || ClearingIdMmIdIPrvAg2 != null || ClearingIdCdPrvAg2 != null) {
			fidprvsInstgAgt2 = new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finprvsInstgAgt2 = new FinancialInstitutionIdentification18();
			finprvsInstgAgt2.setBICFI(BICFIPrvAg2);
			finprvsInstgAgt2.setNm(NamePrvAg2);
			ClearingSystemMemberIdentification2 clrSysMmbIdprvsInstgAgt2 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdprvsInstgAgt2.setMmbId(ClearingIdMmIdIPrvAg2);
			clrSysMmbIdprvsInstgAgt2.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdPrvAg2, null));
			finprvsInstgAgt2.setClrSysMmbId(clrSysMmbIdprvsInstgAgt2);
			fidprvsInstgAgt2.setFinInstnId(finprvsInstgAgt2);
		}

		//    for prvsInstgAgt3
		BranchAndFinancialInstitutionIdentification6 fidprvsInstgAgt3 = null;
		if (BICFIPrvAg3 != null || NamePrvAg3 != null || ClearingIdMmIdIPrvAg3 != null || ClearingIdCdPrvAg3 != null) {
			new BranchAndFinancialInstitutionIdentification6();
			FinancialInstitutionIdentification18 finprvsInstgAgt3 = new FinancialInstitutionIdentification18();
			finprvsInstgAgt3.setBICFI(BICFIPrvAg3);
			finprvsInstgAgt3.setNm(NamePrvAg3);
			ClearingSystemMemberIdentification2 clrSysMmbIdprvsInstgAgt3 = new ClearingSystemMemberIdentification2();
			clrSysMmbIdprvsInstgAgt3.setMmbId(ClearingIdMmIdIPrvAg3);
			clrSysMmbIdprvsInstgAgt3.setClrSysId(new ClearingSystemIdentification2Choice(ClearingIdCdPrvAg3, null));
			finprvsInstgAgt3.setClrSysMmbId(clrSysMmbIdprvsInstgAgt3);
			fidprvsInstgAgt3.setFinInstnId(finprvsInstgAgt3);
		}
//     replaced by MX_To_MT72FullField
//     Ustrd/
		RemittanceInformation16 remittance = null;
		if (unstructured != null) {
			remittance = new RemittanceInformation16();
			remittance.setUstrd(unstructured);
		}
		PaymentTypeInformation28 payment = new PaymentTypeInformation28();
		payment.setSvcLvl(serviceLevel);
		payment.setLclInstrm(local);
		payment.setCtgyPurp(category);
		Purpose2Choice purpose = null;
		if (purposeCd != null || purposePrtry != null) {
			purpose = new Purpose2Choice();
			purpose.setCd(purposeCd);
			purpose.setPrtry(purposeCd);
		}
		return MX_To_MT72FullField(fidInterAg2, fidInterAg3, fidprvsInstgAgt1, fidprvsInstgAgt2, fidprvsInstgAgt3, instruction, list, category, serviceLevel, local, fidCdtrAgt, SttlmMtd, fidDbtrAgt,BICFIFrom, BICFITo, exist);
//     return MX_To_MT72FullField(fidInterAg2, fidInterAg3, fidprvsInstgAgt1, fidprvsInstgAgt2, fidprvsInstgAgt3, instruction, list, category, SttlmMtd, fidDbtrAgt,BICFIFrom,BICFITo, remittance, payment, purpose);
	}

	public String convert_32A_Pacs_009_001_08(List<String> list12) {
		String Amount = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrBkSttlmAmt");
		String Date = getValueByPath(list12, "Envelope/Document/FICdtTrf/CdtTrfTxInf/IntrBkSttlmDt");
		ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
		amount.setAmount(new BigDecimal(Amount.split("--")[0]));
		amount.setCurrency(Amount.split("--")[1]);
		CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
		Date = MX_To_MTDate(Date).substring(2, 6);
		return Date + obj.getCurrency() + obj.getFormattedAmount();
	}

	public String convert_32A_Pacs_008_001_08(List<String> list12) {
		String Amount = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrBkSttlmAmt");
		String Date = getValueByPath(list12, "Envelope/Document/FIToFICstmrCdtTrf/CdtTrfTxInf/IntrBkSttlmDt");
		ActiveOrHistoricCurrencyAndAmount amount = new ActiveOrHistoricCurrencyAndAmount();
		amount.setAmount(new BigDecimal(Amount.split("--")[0]));
		amount.setCurrency(Amount.split("--")[1]);
		CurrencyAmountObject obj = MX_To_MTCurrencyAmount(amount);
		Date = MX_To_MTDate(Date).substring(2, 6);
		return Date + obj.getCurrency() + obj.getFormattedAmount();
	}


	public String fonction_P(List<String> list12) {
		// Initialize the necessary objects
		StatusReasonInformation12 statusReasonInfo = new StatusReasonInformation12();
		PaymentTransaction110 transactionInfo = new PaymentTransaction110();
		OriginalGroupInformation29 orgnlGrpInf = new OriginalGroupInformation29();

		// Log the paths and values for debugging
		logger.debug("Paths and Values: {}", list12);

		// Retrieve values using the defined paths
		String rsnCd = getValueByPath(list12, "Envelope/Document/FIToFIPmtStsRpt/TxInfAndSts/StsRsnInf/Rsn/Cd");
		String orgEndToEndID = getValueByPath(list12, "Envelope/Document/FIToFIPmtStsRpt/TxInfAndSts/OrgnlEndToEndId");
		String orgnUETR = getValueByPath(list12, "Envelope/Document/FIToFIPmtStsRpt/TxInfAndSts/OrgnlUETR");
		String orgnlInstrId = getValueByPath(list12, "Envelope/Document/FIToFIPmtStsRpt/TxInfAndSts/OrgnlInstrId");
		String reasonPrtry = getValueByPath(list12,
				"Envelope/Document/FIToFIPmtStsRpt/TxInfAndSts/StsRsnInf/Rsn/Prtry");
		String orgnlMsgId = getValueByPath(list12,
				"Envelope/Document/FIToFIPmtStsRpt/TxInfAndSts/OrgnlGrpInf/OrgnlMsgId");
		List<String> addrInfo = getValueByPath2(list12,
				"Envelope/Document/FIToFIPmtStsRpt/TxInfAndSts/StsRsnInf/AddtlInf");
		String transactionStatus = getValueByPath(list12, "Envelope/Document/FIToFIPmtStsRpt/TxInfAndSts/TxSts");

		// Log retrieved values for debugging
		logger.info("Retrieved Rsn Cd: {}", rsnCd);
		logger.info("Retrieved Original End-To-End ID: {}", orgEndToEndID);
		logger.info("Retrieved Original UETR: {}", orgnUETR);
		logger.info("Retrieved Original Instruction ID: {}", orgnlInstrId);
		logger.info("Retrieved Reason Proprietary: {}", reasonPrtry);
		logger.info("Retrieved Original Message ID: {}", orgnlMsgId);
		logger.info("Retrieved Additional Information: {}", addrInfo);
		logger.info("Retrieved Transaction Status: {}", transactionStatus);

		// Set values in the status reason information object
		statusReasonInfo.setRsn(new StatusReason6Choice(rsnCd, reasonPrtry));
		statusReasonInfo.setAddtlInf(addrInfo);

		// Set values in the transaction information object
		transactionInfo.setOrgnlInstrId(orgnlInstrId);
		transactionInfo.setOrgnlEndToEndId(orgEndToEndID);
		transactionInfo.setOrgnlUETR(orgnUETR);
		transactionInfo.setTxSts(transactionStatus);

		// Set the original group information
		if (orgnlMsgId != null) {
			orgnlGrpInf.setOrgnlMsgId(orgnlMsgId);
		} else {
			logger.warn("Original message ID is null for path: Document/FIToFIPmtStsRpt/OrgnlGrpInf/OrgnlMsgId");
		}

		transactionInfo.setOrgnlGrpInf(orgnlGrpInf);

		// Call the method to convert to MT message format
		return MX_To_MT72Or79REJT(statusReasonInfo, transactionInfo, "79");
	}




	private static String convertMTReasonToMX(String mtReason) {
		// Simulate the lookup table (replace with your actual mapping)
		Map<String, String> reasonCodeMap = new HashMap<>();
		reasonCodeMap.put("AC03", "BE03");
		reasonCodeMap.put("AC05", "AC07");

		Pattern bilateralPattern = Pattern.compile("^[A-Z][A-Z0-9][0-9]{2}$");
		if (bilateralPattern.matcher(mtReason).matches() && mtReason.startsWith("X")) {
			return "NARR";
		}

		return reasonCodeMap.getOrDefault(mtReason, "NARR");
	}

	/******************************************/

	/****** TR026 ConvertToTag50 *************/



//  public boolean isCountryCode(String countryCode) {
//     boolean exists = false;
//     String query = "SELECT COUNT(*) FROM country WHERE code = ?";
//     try (Connection conn = dataSource.getConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
//        stmt.setString(1, countryCode);
//        ResultSet rs = stmt.executeQuery();
//        if (rs.next()) {
//           exists = rs.getInt(1) > 0; // Si le compte est supérieur à 0, le code existe
//        }
//     } catch (SQLException e) {
//        logger.error("Erreur base de données pour le country code ({}): {}", countryCode, e.getMessage());
//     }
//     return exists;
//  }

	/****** FIN TR026 ConvertToTag50 *************/
	public static String MX_To_MTStartingLineCharacter(String ans) {
		//    post condition postc004
		char temp[] = ans.toCharArray();
		for (int i = 0; i < temp.length; i++) {
			if (temp[i] == '\n') {
				if (temp[i + 1] == ':' || temp[i + 1] == '-') {
					temp[i + 1] = '.';
				}
			}
		}
		return new String(temp);
	}
}

