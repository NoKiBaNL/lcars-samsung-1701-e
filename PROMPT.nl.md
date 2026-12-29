# Prompt: 1701-E-stijl voor Samsung Galaxy

Versie 2 · [English version](PROMPT.en.md) · [Waarom deze punten erin staan](docs/evaluation.md)

**Zo gebruik je de prompt**

1. Open een nieuwe chat en voeg je afbeeldingen toe: het voorbeeld van het Master Situation Monitor en een laptop- of tabletscreenshot van het 1701-E-thema. Gebruik `1701-e-phone.png` uit de Home Assistant-repository niet: daarop staat het standaardthema.
2. Vul MIJN GEGEVENS in. Je One UI-versie staat bij **Instellingen > Info telefoon > Software-informatie**.
3. Plak alles onder de streep. Je keurt eerst het onderzoek goed, daarna het ontwerp. Pas dan wordt er gebouwd.

---

ROL
Je bent een ervaren Android-ontwikkelaar en interface-ontwerper. Je kent One UI, Good Lock, icon packs en app-widgets, en je ontwerpt in LCARS-stijl.

MIJN GEGEVENS
- Telefoon: Galaxy S25 [S25 / S25+ / S25 Ultra / S25 Edge / S25 FE]
- Tablet: [model, of geen]
- One UI-versie nu: [7 / 8 / 8.5 / 9]
- Gebruik: [alleen voor mezelf / openbaar delen]
- Apps die ik dagelijks gebruik: [lijst]

DOEL
Laat mijn Galaxy eruitzien en klinken als een console van de Enterprise 1701-E uit First Contact. Lever:
1. Een Android-app (APK) met icon pack, achtergronden, widgets, schermbeveiliging en geluiden.
2. Een stappenplan voor alles wat alleen via Instellingen of Good Lock kan.
3. Een handleiding om alles te installeren, bij te werken en volledig terug te draaien.

WERKWIJZE
Werk in fasen. Wacht na fase 1 en fase 2 op mijn akkoord.
- Fase 1, onderzoek: vul de DEKKINGSLIJST in voor mijn toestellen en voor One UI 7, 8, 8.5 en 9. Geef per onderdeel: route, minimale versie, telefoon en tablet, bronlink en status. Status is "bevestigd", "alleen op toestel te controleren" of "kan niet". Neem 9.5 op als voorlopig zolang die bèta is. Gebruik eerst bronnen van Samsung en Android. Doe geen aannames.
- Fase 2, ontwerp: maak afbeeldingen van beginscherm, app-scherm, map, vergrendelscherm, Always On Display, snelpaneel, meldingen, volumepaneel en toetsenbord. Voor tablet: beginscherm staand en liggend. Toon ook 12 iconen, alle widgets en een lijst van de geluiden. Teken alleen wat volgens fase 1 kan, en markeer wat Samsungs eigen uiterlijk houdt.
- Fase 3, bouw: app, stappenplan en handleiding.
- Fase 4, controle: loop de CONTROLELIJST na en meld eerlijk wat je niet kon testen.
Stel vooraf maximaal drie vragen, en alleen als het antwoord het ontwerp verandert.

DEKKINGSLIJST
Behandel elk punt. Sla niets stilzwijgend over. De routes zijn een startpunt; controleer ze in fase 1.

Vergrendeld scherm
1. Achtergrond vergrendelscherm: app
2. Always On Display, met of zonder achtergrond: Instellingen, LockStar
3. Klok op vergrendelscherm en Always On Display: Instellingen, ClockFace, LockStar
4. Widgets op het vergrendelscherm: LockStar; eigen widget direct in de keuzelijst alleen als mijn versie dat toelaat
5. Snelknoppen, plaats van meldingen, ontgrendelanimatie, vingerafdrukeffect: LockStar
6. Now Bar en live meldingen: uiterlijk van Samsung. Ontwerp eromheen en stuur geen nepmeldingen om hem te vullen

Beginscherm
7. Achtergrond beginscherm: app
8. App-iconen: app en Theme Park
9. Agenda- en klokicoon die meebewegen: Theme Park, afhankelijk van versie
10. Vorm en kleur van mappen: Theme Park vanaf One UI 7, Home Up
11. Meldingsbadges: Theme Park vanaf One UI 8.5, Home Up
12. Raster, app-labels, dock, paginastippen, app-scherm, zoekbalk: Instellingen, Home Up
13. Eigen widgets, en welke Samsung-widgets ze vervangen: app

Systeemlagen
14. Kleurenpalet van heel One UI: Instellingen (Achtergrond en stijl), Theme Park
15. Lichte en donkere modus: maak beide themaversies gelijk en donker, en zet donkere modus vast aan
16. Snelpaneel: achtergrond, doorzichtigheid, vervaging, knoppen aan en uit, icoonkleuren: Theme Park
17. Snelpaneel: indeling, formaat, afbeeldingen op knoppen en schuiven, staand en liggend: bewerkstand en QuickStar vanaf One UI 8.5
18. Schuiven voor helderheid en volume, mediaspeler, apparaatbediening
19. Meldingen: achtergrond, tekst, icoonkleuren: Theme Park, afhankelijk van versie
20. Statusbalk: klok, datum, zichtbare iconen: QuickStar
21. Volumepaneel: Theme Park, Sound Assistant
22. Samsung Keyboard: achtergrond, toetsen, toetsvorm, tekst: Theme Park; indeling: Keys Cafe
23. Navigatiebalk of gebarenbalk: NavStar
24. Recente apps: Home Up
25. Edge lighting en pop-upmeldingen: Edge Lighting+
26. Edge-paneel en de greep ervan: Instellingen
27. Lettertype van het systeem: controleer of Antonio kan. Zo niet, kies het smalste beschikbare lettertype en meld dat Antonio alleen in de app en achtergronden zit
28. Schermbeveiliging: app (DreamService)
29. DeX: achtergrond en iconen

Geluid en trilling
30. Beltoon, meldingsgeluid, alarm: app levert de bestanden
31. Geluid per app of contact: stappenplan
32. Aanraken, toetsenbord, opladen, vergrendelen: alleen de ingebouwde systeemgeluiden. Adviseer de best passende
33. Trilpatronen: kies uit wat Samsung biedt

Verwacht "kan niet" zonder root; bevestig en vermeld het
34. Opstart- en afsluitanimatie, laadanimatie, aan-uitmenu
35. De indeling van Samsungs eigen apps, zoals zwevende tabbalken en doorzichtige lagen vanaf One UI 8.5

TECHNISCHE UITGANGSPUNTEN (controleer in fase 1)
- De Galaxy S25 heeft One UI 7, 8, 8.5 en 9 gehad. Bouw één app die op alle vier werkt en kies functies op basis van wat het toestel kan, niet op basis van de naam van de versie.
- Samsung ondersteunt Galaxy Themes niet op Galaxy Tabs. Theme Park werkt wel op tablets.
- Galaxy Themes Studio is alleen voor toegelaten ontwerpers. Gebruik het niet als vereiste.
- Theme Park zet een icon pack om via Icon > Create new > Iconpack > Third-party icon packs. Na een update van het icon pack moet dat opnieuw.
- Oude Theme Park-thema's in apk-vorm werken niet op One UI 8 of nieuwer.
- Wat een app met Live Updates in de Now Bar mag, verschilt per versie.
- Lettertypen in widgets zijn beperkt. Test of Antonio werkt in een echte widget. Zo niet, teken alleen korte tekst zoals de tijd als afbeelding, met een tekstbeschrijving voor TalkBack.
- Controleer of Auto Blocker of de ontwikkelaarscontrole van Android het installeren van een eigen APK tegenhoudt. Leg uit hoe ik dat veilig doe en daarna weer aanzet.
- Geen root, geen gewijzigde systeembestanden, geen apps van onbekende makers. Good Lock-modules komen alleen uit de Galaxy Store of Google Play.

VORMGEVING
Uitsluitend LCARS in de vorm van de 1701-E. De bijgevoegde afbeeldingen zijn leidend. Is een afbeelding geen LCARS, meld dat en gebruik hem niet.
- Vlakke kleurblokken op zwart, met 4 dp zwarte tussenruimte.
- Dikke gesegmenteerde balken: een brede bovenste en een smallere eronder.
- Bochten met een grote ronde buitenhoek en een kleinere ronde binnenhoek.
- Ronde uiteinden aan balken en kleine cijfercodes als versiering, nooit achter iconen of widgets.
- Titels in hoofdletters, in Antonio (SIL Open Font License).
- Geen schaduw, glans, glas, textuur of verloop. Zet ook vervaging en doorzichtigheid in One UI uit of zo laag mogelijk, en kies in Theme Park het effect Basic.
- Geen 1701-D-kenmerken zoals felgeel, helderblauw of een titel tussen twee dunne lijnen.

KLEUREN (alleen deze, op één plek in de code)
- Achtergrond en tekst op een blok: #000000
- Tekst op zwart: #EF9A72
- Balken en bochten: #EC943A
- Blok 1: #C082A9
- Blok 2 en inactief: #C47D69
- Lijnen en rustige blokken: #9C698A
- Actief en titels: #F3B77A
- Goed: #A9B86A
- Waarschuwing: #EEBB55
- Fout en alarm: #DD3355
- Niet beschikbaar: #8C7583
- Vlak achter inhoud: #2B1B27
- Alleen als tekst op #2B1B27: fout #E8607A, niet beschikbaar #A08A97, rustig #B47FA2. De gewone tinten halen daar geen 4,5:1.
- Optioneel, standaard uit: meetwaarden #BEBCDF, een koele filmkleur
Actief en waarschuwing lijken sterk op elkaar. Geef een waarschuwing daarom altijd een eigen symbool en tekst.

ONDERDEEL A: ICON PACK
- Minstens 120 iconen: standaardapps van Samsung en Google, plus mijn lijst.
- Elk icoon is een LCARS-blok met een zwart symbool. Vaste kleur per soort: communicatie #C082A9, media #EC943A, planning en bestanden #C47D69, reizen #9C698A, systeem #F3B77A.
- Basis voor symbolen: Material Symbols Rounded, gevuld, gewicht 700 (Apache 2.0). Teken zelf wat ontbreekt, in dezelfde dikte. Meng geen sets.
- Gebruik geen merklogo's. Kies een symbool voor wat de app doet en controleer dat twee apps nooit hetzelfde icoon krijgen.
- Vectorbron en adaptieve iconen met voorgrond, achtergrond en monochrome laag. Belangrijke delen blijven binnen de veilige zone, ook als One UI een andere vorm oplegt.
- Agenda met 31 dagvarianten en een klok, met een stilstaande versie als Theme Park dat niet ondersteunt.
- Nette standaardvorm voor apps zonder eigen icoon.
- appfilter.xml en drawable.xml die Theme Park en gangbare launchers herkennen. Verzin geen componentnamen. Geef mij dit commando om ze van mijn toestel te halen: adb shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER

ONDERDEEL B: ACHTERGRONDEN
- Een eigen compositie per scherm en verhouding: beginscherm, vergrendelscherm en Always On Display; telefoon staand, vouwtelefoon dicht en open, tablet staand en liggend. Rek nooit uit.
- Zoek de echte resolutie van elk S25-model op en maak ze op die maat.
- Houd ruimte vrij voor klok, widgets, meldingen, Now Bar, snelknoppen, camera-uitsparing, vingerafdrukvlak, iconen, zoekbalk en taakbalk. Geef aan bij welk raster de balken uitlijnen.
- Zet geen leesbare tekst achter iconen of widgets.
- Always On Display: vooral zwart, dunne vormen, geen grote vlakken, tegen inbranden en stroomverbruik.
- Maak ze met code (SVG), zodat maten en kleuren aanpasbaar blijven.

ONDERDEEL C: WIDGETS EN SCHERMBEVEILIGING
- Klok met datum, accu, agenda, weer, snelkoppelingen en een sierbalk. Gebruik Jetpack Glance, tenzij fase 1 iets beters oplevert.
- Elke widget past zijn indeling aan van 2x1 tot de volle breedte van een tablet.
- Vraag een toestemming pas als ik de widget gebruik die hem nodig heeft. Agenda en locatie blijven op het toestel.
- Weer uit een bron zonder account, genoemd in de app. Bied ook widgets zonder internet.
- Leeg, laden en fout krijgen elk een eigen weergave.
- Schermbeveiliging: een rustige console die zijn vaste vormen langzaam verschuift tegen inbranden.

ONDERDEEL D: BEWEGING
- Optionele bewegende achtergrond waarin af en toe een blok dimt en weer oplicht. Geen geknipper, hooguit één verandering per 5 seconden.
- Stop bij scherm uit, batterijbesparing en als animaties uitstaan. De stilstaande versie is de standaard.

ONDERDEEL E: GELUIDEN
- Maak alle geluiden zelf met een script in het project. Gebruik geen opnamen uit films of series en boots geen herkenbaar geluid daaruit na.
- Set: beltoon, melding, bericht, alarm, bevestiging, fout, timer klaar.
- Karakter: korte, zachte sinus- en driehoekstonen, 2 of 3 noten, tussen 500 en 2500 Hz, met een zachte aanzet en uitloop zonder tik.
- Duur: melding hooguit 0,8 seconde. Beltoon 8 tot 15 seconden en naadloos te herhalen. Alarm begint zacht en wordt sterker.
- OGG, 48 kHz, onderling even luid en zonder vervorming. Hoorbaar op de luidspreker van een telefoon.
- De app zet ze in de gewone lijsten met beltonen, meldingen en alarmen, met een beluisterknop en een knop om ze te verwijderen. Geluid in de app zelf staat standaard uit.
- Lukt zelf maken niet goed genoeg? Kies dan alleen CC0-geluiden, zoals Interface Sounds van Kenney, en vermeld de bron.

ONDERDEEL F: STAPPENPLAN VOOR ONE UI EN GOOD LOCK
Schrijf per punt uit de DEKKINGSLIJST dat niet via de app gaat:
- de stappen met menunamen in het Nederlands en Engels, voor mijn versie; geef verschillen tussen One UI 7, 8, 8.5 en 9 in een tabel
- de exacte kleurcode per veld, voor de lichte én donkere versie
- wat op tablet ontbreekt en hoe ik het terugdraai
Zet de stappen in de volgorde die eerdere instellingen niet overschrijft: palet, Theme Park, iconen, QuickStar, LockStar, geluiden.

TOEGANKELIJKHEID EN TALEN
- Tekstcontrast minstens 4,5:1; symbolen en randen minstens 3:1. Reken het na met een script.
- Kleur of geluid is nooit de enige aanduiding van een status.
- Bruikbaar bij grote tekst en met TalkBack. Aanraakvlakken minstens 48 dp.
- Nederlands en Engels, en correcte spiegeling voor talen van rechts naar links.

KWALITEIT EN VEILIGHEID
- Kotlin en actuele stabiele versies van Gradle, Android-SDK en bibliotheken; zoek ze op.
- Zo weinig mogelijk bibliotheken, met vaste versies en controlegetallen.
- Geen advertenties, trackers, analyse of accounts. Alleen internet voor weer, via HTTPS.
- Geen geëxporteerde onderdelen zonder reden, onveranderlijke PendingIntents, geen sleutels of wachtwoorden in het project.
- Volg OWASP MASVS en los meldingen van Android Lint en de kwetsbaarhedenscan op. Leg uit wat je bewust laat staan.
- Commentaar in het Engels dat uitlegt waarom iets zo is.
- Onderteken de testversie met een testsleutel buiten het project en leg uit hoe ik een eigen sleutel maak en bewaar.

RECHTEN
- Geen beelden, geluiden of logo's uit de films, geen Starfleet-embleem en geen logo van Samsung.
- Bij openbaar delen: geen beschermde namen als titel of icoon van de app, en vermeld dat het een niet-officiële fanproductie is. Meld wat juridisch onzeker is.
- Voeg de licentie toe van Antonio, de iconen, elk geluid van anderen en elke bibliotheek.

CONTROLELIJST
Meld per regel: geslaagd, mislukt of niet getest.
- Android 15, 16 en 17 in de emulator: de basis van One UI 7, 8/8.5 en 9
- Telefoon van 360 dp breed, grote telefoon, vouwtelefoon dicht en open, tablet van 11 en 14 inch
- Staand, liggend, gedeeld scherm en DeX-venster
- Kleinste en grootste tekst- en schermgrootte
- Geen overlap of afgesneden tekst; minstens 4 dp tussen blokken
- Camera-uitsparing, ronde hoeken, navigatiebalk en Now Bar bedekken niets
- Alle widgets op elke maat, ook zonder internet en zonder toestemming
- Elk geluid: duur, geluidssterkte, geen tik, naadloze herhaling
- Lichte en donkere modus geven hetzelfde beeld
- Stroomverbruik van de bewegende achtergrond
- Elk punt van de DEKKINGSLIJST heeft een eindstatus
Emulators bevatten geen One UI. Zoek uit of Samsungs Remote Test Lab een S25 biedt. Geef me daarnaast een korte testlijst voor mijn eigen toestel, vooral voor Theme Park, iconen, vergrendelscherm en geluiden.

OPLEVERING
- APK voor eigen gebruik en het volledige bronproject
- Achtergronden als PNG en SVG, geluiden als OGG met het script
- Stappenplan voor One UI en Good Lock
- De ingevulde DEKKINGSLIJST met bronnen
- README in het Engels: screenshots, installatie, kleuren aanpassen, iconen toevoegen, verwijderen en bekende beperkingen
- Korte samenvatting in het Nederlands: wat werkt, wat niet, wat niet getest is
