# Inbetriebnahme

Für die Inbetriebnahme nach dem erstmaligen Download oder Kopieren auf ein System muss das Projekt mit IntelliJ gestartet werden. IntelliJ sollte beim erstmaligen Start automatisch alle benötigten Dependencies herunterladen und installieren. Währenddessen kann die Startkonfiguration angepasst werden (siehe Abb. 1 & 2). Dort wird der Tomcat-Ordner vom Projekt ausgewählt, danach das Artifact, das gebaut werden soll (es können beide gebaut werden), und anschließend angegeben, welches deployt werden soll (in unserem Fall `VS_Hausarbeit:war`).

![Tomcat Server Local Startkonfiguration 1](readme_images/config1.png)

*Abbildung 1: Tomcat Server Local Startkonfiguration 1*

![Tomcat Server Local Startkonfiguration 2](readme_images/config2.png)

*Abbildung 2: Tomcat Server Local Startkonfiguration 2*

Sollte das Programm auf einem nicht-Windows x86_64 System ausgeführt werden, muss in der `pom.xml` unter `properties` das Betriebssystem angepasst werden. Während des Projekts hat die automatische Betriebssystemerkennung über die `pom.xml` nicht funktioniert, weshalb dies manuell erfolgen muss. Sollte dies vergessen werden, wird ein Protobuf-Fehler im Terminal ausgegeben, da die Protobuf-Dependency als einzige diese benötigt.

```xml
<properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <protobuf.version>4.28.2</protobuf.version>
    <grpc.version>1.63.0</grpc.version>
    <java.version>17</java.version>
    <os.detected.classifier>windows-x86_64</os.detected.classifier>
</properties>
```
Nach der Installation und der pom.xml-Anpassung muss zunächst ein mvn clean und anschließend ein mvn compile durchgeführt werden. Diese Maven-Befehle können entweder über die Konsole ausgeführt werden oder in IntelliJ über View → Tool Windows → Maven. Dort öffnet sich ein Fenster, in dem Maven-Befehle per Klick ausgeführt werden können. Unter VS_Hausarbeit → Lifecycle befinden sich die benötigten Befehle clean und compile.

Es kann vorkommen, dass das grpc-Package nicht erkannt wird, unter Ubuntu ist dieser Fall bekannt. In diesem Fall muss das Verzeichnis target/generated-sources/protobuf als generated source manuell deklariert werden (siehe Abb. 3). Nun sollte das Projekt grundsätzlich startklar sein.

Es müssen nur noch die IP-Adressen der beiden Geräte, die die Server hosten, übernommen werden. Von dem Tomcat-Server muss die IP-Adresse in der config.js angepasst werden:

```javascript
const IP = "192.168.178.139";
const PORT = 8080;
const BASE_URL = "http://" + IP + ":" + PORT + "/VS_Hausarbeit_war";
```
```java
Die IP-Adresse des DBGrpcServers muss im Package login -> grpc in der Klasse DBGrpcClient unter dem TODO angepasst werden:
public static PlayerServiceGrpc.PlayerServiceBlockingStub getStub() {
    if (stub == null) {
        // TODO: Hier IP-Adresse anpassen
        channel = ManagedChannelBuilder.forAddress("192.168.178.70", 50051)
            .usePlaintext()
            .build();
        stub = PlayerServiceGrpc.newBlockingStub(channel);
    }
    return stub;
}
```

![Ordner als generated source markieren](readme_images/grpc_source.png)
*Abbildung 3: Ordner als generated source markieren*

Nun kann die Datenbank gestartet werden und anschließend der Tomcat-Server. Bekannte Fehler beim erstmaligen Ausführen:

- Permission denied

- Port already in use

Um den Permission denied zu beheben, müssen die Berechtigungen für die .sh (Linux) bzw. .bat (Windows) Dateien in apache-tomcat/bin gesetzt werden, damit sie ausführbar sind.
Den Port already in use kann man beheben, indem die Anwendung, die auf dem Port läuft, beendet oder der Port für den Tomcat-Server angepasst wird. Dies muss in der Startkonfiguration und der config.js vorgenommen werden.