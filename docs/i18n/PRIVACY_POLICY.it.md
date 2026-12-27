# Informativa sulla Privacy di ShotDial

**Data di Efficacia:** Dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo Registrato:** 89 Queens Head Road, Birmingham, UK  
**E-mail di Contatto:** maanindersinghsidhu@gmail.com  
**Telefono:** +447821354276

## 1. Memorizzazione Locale e Approccio Offline
ShotDial è progettato con un'architettura offline-first. Il caveau dei chicchi, i registri di estrazione, i calcoli TDS/EY, le calibrazioni delle macine e le preferenze sono memorizzati localmente sul dispositivo tramite Android Room e DataStore. Le funzioni principali non richiedono account né connessione a Internet.

## 2. Sincronizzazione Cloud Facoltativa e Autenticazione Google
Se scegli esplicitamente di accedere con Google nelle Preferenze dello Studio (`OPTIONAL CLOUD VAULT SYNC`), ShotDial si autentica tramite Google Credential Manager e la piattaforma Firebase isolata (`shot-dial-8qdbo`). Solo i profili dei chicchi, le calibrazioni e i registri degli shot vengono sincronizzati nel tuo documento utente privato su Cloud Firestore (`shot-dial`). Puoi disconnetterti in qualsiasi momento e continuare a usare ShotDial al 100% in locale.

## 3. Scanner IA per Etichette di Caffè
Quando tocchi **Scansiona Foto Pacchetto** (sblocco Pro), l'immagine selezionata viene trasmessa in modo sicuro a Firebase AI Logic (Gemini 2.5 Flash) esclusivamente per estrarre torrefattore, origine, processo, data di torrefazione e note di degustazione. Non si verificano accessi continui alla fotocamera né raccolte in background.

## 4. Pagamenti e Google Play Billing
Gli abbonamenti e gli sblocchi Pro a vita sono elaborati esclusivamente da Google Play Billing. Northfield Software LTD non raccoglie né memorizza dati di carte di pagamento.

## 5. Esportazioni e Controllo Utente
Puoi esportare in qualsiasi momento i registri degli shot e il caveau in formato CSV, backup JSON, schede ricetta in Markdown o fogli SOP in PDF, oppure eliminare singoli elementi all'interno dell'app.

## 6. Contatto
Per richieste sulla privacy o cancellazione dei dati, contatta **maanindersinghsidhu@gmail.com**.