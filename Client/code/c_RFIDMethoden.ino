// Gibt die RFID zurück wenn vorhanden
String readRfid(){
  if ( ! rfid.PICC_IsNewCardPresent())
    return "-1";

  if ( ! rfid.PICC_ReadCardSerial())
    return "-1";

  MFRC522::PICC_Type piccType = rfid.PICC_GetType(rfid.uid.sak);
    
  if (piccType != MFRC522::PICC_TYPE_MIFARE_MINI &&  
    piccType != MFRC522::PICC_TYPE_MIFARE_1K &&
    piccType != MFRC522::PICC_TYPE_MIFARE_4K) {
    Serial.println(F("Can not read tag"));
    return "-1";
  }

  String RFIDString = returnHexString(rfid.uid.uidByte, rfid.uid.size);   
  return RFIDString;
}

String returnHexString(byte *buffer, byte bufferSize) {
  String uid;
  for (byte i = 0; i < bufferSize; i++) {
    if(buffer[i] < 0x10){
      uid += "0";
    }
    uid += String(buffer[i], HEX);
  }

  uid.toUpperCase();

  return uid;
}