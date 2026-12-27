# ShotDial Datenschutzrichtlinie

**Gültigkeitsdatum:** Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Registrierte Adresse:** 89 Queens Head Road, Birmingham, UK  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com  
**Telefon:** +447821354276

## 1. Lokale Speicherung & Offline-Fokus
ShotDial ist offline-first konzipiert. Ihr Bohnentresor, Extraktionsprotokolle, TDS/EY-Berechnungen, Mahlscheiben-Kalibrierungen und Einstellungen werden lokal auf Ihrem Gerät mittels Android Room und DataStore gespeichert. Kernfunktionen erfordern weder ein Konto noch eine Internetverbindung.

## 2. Optionale Cloud-Synchronisation & Google-Anmeldung
Wenn Sie sich in den Studio-Einstellungen (`OPTIONAL CLOUD VAULT SYNC`) explizit für die Anmeldung mit Google entscheiden, authentifiziert sich ShotDial über den Google Credential Manager und die isolierte Firebase Identity Platform (`shot-dial-8qdbo`). Nur Ihre Bohnenprofile, Mahlkalibrierungen und Shot-Protokolle werden in Ihrem privaten Benutzerdokument in Cloud Firestore (`shot-dial`) synchronisiert. Sie können sich jederzeit abmelden und ShotDial zu 100% lokal weiterverwenden.

## 3. KI-Kaffeebeutel-Scanner
Wenn Sie auf **Beutelfoto scannen** tippen (Pro-Freischaltung), wird das ausgewählte Bild sicher an Firebase AI Logic (Gemini 2.5 Flash) übertragen, ausschließlich um Rösterei, Herkunft, Aufbereitung, Röstdatum und Verkostungsnotizen zu extrahieren. Es findet kein permanenter Kamerazugriff oder Hintergrund-Tracking statt.

## 4. Zahlungen & Google Play Billing
Abonnements und lebenslange Pro-Freischaltungen werden ausschließlich über Google Play Billing abgewickelt. Northfield Software LTD erfasst oder speichert keine Zahlungskartendaten.

## 5. Exporte & Benutzerkontrolle
Sie können Ihre Shot-Protokolle und Bohnen jederzeit als CSV, JSON-Backup, Markdown-Rezeptkarten oder PDF-SOP-Blätter exportieren oder einzelne Einträge in der App löschen.

## 6. Kontakt
Für Datenschutzanfragen oder Löschungsanträge kontaktieren Sie **maanindersinghsidhu@gmail.com**.