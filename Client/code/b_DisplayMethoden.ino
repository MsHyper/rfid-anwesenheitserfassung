//Vereinfachte Methode um Text anzuzeigen
void displayPrint(int16_t x, int16_t y, String text, uint16_t size){
  display.setTextColor(size);
  display.setTextColor(WHITE);
  display.setCursor(x, y);
  display.print(text);
}

// Methode zum löschen des Display Inhalts ohne die standard Daten zu löschen
void clearDisplay(bool disSTDINF, bool rfid){
  display.clearDisplay();
  display.drawBitmap(0, 0, background, 128, 64, WHITE);
  
  if(rfid == true){
    displayPrint(0, 54, "Warte auf RFID...");
  }
  
  if(disSTDINF == true){
    if(!stundenInfo.isNull()){
      String kurs = stundenInfo["Kurs"];
      String lehrer = stundenInfo["Lehrer"];
      String beginnString = String(beginn.tm_hour) + ":" + (beginn.tm_min < 10 ? "0" : "") + String(beginn.tm_min);
      String endeString = String(ende.tm_hour) + ":" + (ende.tm_min < 10 ? "0" : "") + String(ende.tm_min); 
      displayPrint(0, 8, "Kurs:" + kurs);
      displayPrint(0, 18, "Lehrer:" + lehrer);
    
      if(lehrerRegistriert){
        displayPrint(0, 28,  "laeuft...");
        displayPrint(0, 38,  "Ende " + endeString +  "Uhr");
      } else  {
        displayPrint(0, 28,  beginnString + "-" + endeString +  "Uhr");
      }
    } else {
        displayPrint(0, 8,  "Keine Stunde");
        displayPrint(0, 18,  "verfuegbar");
        
    }
  }
  display.display();
}