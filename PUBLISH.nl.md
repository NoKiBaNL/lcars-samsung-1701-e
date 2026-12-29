# Publiceren in Google Play met een Chromebook

Eerst een interne test, zodat je de app zelf via de Play Store op je telefoon zet. Daarna kun je kiezen of je hem openbaar maakt.
De app kost € 1,99, eenmalig. Gecontroleerd op 29 december 2026. Namen van knoppen kunnen intussen iets anders zijn.

## Wat je nodig hebt

- Een Chromebook met Intel of AMD, liefst 8 GB geheugen en 20 GB vrije ruimte. Met een ARM-processor werkt het niet.
- Een bankrekening voor de uitbetaling.
- Een Google-account, 25 dollar en een geldig identiteitsbewijs. Je moet 18 jaar of ouder zijn.
- Je telefoon, met hetzelfde of een ander Google-account in de Play Store.

Op een Chromebook of telefoon van werk of school kan de beheerder Linux, Play Console of de test blokkeren. Vraag het dan daar na.

## 1. Ontwikkelaarsaccount

1. Ga naar <https://play.google.com/console/signup> en log in.
2. Kies het type **Persoonlijk** (Personal), vul je gegevens in en betaal 25 dollar.
3. Open op de startpagina van Play Console elke verificatietaak: identiteit, telefoonnummer en Android-apparaat. Voor de laatste installeer je de app Google Play Console op je telefoon.
4. Wacht tot je account geverifieerd is. Dat kan enkele dagen duren. Stap 2 en 3 kun je intussen al doen.

5. Maak bij de betaalinstellingen van Play Console een **betalingsprofiel** aan, met je bankrekening. De koppeling met je account is definitief, dus controleer je gegevens goed.
6. Vul de **verklaring over handelaarsstatus** (trader status) in. Dat moet voor alle accounts uiterlijk 1 februari 2027. Wie een app verkoopt, geldt in de EU vrijwel altijd als handelaar.

**Let op je privacy:** bij een betaalde app zijn je naam, volledige adres, telefoonnummer en e-mailadres zichtbaar voor iedereen. Wil je je huisadres niet tonen, regel dan eerst een zakelijk adres en vraag Google of dat mag.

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

- `Amber-Console-1.6.0.aab`: het bestand voor Google Play.
- `amber-key`: je sleutel. Kopieer deze map naar een veilige plek die alleen jij kunt openen, en bewaar het wachtwoord apart. Deel ze met niemand.

## 4. App aanmaken in Play Console

1. Klik op **App maken** (Create app).
2. Vul in:
   - App-naam: `Amber Console`
   - Pakketnaam: `io.github.nokibanl.amberconsole` (kan later niet meer anders)
   - Standaardtaal: Nederlands
   - App of game: **App**
   - Gratis of betaald: **Betaald** (Paid). Kies nooit Gratis: een app die gratis is aangeboden, kan niet meer betaald worden
   - E-mailadres voor contact
3. Lees de verklaringen, vink ze aan en klik op **App maken**.
4. Ga naar **Geld verdienen met Play > Producten > App-prijzen** (Monetize with Play > Products > App pricing).
5. Controleer dat de app op **Betaald** staat, stel de prijs in en controleer dat bij Nederland **€ 1,99** staat, inclusief btw. Sla op.

## 5. Interne test

Testers betalen niets voor een betaalde app in een interne test.

1. Ga naar **Testen en releasen > Testen > Interne test** (Test and release > Testing > Internal testing).
2. Open **Testers**, klik op **E-maillijst maken**, geef een naam en voeg het Google-adres toe dat in de Play Store op je telefoon staat. Sla op en vink de lijst aan.
3. Vul je e-mailadres in voor feedback en klik op **Wijzigingen opslaan**.
4. Klik op **Nieuwe release maken**.
5. Vraagt Google naar een ondertekeningssleutel, kies dan **Door Google gegenereerde sleutel**.
6. Klik bij App-bundels op **Uploaden** en kies `Amber-Console-1.6.0.aab` uit Linux-bestanden.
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
5. Vul bij de handelaarsgegevens de link naar je voorwaarden in: `https://github.com/NoKiBaNL/lcars-samsung-1701-e/blob/main/TERMS.nl.md`

Doe dit pas als alle punten hieronder geregeld zijn.

### Eerst regelen omdat je geld vraagt

- **Schriftelijke toestemming voor LCARS en Star Trek.** Een eerdere LCARS-app is na een juridisch verzoek uit Google Play gehaald. Met een betaalde app verdien je aan andermans ontwerp, en dan is het risico groter dan bij een gratis fanproject.
- **Voorwaarden laten nakijken.** Bij een betaalde app heeft de koper wettelijke rechten die je niet kunt uitsluiten, zoals herstel, updates en soms geld terug.
- **Belasting en KVK.** Inkomsten geef je op bij de Belastingdienst. Vraag de KVK en de Belastingdienst of je je moet inschrijven en wat je met btw moet doen.
- **Voorwaarden van MET Norway.** Lees en accepteer zelf <https://api.met.no/doc/TermsOfService>. Betaalde apps mogen. Bij veel gebruikers moet het verkeer via een eigen server lopen.
- **De broncode.** Die staat openbaar onder de MIT-licentie. Iedereen mag de app dus zelf gratis bouwen en ook doorverkopen.

## Als het misgaat

| Melding | Oplossing |
| --- | --- |
| Linux ontbreekt bij Instellingen | Je Chromebook ondersteunt het niet, of een beheerder heeft het uitgezet |
| `STOP: This computer has an ARM processor` | Gebruik een computer met Intel of AMD |
| `STOP: Only ... GB free` | Maak de Linux-schijf groter bij Instellingen > Over ChromeOS > Ontwikkelaars > Linux |
| `BUILD FAILED` | Kopieer de laatste 30 regels, zonder je wachtwoord |
| `Signing failed` | Het wachtwoord klopt niet. Start het script opnieuw |
| Play Console: versiecode al gebruikt | Er moet een nieuwe versie met een hoger nummer komen |
