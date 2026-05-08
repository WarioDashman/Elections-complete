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

Wat zijn de verschillen tussen traditionele loops en Java Streams binnen het Java Collection Framework? 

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

namen.stream().filter(naam -> naam.startsWith("J")).forEach(System.out::println); 
``` 

---

## 3.3 Streams versus traditionele loops 
### Traditionele loop 

```java 
List<Integer> resultaat = new ArrayList<>(); for (Integer getal : lijst) { if (getal % 2 == 0) { resultaat.add(getal * 2); } } 
```

### Stream 

```java 
List<Integer> resultaat = lijst.stream() .filter(getal -> getal % 2 == 0) .map(getal -> getal * 2) .toList(); 
```

---

# 4. Onderzoeksmethode 

Voor het onderzoek zijn drie methodes met elkaar vergeleken: 
1. Traditionele for-loop 
2. Stream 
3. Parallel Stream 

De uitvoeringstijd werd gemeten met:

```java 
System.currentTimeMillis() 
```

---

# 5. Implementatie en code 

## Genereren van testdata 

```java
 List<Integer> lijst = new ArrayList<>(); 
 
 Random random = new Random(); 
 
 for (int i = 0; i < 10_000_000; i++) { lijst.add(random.nextInt(1000)); } 
 
```

---

## Traditionele loop 

```java 
long startLoop = System.currentTimeMillis(); 

List<Integer> resultLoop = new ArrayList<>(); 

for (Integer getal : lijst){
    if (getal % 2 == 0) {resultLoop.add(getal * 2);}
} 
  
  long endLoop = System.currentTimeMillis(); 
  
  System.out.println("Loop tijd: " + (endLoop - startLoop) + " ms"); 
  ``` 

---

## Stream 

```java 
long startStream = System.currentTimeMillis(); 

List<Integer> resultStream = lijst.stream()
        .filter(getal -> getal % 2 == 0)
        .map(getal -> getal * 2) .toList(); 

long endStream = System.currentTimeMillis(); 

System.out.println("Stream tijd: " + (endStream - startStream) + " ms"); 
``` 

---

## Parallel Stream 

```java 
long startParallel = System.currentTimeMillis(); 

List<Integer> resultParallel = lijst.parallelStream()
        .filter(getal -> getal % 2 == 0)
        .map(getal -> getal * 2) .toList(); 

long endParallel = System.currentTimeMillis(); 

System.out.println("Parallel Stream tijd: " + (endParallel - startParallel) + " ms"); 
``` 

---

# 6. Resultaten 

| Elementen | Loop | Stream | Parallel Stream |
|---|---|---|---|
| 100.000 | 7.55 ms | 8.61 ms | 10.80 ms |
| 1.000.000 | 87.85 ms | 45.07 ms | 27.82 ms |
| 10.000.000 | 421.91 ms | 651.25 ms | 312.92 ms |

---

# 7. Analyse 

Uit de resultaten blijkt dat traditionele loops bij kleinere datasets relatief snel presteren. Bij 100.000 elementen was de traditionele loop iets sneller dan de Stream implementatie.

Bij 1.000.000 elementen presteerden Streams en vooral Parallel Streams beter. Dit komt waarschijnlijk doordat de JVM optimalisaties toepast en Parallel Streams meerdere CPU-cores gebruiken.

Bij 10.000.000 elementen werd zichtbaar dat gewone Streams juist trager werden dan traditionele loops. De Parallel Stream bleef echter de snelste oplossing doordat de verwerking verdeeld werd over meerdere threads.

De resultaten tonen aan dat de prestaties van Streams afhankelijk zijn van de grootte van de dataset en de overhead van de gebruikte implementatie. 

---

# 8. Praktijkvoorbeelden 

| Situatie | Beste keuze | 
|---|---|
| Kleine eenvoudige verwerking | For-loop | 
| Grote datasets | Parallel Stream | 
| Leesbare business logica | Stream | 

---

# 9. Conclusie 

Uit het onderzoek blijkt dat Streams zorgen voor kortere en beter leesbare code. De prestaties verschillen echter afhankelijk van de grootte van de dataset.

Bij kleinere datasets presteerde de traditionele loop beter of vergelijkbaar. Bij grotere datasets leverde de Parallel Stream de beste prestaties doordat meerdere CPU-cores gebruikt werden.

Hieruit blijkt dat de keuze voor Streams afhankelijk is van de situatie, de grootte van de dataset en de gewenste prestaties.

---

# 10. Bronnenlijst 

1. Oracle Documentation - Stream API https://docs.oracle.com/javase/8/docs/api/java/util/stream/package-summary.html 
2. Oracle Tutorials - Streams https://docs.oracle.com/javase/tutorial/collections/streams/ 
3. Baeldung - Java Streams https://www.baeldung.com/java-8-streams