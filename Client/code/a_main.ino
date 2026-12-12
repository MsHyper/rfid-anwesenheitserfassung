#include <WiFi.h>
#include <WebServer.h>
#include <EEPROM.h>
#include <SPI.h>
#include <MFRC522.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>
#include <Wire.h>
#include <HTTPClient.h>
#include <ArduinoJson.h>
#include "time.h"

//Display Daten und Parameter
#define SCREEN_WIDTH 128 
#define SCREEN_HEIGHT 64 
#define OLED_RESET     -1
#define SCREEN_ADDRESS 0x3C
Adafruit_SSD1306 display(SCREEN_WIDTH, SCREEN_HEIGHT, &Wire, OLED_RESET);

//RFID (Libary muss repariert werden, um RFID zu nutzen)
#define SS_PIN 5
#define RST_PIN 0
MFRC522 rfid(SS_PIN, RST_PIN);
MFRC522::MIFARE_Key key;

//Button Ports
#define BUTTON_ONE 25
#define BUTTON_TWO 26

//EEPROM Speicher größe
#define EEPROM_SIZE 700

//Button Variablen
int  valB1 = 0;
int valB2 = 0;

//Zeitserver Setup
const char *ntpServer1 = "europe.pool.ntp.org";
const char *ntpServer2 = "pool.ntp.org";
const char *time_zone = "CET-1CEST,M3.5.0,M10.5.0/3";
struct tm timeinfo;

//Wlan Daten
String ssid     = "AES_Client";
String password = "aes_cl01";

//Server Daten
String serverName = "";
String raumnummer = ""; 
String cpass = "";

//Client masterRFID Karte
String masterRfid = "";

//Unterrichtsabfragedaten
JsonDocument stundenInfo;
struct tm beginn = {};
struct tm ende = {};

//Requestintervall Unterrichtsdaten
unsigned long requestpreviousMillis = 180000; 
const long requestInterval = 180000; //1800000

//Request Intervall RFID
unsigned long previousMillis = 0;
const long interval = 5000;

// Lehrer Daten
bool lehrerRegistriert = false;
time_t lehrerTime;


//Webserver für Setup mode
WebServer server(80);

//Funktionen
void displayPrint(int16_t x, int16_t y, String text, uint16_t size = 1);
void clearDisplay(bool disSTDINF = true, bool rfid = true);
void updateUnterrichtsDaten();

void setup() {
  //Generelles Setup

  //Button Ports werden zugewiesen
  pinMode(BUTTON_ONE, INPUT);
  pinMode(BUTTON_TWO, INPUT);

  //Display wird gestartet
  if(!display.begin(SSD1306_SWITCHCAPVCC, SCREEN_ADDRESS)) {
    Serial.println(F("SSD1306 allocation failed"));
    for(;;); 
  }
  display.display();

  //RFID modul wird gestartet
  SPI.begin();
  rfid.PCD_Init();

  //EEPROM wird simuliert
  EEPROM.begin(EEPROM_SIZE);

  //Serial wird gestartet
  Serial.begin(115200);


  delay(500);

  //Überprüfung des Modus
  bool mode = EEPROM.readByte(0);

  if(!mode){
    //Setupmodus

    //Wlan Access Point Modus wird gestartet
    WiFi.mode(WIFI_AP);
    WiFi.softAP(ssid, password);

    //IP Addresse für die Konfiguration wird auf dem Display angezeigt
    display.setTextSize(1);
    display.setTextColor(WHITE);
    display.setCursor(0, 10);
    display.clearDisplay();

    display.println("Bereit zum Einrichten");
    display.println("");
    display.display();
    display.println("IP: ");
    display.print(WiFi.softAPIP());
    display.display();

    //Web Anfragen werden configuriert
    server.on("/", handle_OnConnect);
    server.on("/submit", HTTP_POST, handle_Submit);

    //Server wird gestartet
    server.begin();
    while(true){
      server.handleClient();
    }


  } else {
    //Setup normaler Modus

    clearDisplay(false, false);

    // Oberfläche wärend der Wlan verwindung wird angezeigt
    displayPrint(4, 32, "Verbinde...");
    displayPrint(4, 10, "Abbruch ->");
    display.display();

    //AP Wlandaten werden überschrieben
    ssid = EEPROM.readString(100);
    password = EEPROM.readString(200);
    raumnummer = EEPROM.readString(300);
    cpass = EEPROM.readString(400);
    serverName = EEPROM.readString(500);

    //Verbindung mit angegebendem Wlan wird versucht herzustellen
    WiFi.mode(WIFI_STA);
    WiFi.begin(ssid, password);

    bool first = EEPROM.readByte(10);
    

    if(first == 1){
      masterRfid = EEPROM.readString(600);
    }

    while (WiFi.status() != WL_CONNECTED) {
      
      valB1 = digitalRead(BUTTON_ONE);
      if(valB1 == HIGH){
        resetButtonLogic();
      }
    }
    Serial.println("Successfully connected");
  
    //Nach Verbindung mit Wlan Konfiguration
    
    //Erstes Mal im Normalen Modus
    if(first == 0){
      String httpRequestData = "{ \"cpass\": \"" + cpass + "\" }";
                              
      String response = httpPostRequest("/getMasterPassword", httpRequestData);
      masterRfid = response;
      if(response != ""){
          EEPROM.writeString(600, masterRfid);
          EEPROM.writeByte(10, 1);
          
      } else {
        EEPROM.writeString(600, "");
      }
      EEPROM.commit();
    }

    //Zeit Server werden eingerichtet
    configTime(0, 0, ntpServer1, ntpServer2);
    setenv("TZ", time_zone, 1);
    tzset();

    while(true){
    //Überprüfung ob die Zeit verfügbar ist.
      if (!getLocalTime(&timeinfo)) {
      Serial.println("keine Zeit verfügbar");
      } else {
        Serial.println(&timeinfo, "%A, %B %d %Y %H:%M:%S");
        break;

      }
    }
    clearDisplay();
  }

  //Fix für die Unterrichtszeitverschiebung
  updateUnterrichtsDaten();

}

//Mainloop
void loop() {

  time_t currentTime = time(NULL);

  //Überprüfung ob Stunde vorhanden
  if(!stundenInfo.isNull()){

    //Zurücksetzen der Daten, wenn die Stunde vorbei ist
    if(currentTime > mktime(&ende)){

      Serial.println(String(currentTime));
      Serial.println(String(mktime(&ende)));
      lehrerRegistriert = false;
      stundenInfo.clear();

    }
  }
  
  //Update der Stundendaten
  unsigned long currentMillis = millis();
  if ((currentMillis - requestpreviousMillis >= requestInterval) && lehrerRegistriert == false) {
    requestpreviousMillis = currentMillis;

    updateUnterrichtsDaten();
  }


  // Überprüfung nach RFID Karten
  if (currentMillis - previousMillis >= interval) {
    clearDisplay();

    if(!stundenInfo.isNull()){ 
      
      String sID = stundenInfo["ID"];
      String textToDisplay = "";
      String RFIDUid = readRfid();


      if(RFIDUid != "-1"){
        
        // Wenn der Unterricht gestartet ist
        if(lehrerRegistriert){
          
          //Verspätungskontrolle
          int verspaetung;
          //Serial.println("CurrentTime: " + String(currentTime));
          if((currentTime - lehrerTime) < 300 && (currentTime - lehrerTime) >= 0){
            verspaetung = 0;
          } else {
            //Serial.println("Beginn: "+ String(mktime(&beginn)));
            verspaetung = floor((currentTime - (mktime(&beginn)) )/60);
          }
          //Serial.println("Verspaetung: " + String(verspaetung));

          //Anwesenheitskontrolle
          String httpRequestData = "{\"rfid\":\"" + RFIDUid + "\",\"uid\":\"" + sID + "\",\"verspaetung\":\"" + verspaetung + "\",\"cpass\":\"" + cpass + "\"}";
          String response = httpPostRequest("/setAnwesenheit", httpRequestData);
          if(response == "1"){

            textToDisplay = "Unterricht beendet";
            lehrerRegistriert = false;

          } else {
            textToDisplay = response;
          }
        } else {

          Serial.println("Lehrerabfrage");
          String httpRequestData = "{\"rfid\":\"" + RFIDUid + "\",\"uid\":\"" + sID + "\",\"cpass\":\"" + cpass + "\",\"raum\":\"" + raumnummer + "\"}";

          String response = httpPostRequest("/setUnterrichtenderLehrer", httpRequestData);

          if(response == "-1"){
            textToDisplay = "Keine Lehrerkarte";

          } else {
            // Wenn der Unterricht noch nicht gestartet hat
            if(response == "-3"){
              textToDisplay = "Zugriff verweigert";

            } else{
              if(response == "-2") {
                textToDisplay = "Falscher Unterricht";
                updateUnterrichtsDaten();
              } else {
                if(response == "-4") {
                  textToDisplay = "Falsche Daten";
                } else {
                  textToDisplay = response;
                  lehrerRegistriert = true;

                  if(currentTime > mktime(&beginn)){
                    lehrerTime = currentTime;
                  } else {
                    lehrerTime = mktime(&beginn);
                  }
                }
              }
              
            }
        

            //Serial.println("LehrerTime: " + String(lehrerTime));
          }
        }

        // Berechnung zur Plazierung des Textes auf dem Display Anhand des Namens
        int xCord = 51 - (5*(textToDisplay.length())/2);
        clearDisplay(false, false);
        display.drawBitmap(34, 19, hook, 34, 26, WHITE);
        displayPrint(xCord, 51, textToDisplay);
        display.display();
        previousMillis = currentMillis;
      }
    }
    
  }
  
  // Überprüfung nach gedrückten Buttons
  valB1 = digitalRead(BUTTON_ONE);
  valB2 = digitalRead(BUTTON_TWO);
  //Resetbutton
  if(valB1 == HIGH){
    resetButtonLogic();        
  }

  // Erneute Unterrichtsabfrage
  if((valB2 == HIGH) && lehrerRegistriert == false){
    display.drawBitmap(105, 23, clickAnimation, 23, 23, WHITE);
    display.display();
    delay(400);
    updateUnterrichtsDaten();
    clearDisplay();
    display.display();
  }
}
//Logik, um den Client zurückzusetzen
void resetButtonLogic(){
  display.drawBitmap(105, 0, clickAnimation, 23, 23, WHITE);
  display.display();
  delay(400);
  clearDisplay(false, false);
  display.display();
  delay(200);


  if(masterRfid != ""){
    clearDisplay(false, false);
    displayPrint(0, 8, "Warte auf Master");
    displayPrint(0, 18, "RFID Card");
    display.display();

    unsigned long startMillis = millis();
    unsigned long currentMillis2 = millis();

    while(startMillis + 10000 > currentMillis2){
      currentMillis2 = millis();
      String RFIDUid = readRfid();
      //Serial.println(RFIDUid);
      if(RFIDUid != "-1"){
        //Serial.println(masterRfid);
        //Serial.println(RFIDUid);

        if(RFIDUid == masterRfid ){
          EEPROM.writeByte(0, 0);
          EEPROM.commit();
          ESP.restart();
        } else {
          clearDisplay(false, false);
          displayPrint(0, 8, "Falsche RFID");
          display.display();
          delay(1000);
          break;
        }
      }
    }
        
  } else {
    EEPROM.writeByte(0, 0);
    EEPROM.commit();
    ESP.restart();
  }
}

// Mehtode für die Unterrichtsdatenabfrage
void updateUnterrichtsDaten(){
    String payload = httpGetRequest("/neachsterUnterricht?raum=" + raumnummer);
    Serial.println(payload);
    if(payload != "-1"){
      deserializeJson(stundenInfo, payload);
    } else {
      stundenInfo.clear();
    }
    
    if(!stundenInfo.isNull()){
      strptime(stundenInfo["Beginn"], "%FT%TZ", &beginn);
      strptime(stundenInfo["Ende"], "%FT%TZ", &ende);


      Serial.print("Beginn Time: " + String(mktime(&beginn)) + ";");
      Serial.println(&beginn, "%A, %B %d %Y %H:%M:%S");

      Serial.print("Ende Time: " + String(mktime(&ende)) + "; ");
      Serial.println(&ende, "%A, %B %d %Y %H:%M:%S");
    }
}



