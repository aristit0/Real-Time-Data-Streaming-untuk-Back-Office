package com.jalin.transform_atmc.model.avro;
import id.datalabs.transactions.TrxDataCons;

import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.util.TimeZone;

/**
 * POJO untuk bekerja di layer aplikasi.
 * Catatan penting:
 *  - Ini BUKAN Avro SpecificRecord. Untuk publish ke Kafka pakai kelas Avro hasil generate:
 *      id.datalabs.transactions.TrxDataCons
 *  - Gunakan helper toAvro()/fromAvro() di bawah untuk konversi.
 */
public class TrxDataCons {

    private Long id;

    private Integer TRX_STS;
    private String  TRX_DATE;   // yyMMdd
    private String  TRX_TIME;   // HHmmss
    private String  TERMINAL_CODE;
    private String  CARD_NUMBER;        // encrypted by default
    private String  MTI;
    private String  PROC_CODE;
    private String  AMOUNT;
    private String  RESP_CODE;
    private String  ACQUIRER;
    private String  ISSUER;
    private String  REF_NUMBER;
    private String  BIT11;
    private String  BIT32;
    private String  BIT38;
    private String  BIT43;
    private String  BIT49;
    private String  RCV_DATE;
    private String  RCV_TIME;

    /** Avro sink schema: logicalType=DATE (int, days since epoch). Disimpan sebagai Date (UTC 00:00). */
    private Date    BUSINESS_DATE;

    private Integer CHANNEL_TYPE_ID;
    private String  DESTINATION;
    private String  DESTINATION_ACCOUNT;
    private String  DESTINATION_OWNER;
    private Integer TRANSFER_INDICATOR;
    private String  ADDITIONAL_RESP_CODE;
    private String  POINT_OF_SERVICE;
    private String  BIT55;
    private String  BILLER;
    private String  BIT102;
    private String  TRANSACTION_DATA;
    private String  MT_ORDER_ID;
    private String  DE48;
    private String  DE28;
    private String  MC;
    private String  MT;
    private String  DE127;
    private String  DE100;
    private String  DE32;
    private Integer REVERSAL;
    private String  RC_REVERSAL;
    private String  UUID;
    private String  TRX_CATEGORY;     // contoh: "N"
    private String  TRX_REASON_CODE;  // contoh: "0"
    private String  REVERSAL_REASON;

    private String  CARD_NUMBER_PLAIN;
    private Long    INDEX_INVOICE;
    private String  BANK_INVOICE;
    private Integer TIER_LEVEL_INVOICE;
    private String  RC_INVOICE;
    private String  PC_APPROACH;
    private String  PC_APPROACH_ENC;

    public TrxDataCons() {}

    // ======== GETTER / SETTER (potongan) ========
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getTRX_STS() { return TRX_STS; }
    public void setTRX_STS(Integer TRX_STS) { this.TRX_STS = TRX_STS; }
    public String getTRX_DATE() { return TRX_DATE; }
    public void setTRX_DATE(String TRX_DATE) { this.TRX_DATE = TRX_DATE; }
    public String getTRX_TIME() { return TRX_TIME; }
    public void setTRX_TIME(String TRX_TIME) { this.TRX_TIME = TRX_TIME; }
    public String getTERMINAL_CODE() { return TERMINAL_CODE; }
    public void setTERMINAL_CODE(String TERMINAL_CODE) { this.TERMINAL_CODE = TERMINAL_CODE; }
    public String getCARD_NUMBER() { return CARD_NUMBER; }
    public void setCARD_NUMBER(String CARD_NUMBER) { this.CARD_NUMBER = CARD_NUMBER; }
    public String getMTI() { return MTI; }
    public void setMTI(String MTI) { this.MTI = MTI; }
    public String getPROC_CODE() { return PROC_CODE; }
    public void setPROC_CODE(String PROC_CODE) { this.PROC_CODE = PROC_CODE; }
    public String getAMOUNT() { return AMOUNT; }
    public void setAMOUNT(String AMOUNT) { this.AMOUNT = AMOUNT; }
    public String getRESP_CODE() { return RESP_CODE; }
    public void setRESP_CODE(String RESP_CODE) { this.RESP_CODE = RESP_CODE; }
    public String getACQUIRER() { return ACQUIRER; }
    public void setACQUIRER(String ACQUIRER) { this.ACQUIRER = ACQUIRER; }
    public String getISSUER() { return ISSUER; }
    public void setISSUER(String ISSUER) { this.ISSUER = ISSUER; }
    public String getREF_NUMBER() { return REF_NUMBER; }
    public void setREF_NUMBER(String REF_NUMBER) { this.REF_NUMBER = REF_NUMBER; }
    public String getBIT11() { return BIT11; }
    public void setBIT11(String BIT11) { this.BIT11 = BIT11; }
    public String getBIT32() { return BIT32; }
    public void setBIT32(String BIT32) { this.BIT32 = BIT32; }
    public String getBIT38() { return BIT38; }
    public void setBIT38(String BIT38) { this.BIT38 = BIT38; }
    public String getBIT43() { return BIT43; }
    public void setBIT43(String BIT43) { this.BIT43 = BIT43; }
    public String getBIT49() { return BIT49; }
    public void setBIT49(String BIT49) { this.BIT49 = BIT49; }
    public String getRCV_DATE() { return RCV_DATE; }
    public void setRCV_DATE(String RCV_DATE) { this.RCV_DATE = RCV_DATE; }
    public String getRCV_TIME() { return RCV_TIME; }
    public void setRCV_TIME(String RCV_TIME) { this.RCV_TIME = RCV_TIME; }
    public Date getBUSINESS_DATE() { return BUSINESS_DATE; }
    public void setBUSINESS_DATE(Date BUSINESS_DATE) { this.BUSINESS_DATE = BUSINESS_DATE; }
    public Integer getCHANNEL_TYPE_ID() { return CHANNEL_TYPE_ID; }
    public void setCHANNEL_TYPE_ID(Integer CHANNEL_TYPE_ID) { this.CHANNEL_TYPE_ID = CHANNEL_TYPE_ID; }
    public String getDESTINATION() { return DESTINATION; }
    public void setDESTINATION(String DESTINATION) { this.DESTINATION = DESTINATION; }
    public String getDESTINATION_ACCOUNT() { return DESTINATION_ACCOUNT; }
    public void setDESTINATION_ACCOUNT(String DESTINATION_ACCOUNT) { this.DESTINATION_ACCOUNT = DESTINATION_ACCOUNT; }
    public String getDESTINATION_OWNER() { return DESTINATION_OWNER; }
    public void setDESTINATION_OWNER(String DESTINATION_OWNER) { this.DESTINATION_OWNER = DESTINATION_OWNER; }
    public Integer getTRANSFER_INDICATOR() { return TRANSFER_INDICATOR; }
    public void setTRANSFER_INDICATOR(Integer TRANSFER_INDICATOR) { this.TRANSFER_INDICATOR = TRANSFER_INDICATOR; }
    public String getADDITIONAL_RESP_CODE() { return ADDITIONAL_RESP_CODE; }
    public void setADDITIONAL_RESP_CODE(String ADDITIONAL_RESP_CODE) { this.ADDITIONAL_RESP_CODE = ADDITIONAL_RESP_CODE; }
    public String getPOINT_OF_SERVICE() { return POINT_OF_SERVICE; }
    public void setPOINT_OF_SERVICE(String POINT_OF_SERVICE) { this.POINT_OF_SERVICE = POINT_OF_SERVICE; }
    public String getBIT55() { return BIT55; }
    public void setBIT55(String BIT55) { this.BIT55 = BIT55; }
    public String getBILLER() { return BILLER; }
    public void setBILLER(String BILLER) { this.BILLER = BILLER; }
    public String getBIT102() { return BIT102; }
    public void setBIT102(String BIT102) { this.BIT102 = BIT102; }
    public String getTRANSACTION_DATA() { return TRANSACTION_DATA; }
    public void setTRANSACTION_DATA(String TRANSACTION_DATA) { this.TRANSACTION_DATA = TRANSACTION_DATA; }
    public String getMT_ORDER_ID() { return MT_ORDER_ID; }
    public void setMT_ORDER_ID(String MT_ORDER_ID) { this.MT_ORDER_ID = MT_ORDER_ID; }
    public String getDE48() { return DE48; }
    public void setDE48(String DE48) { this.DE48 = DE48; }
    public String getDE28() { return DE28; }
    public void setDE28(String DE28) { this.DE28 = DE28; }
    public String getMC() { return MC; }
    public void setMC(String MC) { this.MC = MC; }
    public String getMT() { return MT; }
    public void setMT(String MT) { this.MT = MT; }
    public String getDE127() { return DE127; }
    public void setDE127(String DE127) { this.DE127 = DE127; }
    public String getDE100() { return DE100; }
    public void setDE100(String DE100) { this.DE100 = DE100; }
    public String getDE32() { return DE32; }
    public void setDE32(String DE32) { this.DE32 = DE32; }
    public Integer getREVERSAL() { return REVERSAL; }
    public void setREVERSAL(Integer REVERSAL) { this.REVERSAL = REVERSAL; }
    public String getRC_REVERSAL() { return RC_REVERSAL; }
    public void setRC_REVERSAL(String RC_REVERSAL) { this.RC_REVERSAL = RC_REVERSAL; }
    public String getUUID() { return UUID; }
    public void setUUID(String UUID) { this.UUID = UUID; }
    public String getTRX_CATEGORY() { return TRX_CATEGORY; }
    public void setTRX_CATEGORY(String TRX_CATEGORY) { this.TRX_CATEGORY = TRX_CATEGORY; }
    public String getTRX_REASON_CODE() { return TRX_REASON_CODE; }
    public void setTRX_REASON_CODE(String TRX_REASON_CODE) { this.TRX_REASON_CODE = TRX_REASON_CODE; }
    public String getREVERSAL_REASON() { return REVERSAL_REASON; }
    public void setREVERSAL_REASON(String REVERSAL_REASON) { this.REVERSAL_REASON = REVERSAL_REASON; }
    public String getCARD_NUMBER_PLAIN() { return CARD_NUMBER_PLAIN; }
    public void setCARD_NUMBER_PLAIN(String CARD_NUMBER_PLAIN) { this.CARD_NUMBER_PLAIN = CARD_NUMBER_PLAIN; }
    public Long getINDEX_INVOICE() { return INDEX_INVOICE; }
    public void setINDEX_INVOICE(Long INDEX_INVOICE) { this.INDEX_INVOICE = INDEX_INVOICE; }
    public String getBANK_INVOICE() { return BANK_INVOICE; }
    public void setBANK_INVOICE(String BANK_INVOICE) { this.BANK_INVOICE = BANK_INVOICE; }
    public Integer getTIER_LEVEL_INVOICE() { return TIER_LEVEL_INVOICE; }
    public void setTIER_LEVEL_INVOICE(Integer TIER_LEVEL_INVOICE) { this.TIER_LEVEL_INVOICE = TIER_LEVEL_INVOICE; }
    public String getRC_INVOICE() { return RC_INVOICE; }
    public void setRC_INVOICE(String RC_INVOICE) { this.RC_INVOICE = RC_INVOICE; }
    public String getPC_APPROACH() { return PC_APPROACH; }
    public void setPC_APPROACH(String PC_APPROACH) { this.PC_APPROACH = PC_APPROACH; }
    public String getPC_APPROACH_ENC() { return PC_APPROACH_ENC; }
    public void setPC_APPROACH_ENC(String PC_APPROACH_ENC) { this.PC_APPROACH_ENC = PC_APPROACH_ENC; }

    // ======== UTIL: DATE <-> days since epoch (UTC) ========
    private static int dateToDays(Date d) {
        if (d == null) return 0;
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(d);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long millis = cal.getTimeInMillis();
        return (int) (millis / 86_400_000L);
    }

    private static Date daysToDate(Integer days) {
        if (days == null) return null;
        long millis = days.longValue() * 86_400_000L;
        return new Date(millis);
    }

    // ======== KONVERSI: POJO <-> Avro (generated class) ========
    public id.datalabs.transactions.TrxDataCons toAvro() {
        id.datalabs.transactions.TrxDataCons a = new id.datalabs.transactions.TrxDataCons();

        a.setId(this.id);

        a.setTRX_STS(this.TRX_STS);
        a.setTRX_DATE(this.TRX_DATE);
        a.setTRX_TIME(this.TRX_TIME);
        a.setTERMINAL_CODE(this.TERMINAL_CODE);
        a.setCARD_NUMBER(this.CARD_NUMBER);
        a.setMTI(this.MTI);
        a.setPROC_CODE(this.PROC_CODE);
        a.setAMOUNT(this.AMOUNT);
        a.setRESP_CODE(this.RESP_CODE);
        a.setACQUIRER(this.ACQUIRER);
        a.setISSUER(this.ISSUER);
        a.setREF_NUMBER(this.REF_NUMBER);
        a.setBIT11(this.BIT11);
        a.setBIT32(this.BIT32);
        a.setBIT38(this.BIT38);
        a.setBIT43(this.BIT43);
        a.setBIT49(this.BIT49);
        a.setRCV_DATE(this.RCV_DATE);
        a.setRCV_TIME(this.RCV_TIME);

        a.setBUSINESS_DATE(this.BUSINESS_DATE == null ? null : dateToDays(this.BUSINESS_DATE));

        a.setCHANNEL_TYPE_ID(this.CHANNEL_TYPE_ID);
        a.setDESTINATION(this.DESTINATION);
        a.setDESTINATION_ACCOUNT(this.DESTINATION_ACCOUNT);
        a.setDESTINATION_OWNER(this.DESTINATION_OWNER);
        a.setTRANSFER_INDICATOR(this.TRANSFER_INDICATOR);
        a.setADDITIONAL_RESP_CODE(this.ADDITIONAL_RESP_CODE);
        a.setPOINT_OF_SERVICE(this.POINT_OF_SERVICE);
        a.setBIT55(this.BIT55);
        a.setBILLER(this.BILLER);
        a.setBIT102(this.BIT102);
        a.setTRANSACTION_DATA(this.TRANSACTION_DATA);
        a.setMT_ORDER_ID(this.MT_ORDER_ID);
        a.setDE48(this.DE48);
        a.setDE28(this.DE28);
        a.setMC(this.MC);
        a.setMT(this.MT);
        a.setDE127(this.DE127);
        a.setDE100(this.DE100);
        a.setDE32(this.DE32);
        a.setREVERSAL(this.REVERSAL);
        a.setRC_REVERSAL(this.RC_REVERSAL);
        a.setUUID(this.UUID);
        a.setTRX_CATEGORY(this.TRX_CATEGORY);
        a.setTRX_REASON_CODE(this.TRX_REASON_CODE);
        a.setREVERSAL_REASON(this.REVERSAL_REASON);
        a.setCARD_NUMBER_PLAIN(this.CARD_NUMBER_PLAIN);
        a.setINDEX_INVOICE(this.INDEX_INVOICE);
        a.setBANK_INVOICE(this.BANK_INVOICE);
        a.setTIER_LEVEL_INVOICE(this.TIER_LEVEL_INVOICE);
        a.setRC_INVOICE(this.RC_INVOICE);
        a.setPC_APPROACH(this.PC_APPROACH);
        a.setPC_APPROACH_ENC(this.PC_APPROACH_ENC);

        return a;
    }

    public static TrxDataCons fromAvro(id.datalabs.transactions.TrxDataCons a) {
        if (a == null) return null;
        TrxDataCons p = new TrxDataCons();

        p.setId(a.getId());

        p.setTRX_STS(a.getTRX_STS());
        p.setTRX_DATE(a.getTRX_DATE());
        p.setTRX_TIME(a.getTRX_TIME());
        p.setTERMINAL_CODE(a.getTERMINAL_CODE());
        p.setCARD_NUMBER(a.getCARD_NUMBER());
        p.setMTI(a.getMTI());
        p.setPROC_CODE(a.getPROC_CODE());
        p.setAMOUNT(a.getAMOUNT());
        p.setRESP_CODE(a.getRESP_CODE());
        p.setACQUIRER(a.getACQUIRER());
        p.setISSUER(a.getISSUER());
        p.setREF_NUMBER(a.getREF_NUMBER());
        p.setBIT11(a.getBIT11());
        p.setBIT32(a.getBIT32());
        p.setBIT38(a.getBIT38());
        p.setBIT43(a.getBIT43());
        p.setBIT49(a.getBIT49());
        p.setRCV_DATE(a.getRCV_DATE());
        p.setRCV_TIME(a.getRCV_TIME());

        p.setBUSINESS_DATE(daysToDate(a.getBUSINESS_DATE()));

        p.setCHANNEL_TYPE_ID(a.getCHANNEL_TYPE_ID());
        p.setDESTINATION(a.getDESTINATION());
        p.setDESTINATION_ACCOUNT(a.getDESTINATION_ACCOUNT());
        p.setDESTINATION_OWNER(a.getDESTINATION_OWNER());
        p.setTRANSFER_INDICATOR(a.getTRANSFER_INDICATOR());
        p.setADDITIONAL_RESP_CODE(a.getADDITIONAL_RESP_CODE());
        p.setPOINT_OF_SERVICE(a.getPOINT_OF_SERVICE());
        p.setBIT55(a.getBIT55());
        p.setBILLER(a.getBILLER());
        p.setBIT102(a.getBIT102());
        p.setTRANSACTION_DATA(a.getTRANSACTION_DATA());
        p.setMT_ORDER_ID(a.getMT_ORDER_ID());
        p.setDE48(a.getDE48());
        p.setDE28(a.getDE28());
        p.setMC(a.getMC());
        p.setMT(a.getMT());
        p.setDE127(a.getDE127());
        p.setDE100(a.getDE100());
        p.setDE32(a.getDE32());
        p.setREVERSAL(a.getREVERSAL());
        p.setRC_REVERSAL(a.getRC_REVERSAL());
        p.setUUID(a.getUUID());
        p.setTRX_CATEGORY(a.getTRX_CATEGORY());
        p.setTRX_REASON_CODE(a.getTRX_REASON_CODE());
        p.setREVERSAL_REASON(a.getREVERSAL_REASON());
        p.setCARD_NUMBER_PLAIN(a.getCARD_NUMBER_PLAIN());
        p.setINDEX_INVOICE(a.getINDEX_INVOICE());
        p.setBANK_INVOICE(a.getBANK_INVOICE());
        p.setTIER_LEVEL_INVOICE(a.getTIER_LEVEL_INVOICE());
        p.setRC_INVOICE(a.getRC_INVOICE());
        p.setPC_APPROACH(a.getPC_APPROACH());
        p.setPC_APPROACH_ENC(a.getPC_APPROACH_ENC());

        return p;
    }

    @Override public String toString() {
        return "TrxDataCons{id=" + id + ", MT=" + MT + ", MTI=" + MTI + ", REF=" + REF_NUMBER + "}";
    }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TrxDataCons)) return false;
        TrxDataCons that = (TrxDataCons) o;
        return Objects.equals(id, that.id);
    }
    @Override public int hashCode() { return Objects.hash(id); }
}