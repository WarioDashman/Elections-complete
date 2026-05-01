## How do HashSet and Treeset Perform in a simple benchmark?

For this test to work, I created a simple algorith with a list of common cuisines you can find in a food delivery app. The benchmark has been split in 3 parts so it can test theese methods:

* add
* contains
* removes

in this test i'll compare the time it took for both HashSet and TreeSet to finish a specific test to complete. This will add, search or remove an element 100000 times over until the script is finished. A few test later and came up with these results:

HashSet consistently outperforms TreeSet in all three operations: adding, finding, and removing elements.

### Add() element

Add operations in HashSet range approximately from 6.25 ms to 14 ms, while TreeSet adds take significantly longer, from about 21 ms to nearly 38 ms. reasons as to why is .....


### Contains element

For the cotain methods the results were a little bit closer and the rest. Find operations in HashSet are around 1.9 to 2.4 ms, whereas TreeSet find times are higher, roughly 8 to 13 ms.


### remove() element

Remove overations also show HashSet as faster, generally between 2.6 and 5.3 ms, compared to TreeSet's 8.7 to 15.3 ms
