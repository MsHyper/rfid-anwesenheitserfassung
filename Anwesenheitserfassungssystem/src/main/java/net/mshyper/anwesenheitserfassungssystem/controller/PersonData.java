package net.mshyper.anwesenheitserfassungssystem.controller;


/**
 * Klasse die für die das Mapping des Request Body für die Post-Endpunkt
 * setUnterrichtenderLehrer und setAnwesenheit verwendet wird.
 */
public class PersonData {

    /**
     * "rfid" im Request-Body.
     */
    private String rfid;

    /**
     * "uid" im Request-Body.
     */
    private String uid;

    /**
     * "verspaetung" im Request-Body.
     */
    private int verspaetung;

    /**
     * "cpass" im Request-Body.
     */
    private String cpass;

    /**
     * "raum" im Request-Body.
     */
    private String raum;

    /**
     * Der Konstruktor initialisiert jedes Attribut.
     * @param rfid Der entsprechend zu initialisierende Wert
     * @param uid Der entsprechend zu initialisierende Wert
     * @param verspaetung Der entsprechend zu initialisierende Wert
     * @param cpass Der entsprechend zu initialisierende Wert
     */
    public PersonData(String rfid, String uid, int verspaetung, String cpass) {
        this.cpass = cpass;
        this.rfid = rfid;
        this.uid = uid;
        this.verspaetung = verspaetung;
    }

    public String getRfid() {
        return rfid;
    }

    public void setRfid(String rfid) {
        this.rfid = rfid;
    }

    public String getUid() {
        return uid;
    }


    public int getVerspaetung() {
        return verspaetung;
    }


    public String getCpass() {
        return cpass;
    }

    public void setRaum(String raum) {
        this.raum = raum;
    }

    public String getRaum() {
        return raum;
    }

}
