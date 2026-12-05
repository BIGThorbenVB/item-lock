# Item Lock (Fabric, Minecraft 1.21.11)

Sperrt ausgewählte Items gegen das Droppen. Rein clientseitig.

**Stand:** Quellcode. Noch nicht gegen Minecraft kompiliert und nicht im Spiel getestet.

## JAR bauen

### Am eigenen PC
1. Java 21 (JDK) installieren, z. B. von https://adoptium.net
2. ZIP entpacken und im Ordner `item-lock` ein Terminal öffnen.
3. Windows: `gradlew.bat build` · Mac/Linux: `./gradlew build`
   (Der erste Lauf lädt Minecraft und Fabric herunter und dauert einige Minuten.)
4. Die Mod liegt in `build/libs/item-lock-1.0.0.jar` (nicht die `-sources`-Datei nehmen).

### Ohne Installation, über GitHub
1. Neues Repository anlegen und den Inhalt des Ordners `item-lock` hochladen,
   inklusive des versteckten Ordners `.github`.
2. Unter "Actions" den Lauf "build" öffnen (oder mit "Run workflow" starten).
3. Unten das Artefakt `item-lock-jar` herunterladen.

## Installieren
Fabric Loader (0.18.1 oder neuer) für 1.21.11 installieren, dann Fabric API für 1.21.11
und `item-lock-1.0.0.jar` in den `mods`-Ordner legen.

## Bedienung
- **K** öffnet das Menü (änderbar unter Optionen → Steuerung → Tastenbelegung → Item Lock).
- Links ein Item anklicken: sperren / entsperren. Das Suchfeld findet Namen und IDs.
- Rechts stehen die gesperrten Items, **✕** entsperrt einzeln.
- "Hand-Item sperren", "Alle entsperren" (zweimal klicken), "Speichern & Schließen".
- Jede Änderung gilt sofort und wird in `config/itemlock.json` gespeichert (für alle Welten und Server).

Gesperrt wird die Item-Art: Ist das Diamantschwert gesperrt, gilt das für alle Diamantschwerter.

## Was geschützt ist
- Q und Strg+Q in der Hotbar und im Inventar
- Item außerhalb des Fensters ablegen (Links- und Rechtsklick), auch im Kreativmodus
- Fenster schließen: Gesperrte Items vom Mauszeiger oder aus Werkbank, Amboss usw. werden
  zuerst ins Inventar gelegt. Ist kein Platz, bleibt das Fenster offen.
- Bündel mit gesperrtem Inhalt lassen sich nicht per Rechtsklick ausschütten.

## Grenzen
- Beim Tod fallen Items wie gewohnt heraus (außer mit `keepInventory`).
- Schließt der Server ein Fenster von sich aus oder bricht die Verbindung ab, während ein Item
  am Mauszeiger hängt und das Inventar voll ist, kann eine Client-Mod das nicht verhindern.
- Eine ungesperrte Shulker-Kiste oder ein Bündel kann samt Inhalt gedroppt werden.
  Sperre dafür den Behälter selbst.
- Andere Mods, die Items auf eigenen Wegen droppen, sind nicht abgedeckt.

## Testliste (in einer Testwelt mit unwichtigen Items)
- [ ] Item sperren: Schloss erscheint in Inventar und Hotbar, Anzahl bleibt lesbar
- [ ] Q und Strg+Q in der Hotbar
- [ ] Q und Strg+Q über einem Slot im Inventar und in einer Kiste
- [ ] Item aus dem Fenster ziehen (Links- und Rechtsklick)
- [ ] Dasselbe im Kreativmodus
- [ ] Volles Inventar, gesperrtes Item am Mauszeiger, Esc
- [ ] Entsperren: Droppen geht wieder
- [ ] Minecraft neu starten: Sperren sind noch da

## Aufbau
- `core/` Logik ohne Minecraft-Abhängigkeit (Speicherung, Drop-Regeln, Scrollen)
- `mixin/` die Eingriffe ins Spiel
- `gui/` Menü und Schloss-Symbol
- `CloseGuard` Schutz beim Schließen von Fenstern
