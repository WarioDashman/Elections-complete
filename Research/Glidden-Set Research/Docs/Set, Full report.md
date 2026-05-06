# Hashset vs TreeSet: the better use for sorting

## Introduction

In cases when you're creating or saving data, it's always important to find out that everything has been saved in the correct way. That is to make sure that the data stays intact when something terrible happens, such as a natural disaster.

But the issue with some of the interfaces in the Java Collection framework, is that not all interfaces work the same way as the other one. The list interface for example is very flexible for multiple use cases, since duplicates in that interface are allowed. You can also be assured that the order you gave them will be preserved and shown when you run the application. But with Set it's not the case depending on what for set interface you're using.

So in a case of a project where you want to use the set interface and preserve the order of the list you have given them, we first have to know what Set actually is, what it does and what the sub versions are and how they function.

## Set

The set interface is part of the Java collection framework. This one is mostly used for storing a collection of unique elements.

As an interface, Set does not allow duplicates and does not preserve the order of elements, with the exemptions of TreeSet, that uses a sorted order.

### Implementation

Classes that implement the Set interface are HashSet and TreeSet. There is also another Set class, called LinkedHashSet, but this will be not so intensively mentioned in this research.

## Function of Hash/TreeSet

Now that we know what the classes are, it is then good to find out what those classes do and what the differences are of each other

**HashSet**: collections of elements where every element is unique. It uses an internal Hash table to store information, which provides constant-time  performance for operations, like add, remove and contains, because of hashing. It also can contain at most one null value.

**TreeSet**: A collection elements that can store unique elements in a sorted order.  It implements NavigableSet and is backed by a Red-Black tree, also known as a self-balancing binary search tree.

## Main- and Subquestions

In the event that we then use a Set interface we come up with this question:

#### **How do you make a responsible choice between HashSet and TreeSet in a concrete Java application when working with collections without duplicates?**

And the subquestion I’m focussing on are these:

* what are the requirements of choosing a collection type?
* How do HashSet and TreeSet Perform in a simple benchmark?
* Based on what criteria can you make a decision in a realistic scenario?

## What are the requirements of choosing a collection type?

When it comes to find the right collection type is to find what are your demands or wishes for your application. Important requirements are for example:

* performance (many inserts? many lookups?)
* the need for sorting or not
* whether duplicates are allowed or not (relevant if you doubt between Set/List)
* memory usage
* readability and clarity of the code

First you need to find out what it must do. If for example you want to build an algorithm to know if a certain name exist with the list interface, then you use the method contains(), which can be slower when it has to deal with a lot of Data. But you have no need to sort it since you only need to check if it exists. in the case of memory usage it's fine, but certainly not better than a set, and as we have discovered, a list allows duplicates, where a Set doesn't.

In contrast, if we use the same example but with a HashSet, the performance compared to list is much better, cause of the faster search speeds per search commando. Sorting is not necessary, since sorting is not important. And the memory usage  might be a little overboard for hashing, but it's mostly acceptable. And Lastly since you make use of a set interface, you know that you're dealing with unique elements. In the end, when comparing their difference between List and HashSet, the latter would then be the logical choice.

Another example could be A database with unique animal species, with a row where you can find the specific country where the animal lives. If you use HashSet, it needs a lot of inserts(add) with a few of iterations, which make HashSet quite fast. But with TreeSet, it performs a little slower, but it always will sort the results. Speaking of sorting, with Hashset, there's no need for it since it always shows it in an unpredictable order, while TreeSet does it in alphabetical order. When you compare their memory usage, you'll see that HashSet is more compact than TreeSet, since the latter makes use of the tree structure. And readability should also be clear, since hash makes sure that you know that you want unique cities, but with tree, you see instantly, that it's unique and sorted.

Depending on what you think is important, you then choose either

* Hashset, because you value unique elements and high performance without sorting
* TreeSet, when you want unique elements and that the set is sorted.

## How do HashSet and TreeSet Perform in a simple benchmark?

For this test to work, I created a simple algorithm with a list of common cuisines you can find in a food delivery app. The benchmark has been split in 3 parts so it can test these operations:

* add
* contains
* removes

```java
public class TestScript {
    public static void main(String[] args) {
        // ===== 1. Klein voorbeeld: verschil in volgorde =====

        hashSetCategories.addCategory("Fastfood");
        hashSetCategories.addCategory("Italian");
        hashSetCategories.addCategory("Asian");
        hashSetCategories.addCategory("Vietnamese");
        hashSetCategories.addCategory("Spanish");

        treeSetCategories.addCategory("Fastfood");
        treeSetCategories.addCategory("Italian");
        treeSetCategories.addCategory("Asian");
        treeSetCategories.addCategory("Vietnamese");
        treeSetCategories.addCategory("Spanish");

        System.out.println("HashSetCategories: " + hashSetCategories.getCategories());
        System.out.println("TreeSetCategories: " + treeSetCategories.getCategories());
    }
}
```

in this test I'll compare the time it took for both HashSet and TreeSet to finish a specific test to complete. This will add, search or remove an element 100000 times over until the script is finished. A few test later and came up with these results.

```java
 int n = 100000; // test number of elements
public class TestScript {
    public static void main(String[] args) {
        java.util.HashSet<Integer> hashSet = new java.util.HashSet<>();
        java.util.TreeSet<Integer> treeSet = new java.util.TreeSet<>();

        long startAddHashSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            hashSet.add(i);
        }
        long endAddHashSet = System.nanoTime();

        long startAddTreeSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            treeSet.add(i);
        }
        long endAddTreeSet = System.nanoTime();

        long startContainHashSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            hashSet.contains(i);
        }
        long endContainHashSet = System.nanoTime();

        long startContainTreeSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            treeSet.contains(i);
        }
        long endContainTreeSet = System.nanoTime();

        long startRemoveHashSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            hashSet.remove(i);
        }
        long endRemoveHashSet = System.nanoTime();

        long startRemoveTreeSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            treeSet.remove(i);
        }
        long endRemoveTreeSet = System.nanoTime();
    }
}  
  
```

HashSet consistently outperforms TreeSet in all three operations: adding, finding, and removing elements.


| Operation | HashSet (ms) | TreeSet (ms) |
| --------- | ------------ | ------------ |
| Add       | 6.25-14      | 21-38        |
| Contains  | 1.9-2.4      | 8-13         |
| Remove    | 2.6-5.3      | 8.7-15.3     |

### Add Operation

Add operations in HashSet range approximately from 6.25 ms to 14 ms, while TreeSet adds take significantly longer, from about 21 ms to nearly 38 MS. The difference can be explained by the internal data structure and their time complexity.

* Hashset makes use of a hash table for storage. In the average case, inserting an element is an O(1) operation, because the hash code is used to directly compute the position in the table
* Because TreeSet is backed by a self-balancing binary search tree, it takes 0(log n) time to insert and element, since it the tree has to be traversed and rebalanced, to keep the sorted order.

### Contains Operation

For the contains methods the results were a little bit closer than the rest, but the difference is still visible. Find operations in HashSet are around 1.9 to 2.4 ms, whereas TreeSet find times are higher, roughly 8 to 13 ms.

* Hashset is on average O(1), because the hash code is used to jump directly to the bucket, where the element is stored
* In a TreeSet, it has to walk down the tree, comparing the searched element to the nodes along the path, making that a 0(Log n) operation.

### remove operation

for the final operation, the results, share almost the same results as the add() operation. Remove operations also show HashSet as faster, generally between 2.6 and 5.3 ms, compared to TreeSet's 8.7 to 15.3 ms

The reason of it, is actually the same as the other operations. Hashset finds the requested element via the hashcode first, then it removes it from the bucket. While TreeSet is slower, because of it's sorted order, requiring O(log n) operations in a tree structure.

Conclusion
So to conclude this test, we can confidently say that:

1. HashSet on average is faster for add, contains and remove, because these operations are on average O(1).
2. TreeSet is slower, because it has to maintain the sorted order, which requires O(log n)operations in a tree structure.
3. if you want to use fast operations on a set with unique elements, and you don't care about ordering, use HashSet.
4. If you need your elements to be sorted while trading in performance, use TreeSet.

## Based on what criteria can you make a decision in a realistic scenario?

For every use case, there are always several factors you have to consider before you choose your preferred collection type. In the case where the only importance of the data structure is to check, whether a specific product or object exists, then you might choose for Hashset, because it is much faster than TreeSet. however, when you really want the structural order of a list of elements, while trading off memory and performance, then it's better to use TreeSet.

Here are a few examples of use cases and what the best option is for each one of them.

### Datacenters

Imagine a large datacenter with thousands of servers. The monitoring system needs to keep track of which server IDs are currently active, and it must quickly check whether a particular server is already in the active set.

In this scenario, the main requirement is fast lookup and updates: servers can go online and offline frequently, and the system needs to check “is this server already active?” many times per second. The order of the servers does not matter for monitoring; it is not important whether they are listed alphabetically or in any other order.

Because of that, a HashSet is the better choice here. It offers very fast add, contains and remove operations (on average O(1)), which is ideal for a high‑volume monitoring system. A TreeSet would add unnecessary overhead here, because the sorted order of the server IDs does not provide any extra value for this use case.

### Usernames in a web application

In a web application, every user must have a unique username. When a new user registers, the system has to check whether the chosen username is already taken. This check happens very often, especially for large platforms.

In this case, the most important requirement is to quickly check for existence and to guarantee uniqueness. The order of usernames is not relevant for the registration process itself. Therefore, using a HashSet to store all usernames is a logical choice: it provides fast contains checks and ensures that no duplicates can be added.

### Product categories shown to a user

In an online shop, the list of product categories is often shown in alphabetical order to make it easier for users to scan the list. For example: "Books", "Clothing", "Electronics", "Toys", etc. Each category should appear only once, and it should always be sorted.

Here, the main requirements are uniqueness and a consistent sorted display order. Performance is still important, but the number of categories is usually limited compared to the number of products. In this scenario, a TreeSet is a good choice, because it automatically keeps all categories in sorted order while still preventing duplicates.

### Autocomplete for city names

Consider a search bar that offers autocomplete suggestions for city names while the user is typing. The system needs to quickly find all cities that start with a certain prefix (for example, "Am" → "Amersfoort", "Amsterdam", etc.), and these results should be shown in alphabetical order.

For this kind of prefix search and sorted output, a TreeSet (or more generally a NavigableSet) is more suitable. Because the elements are stored in sorted order, it becomes possible to efficiently retrieve a range of values, for example all cities between "Am" and "An". This is something that a HashSet cannot do efficiently, since it does not maintain any ordering.

## Answer to the Main question

With all the facts we have seen about both classes, the answer is actually simpler than it first appears.

In many use cases, you will choose a HashSet, because it is faster than its counterpart TreeSet. However, that does not mean that TreeSet is useless. Because of the way each class is implemented and the different advantages they offer in specific scenarios, it is important to think about a few key requirements before making a choice.

You can ask yourself the following questions:

* Does my data structure need to be ordered or sorted?
* Is performance and memory usage critical for this application?
* Does the collection need to guarantee uniqueness of elements?
* Do I need extra sorted operations, such as getting the smallest or largest element, or all elements within a certain range?

Depending on your answers for a particular application, you can then decide whether HashSet or TreeSet is the better option.

For use cases where you need high performance, but you do not care about the order of the elements, such as tracking active servers in a datacenter or collecting unique usernames in a web application, a HashSet is usually the best option. When an ordered set is necessary, and you do not mind that operations are slower, for example when displaying categories in alphabetical order or implementing autocomplete suggestions, then a TreeSet is the more appropriate choice.
