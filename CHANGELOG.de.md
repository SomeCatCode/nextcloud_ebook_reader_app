# Changelog

[🇬🇧 English](CHANGELOG.md) | 🇩🇪 **Deutsch**

Alle nennenswerten Änderungen an dieser App werden hier dokumentiert.
Das Format folgt [Keep a Changelog](https://keepachangelog.com/de/1.1.0/), die Versionen folgen [Semantic Versioning](https://semver.org/lang/de/).

## [Unreleased]

## 1.0.6 – 2026-12-09

### Hinzugefügt
- **Reader: mehr Einstellungen für den Text.** Die Reader-Einstellungen haben für Bücher mit Text diese neuen Optionen: Schriftart (Schrift des Buchs, Serif, Sans-Serif), Zeilenabstand, Seitenrand und Textfarbe. Dieselben Optionen stehen in „Einstellungen“ als Standard für alle Bücher.
- **Reader: Design „Schwarz“.** Das Design „Schwarz“ zeigt hellen Text auf schwarzem Hintergrund.
- **Reader: Einstellungen für das Textlayout.** Die Reader-Einstellungen haben für Bücher mit Text diese neuen Optionen: Blocksatz, Silbentrennung, Absatzabstand, Einzug der ersten Zeile, Wortabstand und Zeichenabstand. Absatzabstand und Einzug können den Wert des Buchs behalten.
- **Reader: mehr Optionen für Farben.** Die Option „Farben des Buchs auch im Design ‚Hell‘ ersetzen“ ersetzt feste Farben des Buchs im Design „Hell“. Die Option „Bilder in dunklen Designs“ dunkelt die Bilder eines Textbuchs in den Designs „Dunkel“ und „Schwarz“ ab oder invertiert sie. Comics bleiben unverändert.
- **Reader: mit den Lautstärketasten blättern.** Die Reader-Einstellungen haben den Schalter „Mit den Lautstärketasten blättern“. „Leiser“ öffnet die nächste Seite, „Lauter“ öffnet die vorherige Seite. Während die App vorliest, ändern die Lautstärketasten die Lautstärke.
- **Reader: Seite in der Position.** Das Menü des Readers zeigt das Kapitel, die Seite und die Prozentzahl, zum Beispiel „Kapitel 3 · Seite 41 von 280 · 15 %“. Im Layout „Scrollen“ und im langen Streifen zeigt ein kurzer Hinweis dieselbe Position, während du scrollst. Ein Textbuch zählt Seiten mit gleicher Textlänge, daher ändert die Schriftgröße die Seite nicht.

### Behoben
- **Reader: lesbarer Text in den dunklen Designs und im Design „Sepia“.** Manche Bücher legen eine feste Textfarbe fest, zum Beispiel Schwarz. Im dunklen Design war dieser Text schwarz auf dunklem Hintergrund. In den Designs „Dunkel“, „Schwarz“ und „Sepia“ ersetzt der Reader jetzt die Textfarben und die Hintergrundfarben des Buchs durch die Farben des Designs. Eine eigene Textfarbe ersetzt die Farben des Buchs ebenfalls. Das Design „Hell“ zeigt weiterhin die Farben des Buchs.
- **Reader: nächstes Kapitel im Layout „Scrollen“.** Das Layout „Scrollen“ zeigt ein Kapitel. Am Ende des Kapitels wechselte der Reader nicht zum nächsten Kapitel. Jetzt öffnet ein Wisch über das Ende des Kapitels hinaus das nächste Kapitel. Ein Wisch über den Anfang des Kapitels hinaus öffnet das vorherige Kapitel. Ein Tipp öffnet weiterhin das Menü.
- **Comics: langer Streifen im geöffneten Comic eingeschaltet.** Wenn du „Langer Streifen (Webtoon)“ in einem geöffneten Comic eingeschaltet hast, öffnete ein Wisch das Menü und der Streifen scrollte nicht. Jetzt scrollt der Streifen sofort.
- **Reader: Fehler am Ende des Buchs im Layout „Scrollen“.** Im Layout „Scrollen“ zeigte ein Wisch über das Ende des letzten Kapitels hinaus den Fehler „Das Buch konnte nicht geöffnet werden“. Derselbe Fehler trat am Anfang des ersten Kapitels auf. Jetzt bleibt der Reader an dieser Position.
- **Reader: 100 % am Ende des Buchs.** Der Reader berechnete den Fortschritt vom oberen Rand des Bildschirms. Auf der letzten Seite blieb der Fortschritt unter 100 %. Jetzt beträgt der Fortschritt 100 %, wenn das Ende des Buchs auf dem Bildschirm ist.
- **Reader: letzte Seite im langen Streifen.** Der lange Streifen zeigte die Seite am oberen Rand des Bildschirms an. Am Ende eines Comics zeigte der Reader die vorletzte Seite und weniger als 100 %. Jetzt zeigt der Reader die letzte Seite und 100 %, wenn das Ende des langen Streifens auf dem Bildschirm ist.
- **Reader: Seite und Prozent bei langem Kapitelnamen.** Ein langer Kapitelname schnitt die Seite und die Prozent im Positionstext ab. Jetzt kürzt der Reader den Kapitelnamen. Die Seite und die Prozent bleiben immer sichtbar.

## 1.0.5 – 2026-12-04

### Hinzugefügt
- **Hinweis auf die Nextcloud-App „E-Book Reader“.** Ein Nextcloud-Konto braucht auf dem Server die App „E-Book Reader“. Der Dialog „Konto hinzufügen“ nennt diese Voraussetzung jetzt unter dem Feld „Serveradresse“. Die neue Schaltfläche „Im Nextcloud App Store zeigen“ öffnet die Seite der App (`https://apps.nextcloud.com/apps/ebookreader`) im Browser. Wenn die App auf dem Server fehlt oder zu alt ist, steht die Schaltfläche direkt bei der Fehlermeldung. Lokale Ordner brauchen weiterhin keinen Server. Alle 12 Sprachen haben die neuen Texte.

### Geändert
- **Changelog auf Englisch und Deutsch.** `CHANGELOG.md` ist jetzt englisch. `CHANGELOG.de.md` ist die deutsche Fassung. Die Einträge ab Version 1.0.1 gibt es in beiden Sprachen, ältere Einträge nur auf Deutsch. Das GitHub-Release nutzt den englischen Text. Google Play bekommt die „Neuerungen“ auf Englisch (`en-US`) und Deutsch (`de-DE`). Der Text endet jetzt am letzten vollständigen Satz innerhalb von 495 Zeichen. Vorher endete er mitten im Wort.
- **Dependabot nur noch für Sicherheits-Updates.** `.github/dependabot.yml` setzt `open-pull-requests-limit: 0`. Dependabot öffnet keine wöchentlichen Versions-PRs mehr. Sicherheits-PRs kommen weiterhin. Dependabot öffnet sie gegen `main`.
- Reader-Bundle: `vite` 8.4.0 und `vitest` 5.1.2.
- GitHub Actions aktualisiert: `actions/setup-java` 6.3.0, `actions/setup-node` 7.1.0, `gradle/actions/setup-gradle` 6.4.1, `actions/upload-artifact` 7.0.2, `softprops/action-gh-release` 3.0.4.
- **Datenschutzerklärung ergänzt (12 Sprachen, Stand 25. November 2026).**
  - Neu: Absatz „Vorlesen“. Die App gibt den vorgelesenen Text an die Sprachausgabe des Geräts. Je nach Stimme verarbeitet der Anbieter der Sprachausgabe den Text auf dem Gerät oder auf seinen Servern.
  - Neu: Absatz zu den Links zu Google Play und zum Nextcloud App Store. Die App öffnet diese Seiten nur nach einem Tippen und sendet dabei keine Daten.
  - Neu: Ein deaktiviertes Konto behält alle Daten auf dem Gerät.
  - Die Überschrift nennt den Store-Namen „Ebook Reader for Nextcloud“ in der jeweiligen Sprache.
- **Veraltete Store-Texte entfernt.** `fastlane/metadata/android/` enthielt alte Store-Texte mit dem Namen „SomeCat Reader“. Kein Werkzeug hat sie verwendet. Der Ordner enthält jetzt nur noch App-Symbol und Feature-Grafik.
- **CI läuft seltener.** Die CI startet nur noch bei einem Pull Request nach `main` und auf Anforderung (Actions → CI → „Run workflow“). Pushes und Pull Requests nach `dev` starten keinen Lauf mehr. Der Release-Workflow prüft weiterhin jeden Tag. Die Debug-APK entsteht jetzt bei einem Lauf auf Anforderung.
- **Tests laden die Android-Laufzeit nicht mehr selbst.** Robolectric hat während der Tests eine Datei von Maven Central geladen. Maven Central hat oft mit HTTP 429 geantwortet, dann sind alle Robolectric-Tests fehlgeschlagen. Jetzt lädt Gradle die Datei (`android-all-instrumented`) und speichert sie im Gradle-Cache. Robolectric läuft im Offline-Modus. Gradle fragt zuerst den Spiegel von Maven Central bei Google (`maven-central.storage-download.googleapis.com`) und erst danach Maven Central.
- **README und Doku geprüft und korrigiert.**
  - README: Name „Ebook Reader for Nextcloud“, Links zu [Google Play](https://play.google.com/store/apps/details?id=com.somecatcode.ebookreader) und zum [Nextcloud App Store](https://apps.nextcloud.com/apps/ebookreader), weitere Funktionen, 12 Sprachen. Der Abschnitt „Voraussetzungen“ nennt, dass ein Nextcloud-Konto die Nextcloud-App „E-Book Reader“ auf dem Server braucht.
  - README: Node.js 24 statt 22. Das Beispiel für `appVersionCode` folgt jetzt der Formel (1.2.3 → `1020399`).
  - `docs/RELEASING.md`: echter Ablauf mit Branch `release/X.Y.Z`, zwei Pull Requests und annotiertem Tag. Die Variablen des Environments `play` haben Vorrang: Ein Tag lädt einen Entwurf in den internen Test hoch.
  - `docs/PLAY-STORE.md` und `docs/PLAY-CONSOLE-LEITFADEN.md`: Hinweis auf den heutigen Stand, Store-Name, 12 Sprachen, Server-App ab 1.0.0. Die Anleitung „App-Zugriff“ für die Prüfer sagt jetzt klar, dass in das Feld nur die Serveradresse gehört.

## 1.0.4 – 2026-11-23

### Geändert
- **Klarer Hinweis im Feld „Serveradresse“.** Unter dem Feld steht jetzt: „Nur die Serveradresse. Benutzername und Passwort gibst du danach im Browser ein.“ Wenn die Eingabe wie ein Benutzername oder Passwort aussieht, startet die App keine Anmeldung. Sie erklärt dann, was in das Feld gehört. Die App erkennt das an Leerzeichen, an einem `@` oder an einer Adresse ohne Punkt. `localhost` und IP-Adressen bleiben erlaubt. Grund: Bei der Prüfung durch Google Play hatten die Prüfer die Anmeldedaten in dieses Feld eingegeben.

### Behoben
- **Sprachwahl in der Play-Version.** Google Play installierte aus dem App Bundle nur die Sprachen des Geräts. Eine andere Sprache in Einstellungen → „Sprache“ zeigte darum weiter die alte Sprache. Das App Bundle enthält jetzt alle 12 Sprachen in jeder Installation.

## 1.0.3 – 2026-11-11

### Hinzugefügt
- **App bewerten und App teilen.** Die Einstellungen haben unter „Über“ zwei neue Einträge. „App bewerten“ öffnet die Seite der App in Google Play. Wenn Google Play fehlt, öffnet die App die Seite im Browser. „App teilen“ öffnet das Teilen-Menü von Android mit einem kurzen Text und dem Link zur App in Google Play.

### Behoben
- **Randlose Anzeige ohne veraltete APIs.** Google Play meldete für 1.0.2 drei APIs, die Android 15 nicht mehr unterstützt: `Window.setStatusBarColor`, `Window.setNavigationBarColor` und `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`. Die Aufrufe kamen aus `enableEdgeToEdge()` der AndroidX-Bibliothek. Die App verwendet diese Funktion nicht mehr. Das App-Design macht Statusleiste und Navigationsleiste jetzt durchsichtig. Ab Android 11 darf der Inhalt in jeden Kamera-Ausschnitt reichen (`always` statt `shortEdges`). Unter Android 8 und 9 bleibt die Navigationsleiste halbdurchsichtig dunkel.
- **Symbole der Statusleiste gut lesbar.** Die Symbole in Statusleiste und Navigationsleiste folgen jetzt dem Design der App, nicht dem Design des Systems. Bisher waren die Symbole kaum sichtbar, wenn das System dunkel und die App hell eingestellt war.

## 1.0.2 – 2026-11-06

### Geändert
- **Kontenverwaltung übersichtlicher.** Jedes Konto hat jetzt einen Schalter für „Aktiv“ statt der Schaltflächen „Aktivieren“ und „Deaktivieren“. Bearbeiten (neu anmelden), Synchronisieren und Entfernen sind jetzt Symbole. Die Symbole haben immer dieselbe Position, unabhängig vom Zustand des Kontos. Der Status steht als farbiges Label neben dem Kontonamen: grün bei „Verbunden“, rot bei Problemen. Während der Synchronisation dreht sich das Symbol. Bei einem deaktivierten Konto ist Synchronisieren nicht verfügbar. Die Einführung beschreibt den Schalter.

## 1.0.1 – 2026-11-06

### Hinzugefügt
- **Vier neue Sprachen:** Die App gibt es jetzt auch auf Italienisch, Portugiesisch (Brasilien), Koreanisch und Chinesisch (vereinfacht). Die Sprachen stehen in Einstellungen → „Sprache“ und in den Android-Einstellungen unter „App-Sprachen“. Datenschutzerklärung und Play-Store-Texte gibt es auch in diesen Sprachen. Portugiesisch aus Portugal zeigt die brasilianischen Texte. Chinesisch (traditionell) zeigt weiter Englisch.
- **Konto deaktivieren.** In der Kontenverwaltung hat jedes Konto die Schaltfläche „Deaktivieren“. Ein deaktiviertes Konto bleibt gespeichert: Anmeldung, Bücher, Lesefortschritt, Markierungen und Downloads bleiben erhalten. Die Bibliothek blendet die Bücher, Regale und Serien des Kontos aus, und die App synchronisiert das Konto nicht. Der Kontowechsel in der Bibliothek zeigt nur aktive Konten. Wenn alle Konten deaktiviert sind, zeigt die Bibliothek einen Hinweis mit Link zur Kontenverwaltung. „Aktivieren“ zeigt die Bücher wieder und startet sofort eine Synchronisation. Die Downloads-Ansicht zeigt die Downloads deaktivierter Konten weiter an, damit du den Speicherplatz verwalten kannst. Neue Datenbankversion 6 (Migration 5→6, alle vorhandenen Konten bleiben aktiv).

### Geändert
- Die Einführung (Einstellungen → „Einführung“) erklärt jetzt „Deaktivieren“ für Konten. Die Play-Store-Texte nennen das Vorlesen, Comics als langer Streifen und das Deaktivieren von Konten. Sie empfehlen die Server-App ab Version 1.0.0 statt 0.7.0.

## 0.7.1 – 2026-11-02

### Behoben
- **Vorlesen klingt flüssiger.** Die App gibt jetzt einen ganzen Absatz auf einmal an die Sprachausgabe, nicht mehr jeden Satz einzeln. Bisher machte die Sprachausgabe nach jedem Satz eine Pause und begann neu. Das klang abgehackt, besonders mit der Samsung-Sprachausgabe und bei Abkürzungen wie „Mr.“. Die Markierung folgt dem gesprochenen Satz weiter. Wenn die Sprachausgabe keine Position im Text meldet, schätzt die App die Position aus der Sprechdauer. Stimme, Sprache und Geschwindigkeit setzt die App nur bei einer Änderung neu.

## 0.7.0 – 2026-11-01

### Hinzugefügt
- **Vorlesen:** Im Reader-Menü „Vorlesen“ (sprechender Kopf) liest die App das Buch ab der aktuellen Seite mit der Sprachausgabe des Geräts vor, absatzweise und über Kapitel hinweg bis zum Buchende. Der gerade gesprochene Satz wird markiert, die Seite blättert mit. Steuerleiste mit vorherigem/nächstem Absatz, Pause, Tempo (0,5× bis 2×), Stimmenwahl und Beenden; ein Anruf oder eine andere Audio-App pausiert das Vorlesen, der Bildschirm bleibt währenddessen an.
- **Sprachen beim Vorlesen:** gelesen wird in der Sprache des Textes (aus dem Buch, auch wenn einzelne Absätze eine andere Sprache haben), sonst in der App-Sprache. Ist für die Textsprache keine Stimme installiert, liest die App in der App-Sprache und bietet „Stimmen installieren“ an. Die gewählte Stimme wird je Sprache gemerkt, das Tempo für alle; alle Texte gibt es in allen App-Sprachen. Comics und Fixed-Layout-Bücher haben keine Vorlesefunktion.

### Behoben
- Anmeldung an Nextcloud: Beendet Android die App, während man im Browser bestätigt (z. B. bei wenig Speicher), wartet sie nach dem Neustart weiter auf die Bestätigung, statt die Anmeldung zu verlieren. Der Anmeldevorgang wird dafür bis zu 20 Minuten im gespeicherten Zustand des Bildschirms gehalten und danach verworfen.
- Lokale Bibliotheken: Wird eine Datei im Ordner umbenannt oder in einen Unterordner verschoben, behält das Buch beim nächsten Einlesen Lesestand, Markierungen, Bewertung, Status und Cover (bisher galt es als neues Buch). Erkannt an gleichem Format und gleicher Größe plus gleicher Änderungszeit bzw. gleichem Dateinamen; uneindeutige Fälle werden nicht geraten.

### Geändert
- CI und Release-Workflow: Die Workflows nutzen jetzt Node.js 24 statt Node.js 22. Die Action `softprops/action-gh-release` ist auf v3.0.3 aktualisiert und läuft damit auf Node.js 24. GitHub zeigt keine Warnung zu Node.js 20 mehr.
- Release-Workflow: Der Build installiert jetzt das NDK 28.2.13676358 (`ndkVersion` in `app/build.gradle.kts`). Damit packt er die Symboltabellen der nativen Bibliotheken in das App Bundle. Google Play zeigt die Warnung „Dieses App Bundle enthält nativen Code und du hast keine Symbole zum Debuggen hochgeladen“ nicht mehr. Die CI prüft bei jedem Pull Request, dass der Build die Symboltabellen erzeugt.
- Release-Workflow: Der Upload zu Google Play nutzt den Parameter `tracks` statt `track`. Der alte Parameter `track` ist veraltet und erzeugte eine Warnung.

## 0.6.0 – 2026-10-30

### Hinzugefügt
- **Lange Streifen (Webtoons).** Comics im Format „langer Streifen“ zeigt der Reader als nahtlosen senkrechten Scroll (Reader-Core aus Server 1.0.0). Die Leseposition innerhalb einer Seite wird gespeichert und wiederhergestellt. Ein Schalter in den Buchdetails und in den Reader-Einstellungen setzt den Wert von Hand; „Automatisch erkennen“ stellt die Erkennung aus der Datei wieder her. Abzeichen auf Covern und Listenzeilen, Filter „Layout: Langer Streifen“ (`layout:longstrip`). Lokale Bibliotheken erkennen den Wert aus `ComicInfo.xml` (`Format`, `Tags`, `Genre`) wie der Server. Server-Aufrufe (`longstrip`, `resetLongstrip`) nur ab Server 1.0.0. Neue Datenbankversion 5 (Migration 4→5, die Synchronisation holt die Werte beim nächsten Abgleich nach).
- **Natürliche Bandreihenfolge.** Bände einer Serie sortieren nach Bandnummer und danach nach Titel in natürlicher Reihenfolge („2“ vor „10“). Fehlt `seriesIndex`, liest die App die Nummer aus Titel oder Dateiname (`Vol. 10`, `v02`, `Band 3`, `Tome 4`, `#7`, `Ch. 5`, `第3巻`, angehängte Zahl, bei Dateinamen auch führende Zahl). Dieselben Regeln wie der Server. Bände ohne Nummer stehen zuletzt, auch absteigend.
- **Vorschläge nach dem Lesen.** Am Ende eines Buchs (letzte Seite bzw. Doppelseite, bei langen Streifen und gescrolltem Text das untere Ende; der Reader meldet das Ende, die Prozentzahl zählt nicht) erscheint „Fertig gelesen“ mit „Weiterlesen: <nächster Band>“ und bis zu 4 ähnlichen ungelesenen Titeln. Dieselben Vorschläge stehen in den Buchdetails fertig gelesener Bücher. Die App berechnet sie lokal aus der Datenbank (offline und für lokale Bibliotheken): +3 gleicher Autor, +2 gleiches Genre, +1 gleiches Schlagwort, +1 gleiche Sprache, +1 gleiche Formatfamilie, höchstens ein Band je Serie.
- **Bildfilter für Comics.** Die Reader-Einstellungen haben für Comics die Regler „Helligkeit“ und „Kontrast“ (50–200 %) und den Schalter „Graustufen“. Der Filter gilt nur für die Seitenbilder, auch bei langen Streifen. „Bild zurücksetzen“ stellt das Originalbild wieder her. Die Werte gelten für alle Comics.
- **Meldung bei der Grenze für Markierungen.** Ein Buch hat höchstens 5000 Markierungen und Notizen (Grenze des Servers). Ist die Grenze erreicht, legt die App keine neue Markierung an und zeigt eine Meldung.

### Sicherheit
- **Reader-Core aktualisiert (Server-Stand 362f711).** Der Reader setzt die Content-Security-Policy in jedem Kapitel jetzt so, dass ein präpariertes Buch sie nicht umgehen kann. Die Kapitel-iframes tragen dieselbe Regel als Attribut `csp`, die WebView setzt sie durch. Der Reader entfernt Skripte, Event-Handler und `javascript:`-Links aus jedem Kapitel. Beim Entpacken gelten Grenzen (höchstens 100 000 Einträge, 256 MB pro Eintrag).
- **libarchive aktualisiert.** CBR, CB7 und CBT entpackt der Reader jetzt mit libarchive 3.8.10 statt 3.7.2. Die Dateien kommen aus dem Server-Repo (`packages/libarchive`), nicht mehr aus dem npm-Paket.

### Behoben
- **Formulare schließen nicht mehr beim Tippen daneben.** Bisher schloss ein Tipp neben einen Dialog das Formular, zum Beispiel beim Bearbeiten eines Buchs, um die Tastatur zu schließen. Die Eingaben gingen verloren. Das betrifft „Buch bearbeiten“, die Notiz zu einer Markierung, den Regal-Namen und das Hinzufügen eines Kontos. Diese Dialoge schließen jetzt nur noch über ihre Schaltflächen oder die Zurück-Taste.
- „Weiterlesen“ zeigt jetzt alle Bücher mit dem Lesestatus „Wird gelesen“ (zuletzt gelesene zuerst), auch ohne Lesefortschritt – dieselbe Auswahl wie der Statusfilter und die Web-App ab Server 0.11.1.
- Randlose Anzeige (Android 15): Im Querformat verdeckt eine seitliche Kameraaussparung keine Inhalte mehr. Die Themes setzen die ab Android 15 veralteten Attribute `android:statusBarColor` und `android:navigationBarColor` nicht mehr; `enableEdgeToEdge()` macht die Leisten transparent.

## 0.5.0 – 2026-10-13

### Hinzugefügt
- **Lokale Bibliotheken: Bücher löschen.** In den Buchdetails über „⋮“ → „Buch löschen“ (mit Rückfrage). Die Datei wird aus dem Ordner auf dem Gerät entfernt, Lesestand und Markierungen ebenso. Bei Nextcloud-Konten gibt es den Eintrag nicht.
- **Speicherplatz-Prüfung beim Kopieren/Verschieben auf das Gerät:** Vor dem Download prüft die App, ob im Zielordner genug Platz für das Buch plus 50 MB Reserve frei ist. Sonst bricht sie ab, bevor etwas geladen oder gelöscht wird, und nennt benötigten und freien Platz.
- **Vier neue Sprachen:** Die App ist jetzt auch auf Französisch, Arabisch, Türkisch und Dari verfügbar (zusätzlich zu Deutsch, Englisch, Spanisch und Japanisch). Arabisch und Dari werden von rechts nach links dargestellt; die Lesegesten im Reader bleiben an den Bildschirmseiten ausgerichtet.
- **Sprache einstellbar:** Einstellungen → „Sprache“ mit „Systemstandard“ und allen acht Sprachen, jede in ihrem eigenen Namen (Deutsch, English, Español, Français, 日本語, العربية, Türkçe, دری). Ohne Auswahl folgt die App der Systemsprache (nicht unterstützte Sprachen zeigen Englisch). Die Sprache erscheint auch in den Android-Systemeinstellungen unter „App-Sprachen“. Technisch über die AppCompat-Per-App-Sprache (MainActivity ist jetzt eine `AppCompatActivity`).
- Datenschutzerklärung und Play-Store-Texte gibt es zusätzlich auf Französisch, Arabisch, Türkisch und Dari (`docs/privacy/`, `fastlane/metadata/android/`).
- Test, der prüft, dass alle Übersetzungen exakt dieselben String-Namen und Platzhalter wie die englischen Texte haben.

### Geändert
- Einstellungen: Der Eintrag „Datenschutzerklärung“ zeigt nur noch den Titel und öffnet die Erklärung direkt in der App (wie „Lizenzen von Drittanbietern“), in der App-Sprache (Deutsch, Englisch, Spanisch, Japanisch; sonst Englisch). Quelle sind die Texte unter `docs/privacy/`, der Build kopiert sie in die App.

### Behoben
- **Kopieren/Verschieben zwischen Konten:** Brach der Download vom Nextcloud-Server unterwegs ab, entstand im lokalen Ordner eine abgeschnittene Datei ohne Fehlermeldung (z. B. eine CBZ mit 51 statt 147 MB: kein Cover, ließ sich nicht öffnen). Die App setzt einen abgebrochenen Download jetzt an der richtigen Stelle fort (HTTP-Range) und prüft jede Kopie: Bei lokalen Zielen müssen Dateigröße und SHA-256-Prüfsumme mit dem Original übereinstimmen, bei Nextcloud-Zielen die Dateigröße auf dem Server. Stimmt etwas nicht, wird die Kopie gelöscht, das Original bleibt erhalten (auch beim Verschieben) und die App meldet einen Fehler.
- „Weiterlesen“ zeigt nur noch begonnene Bücher mit dem Lesestatus „Wird gelesen“ und einem Fortschritt über 0 %; Bücher mit „Ungelesen“ erscheinen dort nicht mehr (wie in der Web-App).

## 0.4.0 – 2026-10-12

### Hinzugefügt
- **Lokale Bibliotheken:** Die App funktioniert jetzt auch ohne Server. Unter „Konto hinzufügen“ → „Ordner auf diesem Gerät“ wird ein Ordner (inkl. Unterordnern, auch auf der SD-Karte) zur eigenen Bibliothek; jeder Ordner ist ein eigenes Konto. Titel, Autoren, Serie, Beschreibung, Sprache, Verlag, ISBN, Genres und Cover werden aus EPUB, FB2/FBZ und CBZ gelesen, sonst gilt der Dateiname. Lesestand, Markierungen, Bewertung und Bearbeitungen bleiben auf dem Gerät. „Neu einlesen“ (bzw. Synchronisieren) nimmt neue und geänderte Dateien auf und entfernt gelöschte. Keine Speicherberechtigung nötig (Android-Ordnerauswahl). Beim Entfernen bleiben die Dateien im Ordner erhalten.
- **Kopieren und Verschieben zwischen Konten:** In den Buchdetails über „⋮“ → „In anderes Konto kopieren/verschieben“, in jede Richtung (lokal ↔ Nextcloud, Nextcloud ↔ Nextcloud). Bei Nextcloud-Zielen wählbarer Bibliotheksordner, belegte Dateinamen bekommen „(2)“. Lesestand, Status, Bewertung und Markierungen ziehen mit. Verschieben löscht das Original erst nach erfolgreicher Kopie (Nextcloud: in den Papierkorb); Bücher, die andere mit dir teilen, lassen sich nur kopieren.
- Datenbank Version 4 (Kontoart und Dateiverweis lokaler Bücher), bestehende Konten bleiben unverändert.
- **Anleitung beim ersten Start:** kurze Einführung in fünf Seiten (Willkommen, Bibliothek einrichten mit Ordner oder Nextcloud, Bücher finden, Lesen und Gesten, Offline/Kopieren/Verschieben), am Ende direkt „Bibliothek hinzufügen“. Erscheint einmal (auch nach dem Update) und ist unter Einstellungen → „Anleitung“ jederzeit wieder aufrufbar.

### Geändert
- Beschreibungen (Play Store, README, Datenschutzerklärungen) nennen die App nicht mehr nur als Nextcloud-Begleiter: Sie läuft auch eigenständig mit lokalen Ordnern.

### Behoben
- Anmeldung an Nextcloud musste manchmal zweimal gemacht werden: Während man im Browser bestätigte, fragte die App im Hintergrund weiter nach; auf Geräten, die Hintergrund-Apps das Netz sperren (z. B. Samsung), brach die Anmeldung nach wenigen Sekunden mit einem Netzwerkfehler ab. Jetzt pausiert die Abfrage im Hintergrund und läuft beim Zurückkehren sofort weiter.
- Textfelder (Suche, Serveradresse, Gerätename, „Buch bearbeiten“) ließen den Cursor beim Tippen nach vorne springen, weil der Wert verzögert aus dem Zustand zurückkam. Die Felder halten den Text jetzt lokal.

## 0.3.0 – 2026-10-11

### Hinzugefügt
- **Gesten im Reader:** Nach oben wischen öffnet das Menü mit Fortschrittsleiste, nach unten wischen schließt es bzw. schließt das Buch (die Position wird vorher gespeichert). Links/rechts tippen oder wischen blättert wie bisher.
- **Fortschrittsregler:** Die Fortschrittsleiste im Reader-Menü lässt sich ziehen, um schnell im Buch zu springen (Vorschau der Zielposition in Prozent, bei Comics als Seitenzahl).
- **Gesten-Erklärung** beim ersten Öffnen eines Buchs; später jederzeit über die Reader-Einstellungen („Gesten anzeigen“).
- **Neue Reiter „Geteilt“ und „Ordner“** (Reihenfolge wie in der Web-App: Bücher, Serien, Geteilt, Ordner, Regale; benötigt Server-App 0.10.0, auf älteren Servern bleiben sie ausgeblendet). „Geteilt“ zeigt die Bücher als Raster oder Liste, umschaltbar zwischen „Alle“, „Mit mir geteilt“ und „Von mir geteilt“. „Ordner“ durchsucht die Ordnerstruktur der Bibliothek (Pfadleiste, Hoch-Taste und Zurück-Geste, Unterordner mit Anzahl, optional inklusive Unterordnern). Beides wird lokal aus der Datenbank berechnet und funktioniert deshalb auch offline.
- **Teilen-Symbol** auf Buchcovern, Listenzeilen und Serien: „Von dir geteilt“ bzw. „Mit dir geteilt von …“ (mit Inhaltsbeschreibung für Screenreader).
- Datenbank (Version 3): neue Buchfelder `shared`, `owner` und `sharedOut`; beim Update startet automatisch ein vollständiger Abgleich, der sie füllt.

### Behoben
- Beim Drehen des Geräts sprang der Reader an die Position zurück, an der das Buch geöffnet wurde, und speicherte diese als Lesestand. Jetzt bleibt die aktuelle Seite erhalten (auch geänderte Reader-Einstellungen).

### Geändert
- Der Reiter „Serien“ zeigt weiterhin direkt alle Serien (kein Filter); die Tab-Leiste ist jetzt scrollbar.

## 0.2.1 – 2026-10-07

### Hinzugefügt
- Store-Grafiken für Google Play: App-Symbol (512 × 512) und Vorstellungsgrafik (1024 × 500) unter `fastlane/metadata/android/de-DE/images/`, erzeugt mit `scripts/store_graphics.py`.

### Geändert
- Play-Console-Leitfaden nennt keine echte Serveradresse und keinen echten Prüfer-Benutzer mehr (Platzhalter); `.gitignore` schließt Signaturschlüssel, Play-Service-Account-Dateien und `.env` aus.

## 0.2.0 – 2026-10-07

### Hinzugefügt
- Markierungen und Notizen in EPUB- und anderen Textbüchern, synchron mit der Web-App: Text auswählen, im Auswahlmenü „Markieren“ (in der zuletzt gewählten Farbe, danach Farbwahl Gelb/Grün/Blau/Pink/Lila wie im Web) oder „Notiz“ wählen; Antippen einer Markierung öffnet Farbe, Notiz und Löschen. Liste „Markierungen & Notizen“ im Reader (gruppiert nach Markierungen, Notizen und Lesezeichen, mit Kapitel und Position) zum Springen, Notiz bearbeiten und Löschen; im E-Ink-Modus als ruhige Vollbildseite ohne Animation. Comics und Fixed-Layout-Bücher haben keine Textauswahl; dort zeigt die Liste nur Lesezeichen aus der Web-App.
- Offline zuerst: Änderungen landen sofort in der Datenbank und werden beim nächsten Upload bzw. Sync hochgeladen (Upsert per UUID, Löschen als Tombstone); der Delta-Sync übernimmt Markierungen anderer Geräte samt Löschungen, bei Konflikten gewinnt wie auf dem Server der neuere `clientUpdatedAt`. Beim Öffnen eines Buchs werden seine Markierungen zusätzlich direkt vom Server aktualisiert.
- Datenbank Version 2 (Tabelle `annotation`) mit Migration; die Migration setzt den Sync-Cursor zurück, damit bereits vorhandene Markierungen beim ersten Sync ankommen (einmaliger Vollsync).
- Einstellungen: optionaler Eintrag „App unterstützen“ mit Spendenlink zu Ko-fi (https://ko-fi.com/somecatcode; nur in der APK von GitHub; im Google-Play-Build nie enthalten, da Play externe Spendenlinks von Privatentwicklern nicht erlaubt) und Seite „Lizenzen von Drittanbietern“.
- Server-Version: Die App liest bei jeder Synchronisation die Nextcloud-Version und die Version der Server-App „E-Book Reader“ (ab Server 0.8.0) und zeigt beide in den Konten an. Ist die Server-App älter als empfohlen (0.8.0), erscheint ein Hinweis in den Konten und in der Bibliothek; Funktionen lassen sich an Mindestversionen knüpfen (`ServerFeature`). Fehlt die Server-App ganz, bricht die Synchronisation mit „App nicht verfügbar“ ab.
- Regal- und Serienansicht: Umschalter zwischen Raster und Liste (gemeinsame Einstellung mit der Bibliothek) und Lesestand bei jedem Buch („Ungelesen“, Fortschritt in Prozent mit Balken, „Gelesen“ mit Häkchen).
- Sprachen: Spanisch und Japanisch (neben Deutsch und Englisch) für alle Texte der App inklusive Benachrichtigungen; Sprachauswahl pro App ab Android 13 (Systemeinstellungen → Apps → E-Book Reader → Sprache) über `locales_config.xml`.
- Zoom im Comic-Reader: mit zwei Fingern aufziehen (bis 5-fach, am Fingerpunkt verankert), vergrößerte Seite mit einem Finger verschieben, Doppeltippen wechselt zwischen eingepasst und 2,5-fach an der getippten Stelle. Vergrößert blättern weder Wischen noch Tipp-Zonen (Tippen blendet nur die Leisten ein/aus); Umblättern per Lautstärketaste, Tastatur, Inhaltsverzeichnis oder Tipp-Zone (eingepasst) setzt den Zoom zurück. Der Zoom ist rein visuell und landet nicht im gespeicherten Lesestand; im E-Ink-Modus ohne Animation.
- Reader-Einstellungen für Comics: „Ganze Seite“ oder „Seitenbreite“ einpassen (lange Seiten lassen sich bei Seitenbreite vertikal scrollen).
- Filter wie in der Web-App: Filterblatt mit Genres und Tags als Baum (Unterebenen mit „X/*“), Autoren, Serien, Formaten und „Braucht Pflege“ (fehlende Angaben); jeder Eintrag lässt sich einschließen oder ausschließen, aktive Filter als Chips (antippen wechselt ein/aus, × entfernt), „Alle/Eins muss passen“, Option „Gelesene ausblenden“ (Standard an, bleibt gespeichert).
- Smarte Regale: aktuellen Filter als smartes Regal speichern, Filter eines smarten Regals bearbeiten und zurückspeichern; smarte Regale verstehen jetzt auch Fehlend-Filter und Regal-Begriffe wie der Server.
- Regalverwaltung: Regale anlegen, umbenennen, sortieren und löschen; Bücher in den Buchdetails zu Regalen hinzufügen (auch neues Regal) und im Regal per langem Tippen entfernen; manuelle Regale zeigen die Reihenfolge des Servers.
- Buchdetails: Autor, Serie, Genres, Tags und Regale antippen filtert die Bibliothek danach.
- Synchronisation sichtbar: „Jetzt synchronisieren“ mit Zeitpunkt der letzten Synchronisation im Menü, Fortschrittsbalken während des Syncs.
- Release-Workflow: Tag `vX.Y.Z` baut signiertes AAB und APK, erstellt ein GitHub-Release mit APK und lädt das AAB samt R8-Mapping und „Neuerungen“ in den internen Test von Google Play (Anleitung: `docs/RELEASING.md`).
- Datenschicht (Phase 1/2/3): API-Client für die Nextcloud-App (OCS-Hülle, Basic-Auth mit App-Passwort, Fehlerabbildung, Fortschritts-Konflikt 409, Sync-Seiten), Login Flow v2, Versionsprüfung (Server-App fehlt oder älter als 0.5.0) und Widerruf des App-Passworts beim Abmelden.
- Konten: App-Passwörter AES-GCM-verschlüsselt (Android Keystore) in `noBackupFilesDir`; Entfernen eines Kontos löscht Datenbankzeilen und lokale Bücher.
- Bibliothek offline aus Room (Suche, Genres/Tags, Regale inkl. smarter Regale, Serien), Delta-Sync mit Cursor pro Seite in einer Transaktion (Löschmarker, ungültiger Cursor → Vollsync), periodische Synchronisation und manueller Sync über WorkManager.
- Lesefortschritt lokal zuerst mit Konfliktregel („neuere Position von …“), Offline-Bearbeitung von Metadaten, Bewertung und Lesestatus mit Warteschlange und Zusammenführung.
- Downloads über WebDAV mit Fortsetzen (`Range`/`If-Range`), `.part`-Datei, atomarem Umbenennen, höchstens zwei parallelen Downloads, Fortschrittsbenachrichtigung bei großen Dateien und automatischem Nachladen neuer Bände angepinnter Regale und Serien.
- Projektgrundgerüst (Phase 0): Gradle mit Version Catalog, Kotlin, Jetpack Compose mit Material 3 (dynamische Farben ab Android 12), Navigation mit Platzhalter-Bildschirmen (Konten, Bibliothek, Buchdetails, Reader, Downloads, Einstellungen).
- Technische Verträge (`docs/CONTRACTS.md`) mit Kotlin-Schnittstellen für API-Client, Konto-Speicher, Room-Datenbank, Repositories, Sync, Downloads und Reader-Bridge.
- Build-Pipeline für den Reader (`reader-web`, Vite) auf Basis von `reader-core` aus dem Server-Repo (Git-Submodul).
- CI mit Lint, Tests und Debug-Build.
- Oberfläche (Phase 1, W-UI): Material-3-Bildschirme mit ViewModels für Konten (Login Flow v2, Hinzufügen, Neu anmelden, Entfernen mit Widerruf des App-Passworts), Bibliothek (Konto-Umschalter bzw. alle Konten, Raster/Liste, Suche, Filter, Sortierung, Pull-to-Refresh, Regale und Serien, Offline-Anzeige, Fehlerbanner), Buchdetails mit minimaler Bearbeitung (Titel, Autoren, Serie, Genres, Tags, Bewertung, Lesestatus), Regal-/Serien-Details mit „Offline verfügbar“, Downloads/Speicher, Einstellungen und Reader-Bildschirm (Konflikt-Dialog „Neuere Position von …“, Inhaltsverzeichnis, Reader-Einstellungen, Bestätigung externer Links, Bildschirm anlassen, Systemleisten ausgeblendet).
- Texte auf Deutsch und Englisch, helles/dunkles Design mit dynamischen Farben, E-Ink-Modus (hoher Kontrast, keine Animationen), Zwei-Spalten-Layout auf Tablets, Benachrichtigungs-Berechtigung (Android 13+) vor dem ersten Download, Deep Link `ebookreader://downloads` für Benachrichtigungen.
- UI-, ViewModel- und Robolectric-Compose-Tests mit Fake-Repositories.
- Reader (Phase 4, Teil W-READER): Vollbild-Reader-Seite mit der vollständigen Bridge (`open`, `goTo`, `next`, `prev`, `setSettings`, `destroy` sowie `ready`, `opened`, `relocate`, `toc`, `externalLink`, `tap`, `error`), Quellen `file`, `remote-zip` und `remote-comic` mit Rückfall auf die ganze Datei, Themes (hell, Sepia, dunkel), Schrift, Zeilenabstand, Ränder, Blättern/Scrollen, Comic-Doppelseite und Leserichtung, E-Ink-Modus (reines Schwarz/Weiß, keine Animationen), Tipp-Zonen, Wischen und Tastatur. Mindestanforderung: WebView ab Chrome 103.
- Request-Proxy (`ReaderRequestProxyImpl`): bedient `/api/…` offline aus der lokalen Datei (Range, MIME-Typ) oder online über ein kleines `ReaderBackend`-Interface mit Server-Authentifizierung; Fehlerabbildung (Netzwerk → 504, 401 → `unauthorized`, fremde Hosts → 403, unbekannte Pfade → 404).
- `ReaderHostImpl` und `ReaderView`: gehärtete WebView (kein Datei-/Content-Zugriff, kein Mixed Content, Navigation weg vom Reader blockiert, Safe Browsing, Content-Security-Policy), Bridge-Nachrichten mit Thread-Wechsel, Lebenszyklus, optionale Lautstärketasten zum Blättern. Debug-Build enthält eine Test-Activity für den Reader.

### Geändert
- Die App ist nicht mehr quelloffen: Lizenz proprietär (alle Rechte vorbehalten) statt AGPL-3.0-or-later; Quellcode- und AGPL-Links aus den Einstellungen entfernt. Komponenten Dritter behalten ihre Lizenzen.
- Lesestatus und Lesefortschritt hängen zusammen: „Gelesen“ setzt den Fortschritt auf 100 %, „Ungelesen“ setzt ihn zurück; Lesen bis zum Ende markiert das Buch als gelesen, zurück an den Anfang als ungelesen.
- Sortierung nach Bewertung, Hinzugefügt und Zuletzt gelesen beginnt wie im Web absteigend.

### Behoben
- Regale zeigten keine Bücher: Die App hängte `format=json` an alle Anfragen an die E-Book-Reader-API an, und `GET /books` las das als Filter „nur Bücher im Format json“. Jetzt wählt nur der `Accept`-Header das Antwortformat, wie in der Web-App.
- Regale zeigten keine Bücher: die Mitglieder manueller Regale werden jetzt bei jeder Synchronisation und beim Öffnen eines Regals neu geladen (vorher wurden Änderungen übersprungen, wenn sich die Regalzeile auf dem Server nicht änderte).
