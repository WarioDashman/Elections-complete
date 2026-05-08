# Onderzoek Java Streams binnen het Java Collection Framework 

--- 

# Inhoudsopgave 
1. Inleiding 
2. Onderzoeksvraag 
3. Theorie 
4. Onderzoeksmethode 
5. Implementatie en code 
6. Resultaten 
7. Analyse 
8. Praktijkvoorbeelden 
9. Conclusie 
10. Bronnenlijst 

--- 

# 1. Inleiding 
Binnen Java bestaan verschillende manieren om data te verwerken. Sinds Java 8 is het mogelijk om gebruik te maken van Streams binnen het Java Collection Framework. 

--- 

# 2. Onderzoeksvraag 

## Hoofdvraag 

Hoe beïnvloeden Java Streams en Parallel Streams de prestaties bij het verwerken van data in Java?

--- 

# 3. Theorie 

## 3.1 Java Collection Framework 

Het Java Collection Framework bestaat uit verschillende datastructuren zoals: 
- List 
- Set 
- Map 
- Queue 

---

## 3.2 Wat zijn Streams? 

Een Stream is een reeks operaties waarmee data verwerkt kan worden zonder de originele collectie aan te passen. Belangrijke methodes zijn: 

| Methode | Functie | 
|---|---| 
| stream() | Maakt een stream | 
| filter() | Filtert elementen | 
| map() | Wijzigt elementen | 
| sorted() | Sorteert elementen | 
| collect() | Verzamelt resultaten | 

Voorbeeld: 

```java
List<String> namen = List.of("Jan", "Piet", "Klaas");

namen.stream()
        .filter(naam -> naam.startsWith("J"))
        .forEach(System.out::println);

``` 

---

## 3.3 Streams versus traditionele loops 
### Traditionele loop 

```java 
List<Integer> resultaat = new ArrayList<>();

for (Integer getal : lijst) {
        if (getal % 2 == 0) {
        resultaat.add(getal * 2);
    }
}

```

### Stream 

```java 
List<Integer> resultaat = lijst.stream() 
        .filter(getal -> getal % 2 == 0) 
        .map(getal -> getal * 2) 
        .toList(); 
```

---

### Parallel Streams

Naast gewone Streams bestaan er ook Parallel Streams. Hierbij wordt de data verdeeld over meerdere CPU-cores, waardoor bewerkingen sneller kunnen verlopen bij grote datasets.

Voorbeeld:

```java
List<Integer> resultaat = lijst.parallelStream()
        .filter(getal -> getal % 2 == 0)
        .map(getal -> getal * 2)
        .toList();
```

---

# 4. Onderzoeksmethode

Voor dit onderzoek zijn drie verschillende implementaties van data-verwerking binnen Java vergeleken:

- Traditionele for-loop
- Stream API
- Parallel Stream API

## Testopzet

De prestaties zijn gemeten met behulp van een Java-programma waarin:

- drie datasetgroottes zijn gebruikt (100.000, 1.000.000 en 10.000.000 elementen)
- elke meting 5 keer is uitgevoerd
- het gemiddelde van deze 5 metingen is berekend
- gebruik gemaakt van System.nanoTime() voor nauwkeurige tijdsmetingen

## Warmup fase

Voorafgaand aan de metingen is een warmup uitgevoerd. Tijdens deze fase zijn alle implementaties meerdere keren uitgevoerd zonder resultaten op te slaan. Dit zorgt ervoor dat de JVM optimalisaties (zoals Just-In-Time compilation en caching) actief worden, waardoor de metingen betrouwbaarder zijn.

De gemeten bewerking bestond uit:

- filteren van even getallen
- vermenigvuldigen met 2

# 5. Implementatie en code

De volgende Java-implementatie is gebruikt voor het uitvoeren van de benchmarks:

## Genereren van data
De dataset bestaat uit willekeurige integers.

## Warmup
Voorafgaand aan de metingen wordt een warmup uitgevoerd om JVM-optimalisaties te activeren.

## Metingen
Elke implementatie wordt 5 keer uitgevoerd en het gemiddelde wordt berekend.

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StreamDemo {

    public static void main(String[] args) {
        int[] sizes = {100_000, 1_000_000, 10_000_000};

        for (int size : sizes) {

            System.out.println("\n==============================");
            System.out.println("Test met " + size + " elementen");
            System.out.println("==============================");

            List<Integer> lijst = generateData(size);

            warmup(lijst);

            double avgLoop = averageLoopTest(lijst);
            double avgStream = averageStreamTest(lijst);
            double avgParallel = averageParallelTest(lijst);

            System.out.printf("Gemiddelde Loop tijd: %.2f ms%n", avgLoop);
            System.out.printf("Gemiddelde Stream tijd: %.2f ms%n", avgStream);
            System.out.printf("Gemiddelde Parallel Stream tijd: %.2f ms%n", avgParallel);
        }
    }

    public static List<Integer> generateData(int size) {

        List<Integer> lijst = new ArrayList<>();

        Random random = new Random();

        for (int i = 0; i < size; i++) {
            lijst.add(random.nextInt(1000));
        }

        return lijst;
    }

    // JVM Warmup

    public static void warmup(List<Integer> lijst) {

        for (int i = 0; i < 3; i++) {

            List<Integer> loopResult = new ArrayList<>();

            for (Integer getal : lijst) {
                if (getal % 2 == 0) {
                    loopResult.add(getal * 2);
                }
            }

            lijst.stream()
                    .filter(getal -> getal % 2 == 0)
                    .map(getal -> getal * 2)
                    .toList();

            lijst.parallelStream()
                    .filter(getal -> getal % 2 == 0)
                    .map(getal -> getal * 2)
                    .toList();
        }
    }

    // Traditionele Loop

    public static double averageLoopTest(List<Integer> lijst) {

        double total = 0;

        for (int i = 0; i < 5; i++) {

            long start = System.nanoTime();

            List<Integer> result = new ArrayList<>();

            for (Integer getal : lijst) {
                if (getal % 2 == 0) {
                    result.add(getal * 2);
                }
            }

            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        return total / 5;
    }

    // Stream

    public static double averageStreamTest(List<Integer> lijst) {

        double total = 0;

        for (int i = 0; i < 5; i++) {

            long start = System.nanoTime();

            List<Integer> result = lijst.stream()
                    .filter(getal -> getal % 2 == 0)
                    .map(getal -> getal * 2)
                    .toList();

            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        return total / 5;
    }

    // Parallel Stream

    public static double averageParallelTest(List<Integer> lijst) {

        double total = 0;

        for (int i = 0; i < 5; i++) {

            long start = System.nanoTime();

            List<Integer> result = lijst.parallelStream()
                    .filter(getal -> getal % 2 == 0)
                    .map(getal -> getal * 2)
                    .toList();

            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        return total / 5;
    }
}


```

---

# 6. Resultaten 

| Elementen | Loop | Stream | Parallel Stream |
|---|---|---|---|
| 100.000 | 3.78 ms | 3.57 ms | 1.46 ms |
| 1.000.000 | 23.65 ms | 14.17 ms | 17.77 ms |
| 10.000.000 | 283.12 ms | 181.47 ms | 114.74 ms |

---

# 7. Analyse

Uit de resultaten blijkt dat de prestaties van de verschillende implementaties afhankelijk zijn van de grootte van de dataset.

Bij kleinere datasets is het verschil tussen de implementaties minimaal. De traditionele loop presteert hier vergelijkbaar met Streams.

Bij grotere datasets worden duidelijke verschillen zichtbaar. De Stream API presteert beter dan de traditionele loop, waarschijnlijk door interne optimalisaties van het Java Collection Framework.

De Parallel Stream laat de beste prestaties zien bij de grootste dataset. Dit komt doordat de verwerking wordt verdeeld over meerdere CPU-cores.

De resultaten laten ook zien dat Parallel Streams niet altijd de snelste optie zijn bij kleinere datasets. Dit komt door de overhead van het opzetten van meerdere threads.

---

# 8. Praktijkvoorbeelden

| Situatie | Beste keuze |
|---|---|
| Kleine datasets | For-loop |
| Grote datasets | Parallel Stream |
| Complexe leesbare data-transformaties | Stream |

---

# 9. Conclusie

Uit dit onderzoek blijkt dat de keuze tussen een traditionele loop, Stream en Parallel Stream afhankelijk is van de situatie en de grootte van de dataset.

Streams bieden betere leesbaarheid en presteren vaak beter bij grotere datasets. Parallel Streams bieden de beste prestaties bij zeer grote datasets doordat gebruik wordt gemaakt van meerdere CPU-cores.

Hieruit blijkt dat Streams niet alleen een modernere manier van programmeren zijn, maar ook performance voordelen kunnen bieden in de juiste context.

---

# 10. Bronnenlijst 

1. Oracle Documentation - Stream API https://docs.oracle.com/javase/8/docs/api/java/util/stream/package-summary.html 
2. Oracle Tutorials - Streams https://docs.oracle.com/javase/tutorial/collections/streams/ 
3. Baeldung - Java Streams https://www.baeldung.com/java-8-streams