# Politique de Confidentialité de ShotDial

**Date d'entrée en vigueur :** Décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, UK  
**E-mail de contact :** maanindersinghsidhu@gmail.com  
**Téléphone :** +447821354276

## 1. Stockage Local et Mode Hors-Ligne
ShotDial est conçu pour fonctionner principalement hors-ligne. Votre coffre à grains, vos historiques d'extraction, vos calculs TDS/EY, vos calibres de meules et vos préférences sont stockés localement sur votre appareil via Android Room et DataStore. Les fonctionnalités principales ne nécessitent ni compte ni connexion internet.

## 2. Synchronisation Cloud Optionnelle et Authentification Google
Si vous choisissez explicitement de vous connecter avec Google dans les Préférences du Studio (`OPTIONAL CLOUD VAULT SYNC`), ShotDial s'authentifie via Google Credential Manager et Firebase Identity Platform (`shot-dial-8qdbo`). Seuls vos profils de grains, calibres de mouture et historiques de shots sont synchronisés dans votre document utilisateur privé sur Cloud Firestore (`shot-dial`). Vous pouvez vous déconnecter à tout moment et continuer à utiliser ShotDial 100% localement.

## 3. Scanner IA de Paquets de Café
Lorsque vous appuyez sur **Scanner la Photo du Paquet** (déblocage Pro), l'image sélectionnée est transmise de manière sécurisée à Firebase AI Logic (Gemini 2.5 Flash) uniquement pour extraire le torréfacteur, l'origine, le processus, la date de torréfaction et les notes de dégustation. Aucun accès persistant à la caméra ou collecte en arrière-plan n'a lieu.

## 4. Paiements et Google Play Billing
Les abonnements et déblocages Pro à vie sont traités exclusivement par Google Play Billing. Northfield Software LTD ne collecte ni ne stocke aucune donnée de carte bancaire.

## 5. Exportations et Contrôle Utilisateur
Vous pouvez exporter à tout moment vos historiques de shots et votre coffre sous forme de CSV, sauvegarde JSON, fiches de recettes en Markdown ou feuilles SOP en PDF, ou supprimer des éléments directement dans l'application.

## 6. Contact
Pour toute question relative à la confidentialité ou demande de suppression de données, contactez **maanindersinghsidhu@gmail.com**.