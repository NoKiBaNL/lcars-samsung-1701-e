# Publiceren in Google Play met een Chromebook

Eerst een interne test, zodat je de app zelf via de Play Store op je telefoon zet. Daarna kun je kiezen of je hem openbaar maakt.
De app is gratis. Gecontroleerd op 29 december 2026. Namen van knoppen kunnen intussen iets anders zijn.

## Wat je nodig hebt

- Een Chromebook met Intel of AMD, liefst 8 GB geheugen en 20 GB vrije ruimte. Met een ARM-processor werkt het niet.
- Een Google-account, 25 dollar en een geldig identiteitsbewijs. Je moet 18 jaar of ouder zijn.
- Je telefoon, met hetzelfde of een ander Google-account in de Play Store.

Op een Chromebook of telefoon van werk of school kan de beheerder Linux, Play Console of de test blokkeren. Vraag het dan daar na.

## 1. Ontwikkelaarsaccount

1. Ga naar <https://play.google.com/console/signup> en log in.
2. Kies het type **Persoonlijk** (Personal), vul je gegevens in en betaal 25 dollar.
3. Open op de startpagina van Play Console elke verificatietaak: identiteit, telefoonnummer en Android-apparaat. Voor de laatste installeer je de app Google Play Console op je telefoon.
4. Wacht tot je account geverifieerd is. Dat kan enkele dagen duren. Stap 2 en 3 kun je intussen al doen.

5. Vul de **verklaring over handelaarsstatus** (trader status) in. Dat moet voor alle accounts uiterlijk 1 februari 2027. Lees de uitleg van Google en kies wat voor jou klopt. Een handelaar krijgt zijn adres en telefoonnummer openbaar op Google Play.

Bij een openbare app toont Google Play je wettelijke naam, land en e-mailadres.

## 2. Linux aanzetten

1. Open **Instellingen > Over ChromeOS > Ontwikkelaars**.
2. Klik bij **Linux-ontwikkelomgeving** op **Instellen**.
3. Kies een schijfgrootte van minstens 20 GB en wacht tot het venster **Terminal** opent.

## 3. De app bouwen

Plak deze regels één voor één in de Terminal (Ctrl + Shift + V) en druk op Enter:

```sh
sudo apt update && sudo apt install -y git
git clone https://github.com/NoKiBaNL/lcars-samsung-1701-e.git
cd lcars-samsung-1701-e
bash tools/chromebook.sh
```

Onderweg vraagt het script twee dingen:

- **Licenties van Google:** lees ze, typ `y` en druk op Enter, bij elke licentie.
- **Een wachtwoord:** bedenk er een van minstens 12 tekens en typ het twee keer. Je ziet niets terwijl je typt.

Aan het eind staat er `Done`. In de app Bestanden vind je onder **Linux-bestanden**:

- `Amber-Console-1.6.1.aab`: het bestand voor Google Play.
- `amber-key`: je sleutel. Kopieer deze map naar een veilige plek die alleen jij kunt openen, en bewaar het wachtwoord apart. Deel ze met niemand.

## 4. App aanmaken in Play Console

1. Klik op **App maken** (Create app).
2. Vul in:
   - App-naam: `Amber Console`
   - Pakketnaam: `io.github.nokibanl.amberconsole` (kan later niet meer anders)
   - Standaardtaal: Nederlands
   - App of game: **App**
   - Gratis of betaald: **Gratis**. Dit is definitief zodra de app wordt aangeboden
   - E-mailadres voor contact
3. Lees de verklaringen, vink ze aan en klik op **App maken**.

## 5. Interne test

1. Ga naar **Testen en releasen > Testen > Interne test** (Test and release > Testing > Internal testing).
2. Open **Testers**, klik op **E-maillijst maken**, geef een naam en voeg het Google-adres toe dat in de Play Store op je telefoon staat. Sla op en vink de lijst aan.
3. Vul je e-mailadres in voor feedback en klik op **Wijzigingen opslaan**.
4. Klik op **Nieuwe release maken**.
5. Vraagt Google naar een ondertekeningssleutel, kies dan **Door Google gegenereerde sleutel**.
6. Klik bij App-bundels op **Uploaden** en kies `Amber-Console-1.6.1.aab` uit Linux-bestanden.
7. Vul bij de releaseopmerkingen in: `Eerste testversie`.
8. Klik op **Volgende** en daarna op **Opslaan en publiceren**.

## 6. Op je telefoon zetten

1. Kopieer op het tabblad **Testers** de link en open hem op je telefoon.
2. Accepteer de uitnodiging en tik op de link naar Google Play.
3. Tik op **Installeren**.

Werkt de link nog niet, wacht dan enkele uren. Controleer ook of de Play Store hetzelfde account gebruikt als in je testerslijst.

## 7. Een nieuwe versie

```sh
cd ~/lcars-samsung-1701-e
git pull
bash tools/chromebook.sh
```

Gebruik hetzelfde wachtwoord en herhaal stap 5 vanaf **Nieuwe release maken**.

## 8. Openbaar maken (niet nodig voor je eigen telefoon)

1. Rond op het **Dashboard** alle taken af. De teksten staan in [`store/listing.md`](store/listing.md) en het icoon in `store/icon-512.png`. Schermafbeeldingen maak je op je telefoon.
2. Vul als privacybeleid in: `https://github.com/NoKiBaNL/lcars-samsung-1701-e/blob/main/PRIVACY.md`
3. Start een **gesloten test** met minstens 12 testers die 14 dagen achter elkaar meedoen.
4. Klik daarna op het Dashboard op **Productie aanvragen** en wacht op de beoordeling.

**Let op:** LCARS en Star Trek zijn van anderen. Een eerdere LCARS-app is na een juridisch verzoek uit Google Play gehaald. Vraag voor je openbaar publiceert toestemming of juridisch advies. Lees en accepteer ook zelf de voorwaarden van de weerdienst: <https://api.met.no/doc/TermsOfService>.

## Als het misgaat

| Melding | Oplossing |
| --- | --- |
| Linux ontbreekt bij Instellingen | Je Chromebook ondersteunt het niet, of een beheerder heeft het uitgezet |
| `STOP: This computer has an ARM processor` | Gebruik een computer met Intel of AMD |
| `STOP: Only ... GB free` | Maak de Linux-schijf groter bij Instellingen > Over ChromeOS > Ontwikkelaars > Linux |
| `BUILD FAILED` | Kopieer de laatste 30 regels, zonder je wachtwoord |
| `Signing failed` | Het wachtwoord klopt niet. Start het script opnieuw |
| Play Console: versiecode al gebruikt | Er moet een nieuwe versie met een hoger nummer komen |
