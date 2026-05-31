# Sprint review Sprint 3
In deze document laten we zien wat er is gedaan met de website en hoever we daarin zitten op basis van onze Issue board

## Issue board

 

Hier kunnen we zien dat, op één enkele user story na, zo goed als alles wat we van plan waren te doen deze sprint is voltooid. Soms kwam het wel naar voren dat het een en andere niet werkte, maar met hulp van het team zelf, hebben we het kunnen fixen en ervoor kunnen zorgen dat het prima zichtbaar is.

 
## Glidden
 

 

Het maken van de pagina was in zekere zin wel wat ingewikkeld in het begin, zeker wanneer je niet precies weet, hoe je het precies voor elkaars gaat krijgen om het waar te maken. Maar met een beetje hulp van het internet, is het me gelukt om het werkende te krijgen, zodat ik me kan focussen op de onderzoeksopdracht.  Al is het wel een beetje fragiel. Na een merge, waarbij, na het oplossen van merge conflicten, de pagina niet zo goed meer werkte, heb ik hulp gevraagd aan mijn teamgenoot, en hij heeft het kunnen fixen.
  
Dit is de pagina, waarbij je de kandidaten kunt zien van de partij kunt vinden met de resultaten van de meest recente verkiezing. Wat ook te zien is, is de hoeveel kandidaten er mee doen met de verkiezingen, inclusief of ze zijn verkozen zijn of niet. Wat nog wel te zien moet zijn, is de geschiedenis en de standpunten van de partijen, waar ik me op ga focussen in de laatste sprint. 


## Meshano
Mijn focus deze sprint lag in het verder ontwikkelen van de footer en navigatie bar. Die zijn beiden goed gelukt.
 

Verder was het ook nog de bedoeling dat ik resultaten kan vergelijken tussen partijen, kandidaten etc. Dat is mij voor de helft gelukt. Het is nu mogelijk om partijen, kandidaten etc. aan te klikken en de stemmen te zien, maar alleen is dat nog niet te vergelijken met de resultaten. Ik heb dat niet af kunnen krijgen, omdat ik moeite kreeg met het maken van de diagrammen en het aansluiten met de partijen kandidaten etc.
 

 
 
Zoals hierboven kan je zien dat je opties kan kiezen tussen het jaar en ook nog partijen, kandidaten, gemeenten, kieskringen en stembureaus. Alleen werkt het nog niet 100%. Dat wil ik dus afmaken in de volgende sprint

## Monsif 
Ik heb me deze sprint gefocust op het maken van de voting guide en het verbeteren van de functionaliteiten binnen de applicatie. Hierbij heb ik gewerkt aan een overzichtelijke en gebruiksvriendelijke ervaring voor de gebruiker.
 

 
    
Een user story waar Glidden wat hulp bij nodig had. Ik heb hem hier geholpen met inplaats van hardcoded data te gebruiken, data op te halen vanuit de backend van de xml bestanden. Data over de partij zelf inclusief dingen zoals de partij foto, word opgehaald door een simpele stuk code in de backend die de wikidata en wikipedia gratis aanroept en de benodigde data zo door geeft voor display. Nu is er meer data om de gebruiker verder te informeren over de specifieke politieke partij.
     
Ookal was het een could have, ik heb alsnog gewerkt aan een news pagina, zodat we de gebruikers ook verder kunnen begeleiden en kunnen informaren over de nederlandse verkiezingen. De NOS en NU.nl gratis apis worden gebruikt om zo news posts op te halen en te displayen op onze website. Ze worden in de backend specifiek gefiltered voor specifiek de nederlandse verkiezingen.
     
Na het registreren, word je automatisch ingelogd. In de backend word een secure key aangemaakt die word doorgestuurd naar de frontend. De key zelf heeft een expiration date dus de gebruiker word uiteindelijk ook automatisch uitgelogd als hij zelf niet uitlogd. Bij het inloggen gebeurt hetzelfde, het aanmaak van een secure key. Bij het uitloggen word deze verwijdert en de gebruiker word uitegelogd. Hierdoor kan de gebruiker geen forums creëren of replies plaatsen onder andere forums.
     
Na het inloggen, kan de gebruiker forums creeeren en replies posten onder andere forums. Daarnaast krijgt de gebruiker een specifieke ui voor zijn eigen forums waar diegene kan bekijken hoeveel likes en views de forum heeft gekregen. Ook kan de gebruiker hier de forum deleten of editen
         

De gebruiker kan andere forums en replies bekijken. De forums kunnen gesorteerd worden, gefiltered worden per verkiezing en per categorie. Ook is er een zoek functie om specifieke keywords op te zoeken. De forums en replies kunnen ook geliked worden, maar de gebruiker moet ingelogd zijn om te kunnen liken en te kunnen replyen.
 
## Kyle Duttenhofer
Mijn gedeelte ging voornamelijk over de landing pagina en de interactieve kaart:
- Mijn interactieve kart is vrij goed gelukt waar ik best trots op ben. De kaartdelen laten de informatie zien zoals ik dat wil en de kaart word ook volgens GeoJSON data van CBS zelf gemaakt. Het enige probleem zit nog in de styling en dat de constituencies niet altijd daadwerkelijk goed zitten. Dit moet nog verbeterd worden.

- De landing pagina is af, hij ziet er vrij professioneel uit, dus misschien dat later nog gespeeld kan worden met de kleuren. Daarnaast kunnen mensen scrollen voor meer informatie, en om de leuke functies van ons website te tonen.