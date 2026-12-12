//Konfiguration für Post-Requests
String httpPostRequest(String path, String httpRequestData){
    HTTPClient http;
    String serverPath = serverName + "/api" + path;
    http.begin(serverPath.c_str());
    http.addHeader("Content-Type","application/json");

    int httpResponseCode = http.POST(httpRequestData);
    //"{\"rfid\":\"DB26ECD5\",\"uid\":\"2\"} 
    
    if (httpResponseCode>0) {
      Serial.print("HTTP Response code: ");
      Serial.println(httpResponseCode);
      return http.getString();
    } else {
      Serial.print("Error code: ");
      Serial.println(httpResponseCode);
      return "";
    }
}
// Konfiguration für Get-Requests
String httpGetRequest(String path){
    HTTPClient http;
    String serverPath = serverName + "/api" + path;
    http.begin(serverPath.c_str());
    int httpResponseCode = http.GET();

    if (httpResponseCode>0) {
      Serial.print("HTTP Response code: ");
      Serial.println(httpResponseCode);
      String payload = http.getString();
      return payload;

    } else {

      Serial.print("Error code: ");
      Serial.println(httpResponseCode);
      return "";
    }
}

//Web Anfragen Konfiguration
void handle_OnConnect() {
  server.send(200, "text/html", SendHTML()); 
}

// Eintragun der übermittelten Daten
void handle_Submit() {
  String ssid = "";
  String wpass = "";
  String raumNummer = "";
  String cpass = "";
  String serverAddresse = "";

  if((!server.hasArg("ssid")) || (!server.hasArg("wpass")) || (!server.hasArg("raumnummer")) || (!server.hasArg("serveraddresse")) || (!server.hasArg("cpass"))){
    server.send(200, "text/html", "<html><body><h1>Daten fehlen</h1><p>Es fehlen Daten, bitte trage alle Daten ein</p></body></html>");
    EEPROM.write(0, 0);
    EEPROM.commit();
    return;
  }
  
  if ((!server.arg("ssid").isEmpty()) && (!server.arg("wpass").isEmpty()) && (!server.arg("raumnummer").isEmpty()) && (!server.arg("serveraddresse").isEmpty()) && (!server.arg("cpass").isEmpty())) {

    ssid = server.arg("ssid");
    wpass = server.arg("wpass");
    raumNummer = server.arg("raumnummer");
    serverAddresse = server.arg("serveraddresse");
    cpass = server.arg("cpass");


    Serial.println("SSID: " + ssid);
    Serial.println("WLAN Password: " + wpass);

    //Speicherung der Daten im EEPROM
    EEPROM.writeByte(0, 1);
    
    EEPROM.writeByte(10, 0);

    EEPROM.writeString(100, ssid);

    EEPROM.writeString(200, wpass);

    EEPROM.writeString(300, raumNummer);

    EEPROM.writeString(400, cpass);

    EEPROM.writeString(500, serverAddresse);

    EEPROM.commit();

    //Client im normalen Modus neu starten
    server.send(200, "text/html", "<html><body><h1>Daten erhalten</h1><p>SSID: " + ssid + "</p><p>WLAN-Passwort: " + wpass + "</p><p>Server-Adresse: " + serverAddresse + "</p><p>Raumnummer: " + raumNummer + "</p><p>Server-Passwort: " + cpass + "</p></body></html>");
    delay(200);
    ESP.restart();

  } else {

    //Input ist fehlerhaft
    server.send(200, "text/html", "<html><body><h1>Daten fehlen</h1><p>Es fehlen Daten, bitte trage alle Daten ein</p></body></html>");
    EEPROM.write(0, 0);
    EEPROM.commit();
    
  }
}