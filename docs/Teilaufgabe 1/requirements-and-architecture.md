# Software Engineering I - Teilaufgabe 1 (Anforderungsanalyse und Planungsphase)

## Abgabedokument - Teilaufgabe 1 (Anforderungsanalyse und Planungsphase)

This repository contains a university project developed as part of the Software Engineering I course.

The project focuses on the implementation of a Java client for a treasure hunt game.  
The server and the communication protocol were provided as part of the course environment.  
My work mainly covers client-side architecture, map handling, pathfinding, game-state processing, and CLI visualization.

## Aufgabe 1: Anforderungsanalyse

Analyse der Spielidee (Tipp: Netzwerkprotokolldokumentation kann zusätzlich beim Verständnis der Spielidee helfen) um 7 unterschiedliche Anforderungen (bestehend aus 3 funktionalen, 3 nichtfunktionalen und einer zusätzlichen Designbedingung) nach den folgenden Kriterien zu dokumentieren. Achten Sie darauf die in Skriptum und der Vorlesung behandelten **Qualitätsaspekten** (besonders: atomar, Aktor/System, Aktion, wann, standardisierte Schlüsselwörter) durchgehend zu berücksichtigen.

### Typ der Anforderung: funktional

**Anforderung 1**

- **Anforderung**: Generierung der vollständigen Spielkarte - Nachdem beide KIs an den Server ihre eigene Kartenhälfte gesendet haben, muss der Server eine vollständige Spielkarte aus den beiden Kartenhälften generieren.
- **Bezugsquelle**: Im 2.Absatz der Spielidee steht: "Nach Start des Clients registrieren sich die KIs für das Spiel am Server und erstellen/tauschen danach mit dem Server Kartenhälften aus. Die Karte, auf welcher gespielt wird, ist hierbei nicht fest vorgegeben, sondern entsteht durch die Kombination dieser zufällig erzeugten Kartenhälften durch den Server."

**Anforderung 2**

- **Anforderung**: Abfrage des Reihezustands – Der Server muss dem Client ermöglichen, den eigenen Reihezustand abzufragen, damit das Spiel rundebasierte ablaufen kann.
- **Bezugsquelle**:  Im 9.Absatz der Spielidee steht: "Eine KI darf aber keine Aktion setzen solange die andere KI an der Reihe ist. Der Server unterstützt dies, können Clients doch abfragen ob diese gerade an der Reihe sind"

**Anforderung 3**

- **Anforderung**: Bereitstellung des aktuellen Spielstatus - Der Server muss den aktuellen Spielstatus bereitstellen, sodass beide Clients ihn jederzeit abfragen können.
- **Bezugsquelle**: Im 8.- und 9.Absatz der Spielidee steht: "Das Aufnehmen eines Schatzes und die Übernahme der Burg erfolgen automatisch durch den Server, sobald eine Spielfigur das jeweilige Spielfeld der Karte betritt. ... (dieser ist jetzt im vom Server verwalteten "Inventar" der KI).", "Eine KI darf aber keine Aktion setzen solange die andere KI an der Reihe ist. Der Server unterstützt dies, können Clients doch abfragen ob diese gerade an der Reihe sind"

### Typ der Anforderung: nicht funktional

**Anforderung 4**

- **Anforderung**: Bedenkzeit pro Spielaktion - Die KI muss jede Spielaktion innerhalb von maximal 5 Sekunden Bedenkzeit durchführen, damit ein Spiel insgesamt maximal 10 Minuten dauert.
- **Bezugsquelle**: Im 10.Absatz der Spielidee steht: "Für jede dieser rundenbasierten Spielaktion hat die KI maximal 5 Sekunden Bedenkzeit. Insgesamt dauert ein Spiel maximal 10 Minuten."

**Anforderung 5**

- **Anforderung**: Zuverlässige Kartenprüfung nach der Generierung - Der Server muss nach der Kartengenerierung die Kartenhälften zuverlässig auf Regelkonformität prüfen.
- **Bezugsquelle**: Im 16.Absatz de Spielidee steht: "Jede Kartenhälfte muss mindestens 10% Bergfelder, 48% Wiesenfelder, 14% Wasserfelder und 2% Burg beinhalten. ... Diese und andere in diesem Dokument genannte Bedingungen/Regeln sind vom Client einzuhalten und vom Server zu überprüfen."(=Zuverlässigkeit)

**Anforderung 6**

- **Anforderung**: Zuverlässige Regelverstoß-Erkennung - Der Server muss bei jeder Aktion Regelverstöße zuverlässig erkennen und behandeln, sodass die betroffene KI automatisch verliert.
- **Bezugsquelle**: Im 16.Absatz der Spielidee steht: "Diese und andere in diesem Dokument genannte Bedingungen/Regeln sind vom Client einzuhalten und vom Server zu überprüfen. Letzterer reagiert, bei Bedarf, mit passenden Fehlerrückmeldungen und Sanktionen sodass die betroffene KI verliert und die andere KI automatisch gewinnt."(=Zuverlässigkeit)

### Typ der Anforderung: Designbedingung

**Anforderung 7**

- **Anforderung**: Visualisierung der Karte durch CLI - Der Client muss die Spielkarte und den Spielstatus über eine Kommandozeilen-Schnittstelle(CLI) visualisieren, um den Spielverlauf für den Benutzer verständlich darzustellen.
- **Bezugsquelle**: Im letzten Absatz der Spielidee steht: "Während des Spiels müssen die Karte und deren bekannten Eigenschaften und wichtige Spielzustände von den Client mittels command-line interface(CLI) für Anwender nachvollziehbar visualisiert werden."


## Aufgabe 2: Anforderungsdokumentation

Dokumentation einer zum relevanten Bereich passenden Anforderung nach dem vorgegebenen Schema. Ziehen Sie eine Anforderung heran, für die alle Bestandteile der Vorlage mit relevantem Inhalt sinnvoll befüllt werden können. Wir empfehlen hierzu eine **funktionale** Anforderung auszuwählen. Für diese lässt sich Aufgabe 2 in der Regel leichter umsetzen.

## Dokumentation Anforderung

- **Name**: Bereitstellung des aktuellen Spielstatus
- **Beschreibung und Priorität**: Der Server muss jederzeit den aktuellen Spielstatus - die aktuelle Spielerposition, den Kartenzustand, den Spilzustand un eine gamestateId - für beide Clients bereitstellen.<br>
    Die Clients können diesen Status regelmäßig abfragen, um den Spielverlauf korrekt zu steuern und auf der Karte darzustellen.   
    - **Priorität**: Hoch
- **Relevante Anforderungen**:<br>
    - **Abfrage des Reihezustands**: Der Server muss dem Client ermöglichen, den eigenen Reihezustand abzufragen, damit das Spiel rundenbasiert ablaufen kann.<br> 
    - **Visualisierung der Karte durch CLI**: Der Client muss die Spielkarte und den Spielstatus über eine Kommandozeilen-Schnittstelle(CLI) visualisieren, um den Spielverlauf für den Benutzer verständlich darzustellen.
- **Relevante Business Rules**: <br>
    [Welche Regeln basierend aus den typischen Geschäftsalltag müssen für diese Anforderung berücksichtigt bzw. eingehalten werden, um diese korrekt umsetzen zu können? Es handelt sich hierbei um besondere Anforderungen. Daher Anforderungen für die explizit Prüflogik in den Code eingebaut würde bzw. werden muss um sicherzustellen, dass sich alle Beteiligten (z.B. der Client während der Kommunikation mit dem Server) an diese halten. Diese sind zumeist deshalb spezifischer als die Formulierung der Anforderungen. Im Falle der Übung stellt die Spielidee eine gute Quelle dafür dar da darin vermerkt ist wo, wann, warum und wie etwas validiert/geprüft wird.]
    - Die Abfrage des Spielstatus durch einen Client ist nur möglich, wenn die Registrierung am Server erfolgreich abgeschlossen wurde.<br>
      Falls dies nicht der Fall ist, werden Anfragen vom Server agbewiesen.
      - Bezugsquelle: Netzwerkprotokoll -8. Abfrage des Spielstatus: "Die Abfrage eines Spielstatus durch den Client kann erst nach der Registrierung eines Clients beginnen da hierzu die SpielID aber auch die SpielerID benötigt werden."
    - Zwischen zwei Abfragen vom gleichen Client müssen mindestens 0,4 Sekunden liegen.<br>
      Falls der Client zu schnell mehrmals abfragt, werden die Anfragen vom Server mit Verzögerung bearbeitet.
      - Bezugsquelle: Netzwerkprotokoll -8. Abfrage des Spielstatus: "Um zu verhindern, dass der Server überlastet wird, sollte zwischen zwei vom gleichen Client durchgeführten Abfragen zum Spielstatus mindestens eine Zeitspanne von 0,4 Sekunden vergehen.I st ein Client zu schnell werden die zugehörigen Anfragen vom Server mit Verzögerung bearbeitet."
    - Wenn ein Spieler einen Schatz aufsammelt, muss der Server diesen aus der Karte entfernen und im inventar speichern.<br>
      Wenn das nicht passiert, könnte derselbe Schatz mehrmals eingesammelt werden, was ein Regelverstoß ist.
      - Bezugsquelle: Im 8.Absatz der Spielidee: "Im Falle des Schatzes wird hierbei der gerade aufgenommene Schatz direkt auch von der Karte entfernt (dieser ist jetzt im vom Server verwalteten "Inventar" der KI)."
    - Jede Status-Antwort vom Server muss eine gameStateId enthalten.<br>
      Diese ID zeigt, ob sich der Spielstatus seit der letzten Abfrage geändert hat.<br>
      Falls sie sich nicht geändert, soll der Client noch keine neue Aktion senden.
      - Bezugsquelle: Netzwerkprotokoll -8.2. Antwort des Servers: "Relevant ist außerdem noch das Element gameStateId. Dieses beinhaltet eine zufällig erstellte ID, welche es ermöglicht zu erkennen ob die vom Server angelieferten Statusinformationen sich seit der letzten Abfrage durch Ihren Client geändert haben. Ist dies der Fall hat sich auch die gameStateId geändert."
    
### Impuls/Ergebnis - Typisches Szenario
**Vorbedingungen:**

- Beide KIs haben sich erfolgreich am Server registriert und die vollständige Spielkarte erhalten.
- Das Spiel hat bereits begonnen.
- Der Spielstatus enthält Informationen über die aktuelle Spielerposition, den Kartenzustand (z.B. Terrain, Schatz- und Burgstatus), den Spielzustand(z.B. MustAct oder MustWait) sowie eine gameStateId zur Überprüfung von Änderungen seit der letzten Abfrage.

**Hauptsächlicher Ablauf:**

- Impulse: Die KI möchte eine Aktion durchführen und sendet eine Spielstatus-Abfrage an den Server (inkl. SpielID und SpielerID), um zu prüfen, ob sie am Zug ist.
  - Ergebnis: Der Server prüft die SpielID und SpielerID.
- Impulse: Die IDs wurden erfolgreich validiert.
  - Ergebnis: Der Server antwortet mit einem responseEnvelope, das alle Spielstatus-Informationen enthält.
- Impulse: Die KI empfängt das responseEnvelope und erkennt, dass sie am Zug ist.
  - Ergebnis: Die KI führt eine Bewegung auf das gewünschte Feld aus.

**Nachbedingungen:**

- Die KI verfügt über den aktuellen Spielstatus mit allen relevanten Informationen.
- Die KI hat erkannt, dass sie am Zug ist, und hat eine gültige Spielaktion durchgeführt.
- Der Server hat die Aktion entgegengenommen und wird sie im nächsten Spielstatus berücksichtigen.

### Impuls/Ergebnis - Alternativszenario
**Vorbedingungen:**

- Beide KIs haben sich erfolgreich am Server registriert und die vollständige Spielkarte erhalten.
- Das Spiel hat bereits begonnen.
- Der Spielstatus enthält Informationen über die aktuelle Spielerposition, den Kartenzustand (z.B. Terrain, Schatz- und Burgstatus), den Spielzustand(z.B. MustAct oder MustWait) sowie eine gameStateId zur Überprüfung von Änderungen seit der letzten Abfrage.

**Hauptsächlicher Ablauf:**

- Impulse: Die KI möchte eine Aktion durchführen und sendet eine Spielstatus-Abfrage an den Server (inkl. SpielID und SpielerID), obwohl sie bereits vor weniger als 0.4 Sekunden eine Abfrage gesendet hat.
  - Ergebnis: Der Server bearbeitet die Anfrage mit Verzögerung und liefert ein responseEnvelop mit veralteten Daten(alter Spielstatus und gleiche gameStateId).
- Impulse: Die KI erhält den Spielstatus mit unveränderter gameStateId.
  - Ergebnis: Die KI erkennt, dass sich der Status nicht geändert hat und führt keine neue Aktion aus.
- Impulse: Die KI wartet mindestens 0.4 Sekunden.
  - Ergebnis: Die KI sendet erneut eine Spielstatus-Abfrage.

  
**Nachbedingungen:**

- Die KI hat die Aktion kurz verzögert, da die Spielstatusdaten veraltet waren.
- Nach Ablauf der Wartezeit(mindestens 0.4 Sekunden) hat die KI erneut den Spielstatus abgefragt.
- Die Aktion wird anschließend basierend auf dem aktualisierten Spielstatus durchgeführt.

### Impuls/Ergebnis - Fehlerfall
**Vorbedingungen:**

- Beide KIs haben sich erfolgreich am Server registriert und die vollständige Spielkarte erhalten.
- Das Spiel hat bereits begonnen.
- Der Spielstatus enthält Informationen über die aktuelle Spielerposition, den Kartenzustand (z.B. Terrain, Schatz- und Burgstatus), den Spielzustand(z.B. MustAct oder MustWait) sowie eine gameStateId zur Überprüfung von Änderungen seit der letzten Abfrage.

**Hauptsächlicher Ablauf:**

- Impulse: Die KI möchte eine Aktion durchführen und sendet eine Spielstatus-Abfrage an den Server (inkl. SpielID und SpielerID), um zu prüfen, ob sie am Zug ist.
  - Ergebnis: Der Server prüft die SpielID und SpielerID.
- Impulse: Eine der beiden IDs wird vom Server als ungültige erkannt.
  - Ergebnis: Der Server antwortet mit einem responseEnvelope, das eine entsprechende Fehlerbeschreibung beinhaltet.
- Impulse: Die KI empfängt das responseEnvelope.
  - Ergebnis: Die KI kann den Status nicht abrufen und muss die übermittelten IDs überprüfen.


**Nachbedingungen:**

- Der Spielstatus wurde nicht aktualisiert, da die Anfrage ungültig war.
- Die KI kann bis zur erfolgreichen Statusabfrage keine gültige Aktion durchführen.
- Der Fehler muss im CLI ausgegeben, um Debugging zu ermöglichen.

### Benutzergeschichten
- [Zugehörige User Stories, welche die Anforderung genauer beschreiben mit folgendem Aufbau: Als \<Rolle> möchte ich \<Ziel/Wunsch> um s folgendes \<Nutzen> zu erreichen. Geeignete Rollen wären: (Menschlicher) Anwender, Client, KI oder Server. Darauf achten alle drei Themen abzudecken (Rolle, Ziel, Nutzen).]
- Als KI möchte ich vom Server die Informationen über den Spielstatus erhalten, um entscheiden zu können, ob ich am Zug bin und welche Aktion ich durchführen soll.
- Als KI möchte ich vom Server Informationen über den Spielstatus erhalten, um entscheiden zu können, ob ich den Schatz suchen oder die gegnerische Burg suchen soll.
- Als Client möchte ich regelmäßig den aktuellen Spielstatus abfragen, um dem Spieler eine aktuelle Darstellung des Spielfeldes in der CLI zu ermöglichen.

### Benutzerschnittstelle
- 
   ```
   First A B C 
   Second Step
   And Something More
   ``` 
- `Let's go
- 
  `[INFO] Spiel Status`<br>
  `-gameStateId: g20`<br>
  `-Status: MustAct`<br>
  `-Schatz eingesammelt: Nein`<br><br>
  `[INFO] Spiel Status`<br>
  `-gameStateId: g21`<br>
  `-Status:MustWait`<br>
  `-Schatz eingesammelt: Ja`<br>
  `[INFO] Schatz eingesammelt!`<br>
  ```
  <Spielkarte>
  ------------------------------------
  |             42.Runde             |
  ------------------------------------
  |Player1|Schatz O||Player2|Schatz x|
  ------------------------------------
  |   W  ~  W  W  W  W  W  W  B  W   |
  |   W  W  W  W  ~  W  ~  P  O  W   |
  |   W  W  ~  B  W  W  W  W  ~  W   |
  |   W  W  W  W  W  B  ~  W  W  W   |
  |   W  B  ~  W  ~  W  W  W  B  ~   |
  |   ~  W  B  W  W  W  W  S  W  W   |
  |   W  W  W  G  B  W  ~  W  ~  W   |    
  |   W  B  ~  W  W  W  W  W  W  B   |
  |   W  W  W  ~  W  ~  W  B  W  W   |
  |   W  W  W  W  W  W  W  W  W  W   |
  ------------------------------------
  - W: Wiesenfeld
  - ~: Wasserfeld
  - B: Bergfeld
  - O: Burg
  - P: Player Position
  - G: Gegner Position
  - S: Schatz
  ```

### Externe Schnittstellen
- **Schnittstelle Polling**: Es wird ein einfaches Polling verwendet, bei dem der Client regelmäßig (ca. alle 0,4 Sekunden) den aktuellen Spielstatus vom Server abfragt.<br>
    Dazu sendet der Client eine Anfrage mit Spiel-ID und Spieler-ID. Der Server antwortet mit den aktuellen Daten, z.B. Spielerpositionen, Schatzstatus, gameStateId und ob der Spieler gerade am Zug ist.

## Aufgabe 3: Architektur entwerfen, modellieren und validieren

### Klassendiagramm

![Erstellung eines Diagramms, initialer Dialog](TemplateImages/Klassendiagramm.svg) 
- Die Beziehung zwischen `StrategyController`, `PathFinder` und `TargetSelector` stellt keine Vererbung, sondern eine Komposition dar. Der `StrategyController` nutzt die Funktionalitäten der anderen beiden Klassen, indem er sie als Felder enthält (Has-a-Beziehung), anstatt von ihnen zu erben (Is-a-Beziehung).<br>
    Eine Aktualisierung im Klassendiagramm war aufgrund eines Dateiverlusts leider nicht mehr möglich.
### Sequenzdiagramm 1

![Erstellung eines Diagramms, initialer Dialog](TemplateImages/Sequenzdiagramm_1.svg) 

### Sequenzdiagramm 2

![Erstellung eines Diagramms, initialer Dialog](TemplateImages/Sequenzdiagramm_2.svg) 

## Aufgabe 4: Quellen dokumentieren

Dokumentieren Sie Ihre Quellen. Dies ist für Sie wichtig, um die Einstufung einer Arbeit als Plagiat zu vermeiden. Inhalte, die direkt aus dem Moodle Kurs dieses Semesters der LV Software Engineering 1 stammen, können zur Vereinfachung weggelassen werden. Alle anderen Inhalte sind zu zitieren. Die Vorgabe des Studienpräses der Universität Wien lautet: *"Alle fremden Gedanken, die in die eigene Arbeit einfließen, müssen durch Quellenangaben belegt werden."*

### Aufgabe 1: Anforderungsanalyse

- **Kurzbeschreibung der Übernommenen Teile**: Alle Anforderungen
- **Quellen der Übernommenen Teile**: Spielidee von SE1

### Aufgabe 2: Anforderungsdokumentation

- **Kurzbeschreibung der übernommenen Teile**: Relevante Business Rules
- **Quellen der übernommenen Teile**: Netzwerkprotokoll von SE1, Spielidee von SE1
- **Kurzbeschreibung der übernommenen Teile**: Begriff und Beschreibung von “Polling” unter Externe Schnittstellen
- **Quellen der übernommenen Teile**: Netzwerkprotokoll, https://de.wikipedia.org/wiki/Polling_(Informatik)

### Aufgabe 3: Architektur entwerfen, modellieren und validieren
- **Kurzbeschreibung der übernommenen Teile**: Darstellung von statischen Variablen im Klassendiagramm
- **Quellen der übernommenen Teile**: https://icarus.cs.weber.edu/~dab/cs1410/textbook/9.Classes_And_Objects/static.html
- **Kurzbeschreibung der übernommenen Teile**: Darstellung des Sequenzdiagramms
- **Quellen der übernommenen Teile**: https://brownbears.tistory.com/511
- **Kurzbeschreibung der übernommenen Teile**: Erstellung des Sequenz- und Klassendiagramms
- **Quellen der übernommenen Teile**: Die Hauptidee stammt aus der Mitschrift der SE1-Übung und den bereitgestellten Kursmaterialien.
