## How do HashSet and Treeset Perform in a simple benchmark?

For this test to work, I created a simple algorith with a list of common cuisines you can find in a food delivery app. The benchmark has been split in 3 parts so it can test these operations:

* add
* contains
* removes

in this test i'll compare the time it took for both HashSet and TreeSet to finish a specific test to complete. This will add, search or remove an element 100000 times over until the script is finished. A few test later and came up with these results:

HashSet consistently outperforms TreeSet in all three operations: adding, finding, and removing elements.

### Add() Operation

Add operations in HashSet range approximately from 6.25 ms to 14 ms, while TreeSet adds take significantly longer, from about 21 ms to nearly 38 ms. The difference can be explained by the internal data structure and their time complexity.

* Hashset makes use of a hash table for storage. In the average case, inserting an element is an O(1) operation, because the hash code is used to directly compute the position in the table
* Because TreeSset is backed by a self-balancing binary search tree, it takes 0(log n) time to inser t and element, since it the tree has to be traversed and rebalanced, to keep the sorted order.

### Contains() Operation

For the cotain methods the results were a little bit closer than the rest, but the difference is still visible. Find operations in HashSet are around 1.9 to 2.4 ms, whereas TreeSet find times are higher, roughly 8 to 13 ms.

* Hashset is on average O(1), because the hash code is used to jump directely to the bucket, where the element is stored
* In a Treeset, it has to walk down the tree, comparing the searched element to the nodes along the path, making that a 0(Log n) operation.

### remove() operation

for the final operation, the results, share almost the same results as the add() operation. Remove operations also show HashSet as faster, generally between 2.6 and 5.3 ms, compared to TreeSet's 8.7 to 15.3 ms

The reason of it, is actually the same as the other operations. Hashset finds the requested element via the hashcode first, then it removes it from the bucket. While Treeset is slower, because of it's sorted order, requiring O(log n) operations in a tree structure.

### Conclusion

So to conclude this test, we can confidnetly day that:

1. HashSet on average is faster for add, contains and remove, because these operations are on average O(1)
2. TreeSet is slower, because it has to mantain te sorted order, which requires O(log n)operations in a tree structure.
3. if you want to use fast operations on a set with unique elements and you don't care about ordering, use HashSet
4. If you need you elements to be sorted while trading in performance, use TreeSet
