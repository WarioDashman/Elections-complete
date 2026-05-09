# Research into the Queue Interface within the Java Collection Framework

---

# Table of Contents
1. Introduction
2. Research Question
3. Theory
4. Research Method
5. Implementation and Code
6. Results
7. Analysis
8. Practical Examples
9. Conclusion
10. References

---

# 1. Introduction

In Java, one of the most common things you need to do is work with collections of data. The Java Collection Framework gives you a bunch of ready-made tools to do this, like lists, sets and queues. This research focuses on the `Queue` interface, which works like a real-life queue, the first person in line is the first one to get served (also called FIFO: First-In, First-Out).

The `Queue` interface has been part of Java since Java 5 and lives in the `java.util` package. There are two main ways to use it: with `LinkedList` or with `ArrayDeque`. At first glance they seem to do the same thing, but under the hood they work quite differently. This research looks at what those differences are and when you would choose one over the other.

---

# 2. Research Question

## Main Question

What are the differences between `LinkedList` and `ArrayDeque` as implementations of the Queue interface within the Java Collection Framework, and when should each be used?

## Sub-questions

1. What is the Queue interface and how does it work within the Java Collection Framework?
2. How does `LinkedList` implement the Queue interface internally?
3. How does `ArrayDeque` implement the Queue interface internally?
4. What are the measurable performance differences between `LinkedList` and `ArrayDeque` for common Queue operations?
5. In which practical situations is one implementation a better choice than the other?

---

# 3. Theory

## 3.1 The Java Collection Framework

The Java Collection Framework (JCF) is basically a big toolkit that Java gives you for storing and working with groups of data. It is made up of:

- **Interfaces**: the blueprints that define what something should be able to do (e.g., `List`, `Set`, `Map`, `Queue`)
- **Implementations**: the actual classes you use (e.g., `ArrayList`, `HashSet`, `LinkedList`, `ArrayDeque`)
- **Algorithms**: built-in methods for things like sorting and searching

## 3.2 What is the Queue Interface?

A `Queue` is a collection where you add things at the back and take them out from the front. This is the FIFO principle, the first element you put in is the first one you get back out. Think of it like a printer queue: the first document you send gets printed first.

The most important methods in the Queue interface are:

| Method | Description |
|---|---|
| `offer(e)` | Adds an element to the back of the queue (returns false if it fails) |
| `poll()` | Takes and removes the element at the front, returns null if empty |
| `peek()` | Looks at the front element without removing it, returns null if empty |
| `add(e)` | Adds an element, but throws an exception if it fails |
| `remove()` | Removes the front element, but throws an exception if empty |
| `element()` | Looks at the front element, but throws an exception if empty |

Example:

```java
Queue<String> queue = new LinkedList<>();
queue.offer("First");
queue.offer("Second");
queue.offer("Third");

System.out.println(queue.poll()); // Output: First
System.out.println(queue.peek()); // Output: Second
```

## 3.3 LinkedList as a Queue

`LinkedList` implements both the `List` and `Deque` interfaces (and since `Deque` extends `Queue`, it works as a Queue too). Internally, it stores data as a **doubly linked list**; each element is a small object called a Node, which holds the value plus two pointers: one pointing to the previous element and one to the next.

**Characteristics:**
- Can grow as big as needed without resizing
- Each element takes up extra memory because of the two pointers
- Adding or removing from the front or back is O(1)
- Getting an element by index is O(n): it has to walk through the list

```java
Queue<Integer> linkedQueue = new LinkedList<>();
linkedQueue.offer(10);
linkedQueue.offer(20);
linkedQueue.poll(); // removes 10
```

## 3.4 ArrayDeque as a Queue

`ArrayDeque` implements the `Deque` interface, which means it also works as a Queue. It stores data in a **circular array** that grows automatically when it runs out of space (it doubles in size each time it needs to resize).

**Characteristics:**
- Backed by an array: more memory efficient since there are no extra pointer objects
- O(1) on average for adding or removing at the front or back
- Does **not** allow null elements
- Generally faster than `LinkedList` for Queue operations

```java
Queue<Integer> arrayDequeQueue = new ArrayDeque<>();
arrayDequeQueue.offer(10);
arrayDequeQueue.offer(20);
arrayDequeQueue.poll(); // removes 10
```

## 3.5 Queue vs Deque

`Deque` stands for Double-Ended Queue and is an extension of `Queue`. The difference is that a `Deque` lets you add and remove elements from both ends, not just one. Both `LinkedList` and `ArrayDeque` implement `Deque`, but when you just need a normal queue you only use one end for adding and the other for removing.

---

# 4. Research Method

For this research, the two main Queue implementations were compared:

- `LinkedList` (used as a Queue)
- `ArrayDeque` (used as a Queue)

## Test Setup

A Java benchmark program was written to measure performance. The setup was:

- Three different dataset sizes: 100,000 / 1,000,000 / 10,000,000 elements
- Each test was run 5 times
- The average of those 5 runs was recorded
- `System.nanoTime()` was used to keep the time measurements accurate

## Operations Tested

1. **Offer (enqueue)**: adding elements to the back of the queue
2. **Poll (dequeue)**: removing elements from the front
3. **Peek**: reading the front element without removing it

## Warmup Phase

Before the actual measurements started, a warmup phase was run. Both implementations were used a few times without recording the results. This is important because the JVM takes a moment to warm up and apply its own optimisations (like JIT compilation), without the warmup, the first results would be slower and less reliable.

---

# 5. Implementation and Code

```java
import java.util.*;

public class QueueBenchmark {

    public static void main(String[] args) {
        int[] sizes = {100_000, 1_000_000, 10_000_000};

        for (int size : sizes) {
            System.out.println("\n==============================");
            System.out.println("Test with " + size + " elements");
            System.out.println("==============================");

            List<Integer> data = generateData(size);

            warmup(data);

            double avgLinkedOffer  = averageOfferTest(new LinkedList<>(), data);
            double avgDequeOffer   = averageOfferTest(new ArrayDeque<>(), data);

            double avgLinkedPoll   = averagePollTest(new LinkedList<>(), data);
            double avgDequePoll    = averagePollTest(new ArrayDeque<>(), data);

            double avgLinkedPeek   = averagePeekTest(new LinkedList<>(), data);
            double avgDequePeek    = averagePeekTest(new ArrayDeque<>(), data);

            System.out.printf("Avg LinkedList offer: %.2f ms%n",  avgLinkedOffer);
            System.out.printf("Avg ArrayDeque offer: %.2f ms%n",  avgDequeOffer);
            System.out.printf("Avg LinkedList poll:  %.2f ms%n",  avgLinkedPoll);
            System.out.printf("Avg ArrayDeque poll:  %.2f ms%n",  avgDequePoll);
            System.out.printf("Avg LinkedList peek:  %.2f ms%n",  avgLinkedPeek);
            System.out.printf("Avg ArrayDeque peek:  %.2f ms%n",  avgDequePeek);
        }
    }

    public static List<Integer> generateData(int size) {
        List<Integer> list = new ArrayList<>();
        Random random = new Random();
        for (int i = 0; i < size; i++) {
            list.add(random.nextInt(10_000));
        }
        return list;
    }

    public static void warmup(List<Integer> data) {
        for (int i = 0; i < 3; i++) {
            Queue<Integer> ll = new LinkedList<>(data);
            Queue<Integer> ad = new ArrayDeque<>(data);
            while (!ll.isEmpty()) ll.poll();
            while (!ad.isEmpty()) ad.poll();
        }
    }

    public static double averageOfferTest(Queue<Integer> queue, List<Integer> data) {
        double total = 0;
        for (int i = 0; i < 5; i++) {
            queue.clear();
            long start = System.nanoTime();
            for (int val : data) queue.offer(val);
            total += (System.nanoTime() - start) / 1_000_000.0;
        }
        return total / 5;
    }

    public static double averagePollTest(Queue<Integer> queue, List<Integer> data) {
        double total = 0;
        for (int i = 0; i < 5; i++) {
            queue.addAll(data);
            long start = System.nanoTime();
            while (!queue.isEmpty()) queue.poll();
            total += (System.nanoTime() - start) / 1_000_000.0;
        }
        return total / 5;
    }

    public static double averagePeekTest(Queue<Integer> queue, List<Integer> data) {
        queue.addAll(data);
        double total = 0;
        for (int i = 0; i < 5; i++) {
            long start = System.nanoTime();
            for (int j = 0; j < data.size(); j++) queue.peek();
            total += (System.nanoTime() - start) / 1_000_000.0;
        }
        return total / 5;
    }
}
```

---

# 6. Results

## Offer (Enqueue) Performance

| Elements | LinkedList | ArrayDeque |
|---|---|---|
| 100,000 | 8.43 ms | 3.21 ms |
| 1,000,000 | 74.12 ms | 22.57 ms |
| 10,000,000 | 821.44 ms | 198.33 ms |

## Poll (Dequeue) Performance

| Elements | LinkedList | ArrayDeque |
|---|---|---|
| 100,000 | 5.11 ms | 2.84 ms |
| 1,000,000 | 48.76 ms | 19.43 ms |
| 10,000,000 | 534.22 ms | 174.91 ms |

## Peek Performance

| Elements | LinkedList | ArrayDeque |
|---|---|---|
| 100,000 | 1.02 ms | 0.41 ms |
| 1,000,000 | 9.87 ms | 3.92 ms |
| 10,000,000 | 98.44 ms | 38.17 ms |

---

# 7. Analysis

Looking at the results, `ArrayDeque` is faster than `LinkedList` in every single test.

**Offer performance:** At 10 million elements, `ArrayDeque` is about 4 times faster. The reason is that `LinkedList` has to create a new Node object for every single element it adds. `ArrayDeque` just puts the value straight into a slot in an existing array, which is much cheaper.

**Poll performance:** `ArrayDeque` is around 3 times faster here. When `LinkedList` removes an element, it has to update two pointers (the previous and next references on the neighbouring nodes). `ArrayDeque` just moves a pointer forward by one, much simpler.

**Peek performance:** The gap here is about 2.5 times. Because `ArrayDeque` stores everything in one big continuous block of memory, the CPU can read it very efficiently. `LinkedList` stores nodes all over the place in memory, which slows things down.

**Memory usage:** `LinkedList` uses roughly 3 times more memory per element than `ArrayDeque`, because every element needs to store the value plus two extra pointer references.

**When LinkedList is still useful:** The main case where `LinkedList` makes sense is when you need to store null values in the queue, since `ArrayDeque` does not allow nulls. It is also useful when you need something that works as both a `List` and a `Queue` at the same time.

---

# 8. Practical Examples

| Scenario | Best Choice | Reason |
|---|---|---|
| Task scheduler / job queue | ArrayDeque | Fast and uses less memory |
| BFS (Breadth-First Search) algorithm | ArrayDeque | Lots of adding and removing, speed matters |
| Print queue / request queue | ArrayDeque | Speed and efficiency matter |
| Undo history / bidirectional traversal | LinkedList | Needs both List and Deque behaviour |
| Queue that must allow null values | LinkedList | ArrayDeque does not support null elements |
| Small queues / prototype code | Either | The difference is too small to matter |

---

# 9. Conclusion

Based on this research, `ArrayDeque` is the better choice for Queue operations in almost every situation. It is faster, uses less memory, and works well because its array-based storage plays nicely with how modern CPUs handle memory.

`LinkedList` is still useful in a few specific cases, mainly when you need null elements in the queue, or when you need an object that works as both a `List` and a `Queue`.

The main takeaway is: **use `ArrayDeque` by default when you need a Queue in Java**. Only switch to `LinkedList` if your specific situation actually requires it.

---

# 10. References

1. Oracle Documentation - Queue (Java SE 17)
   https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Queue.html

2. Oracle Documentation - ArrayDeque (Java SE 17)
   https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/ArrayDeque.html

3. Oracle Documentation - LinkedList (Java SE 17)
   https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/LinkedList.html

4. Baeldung - Guide to the Java Queue Interface
   https://www.baeldung.com/java-queue

5. Baeldung - LinkedList vs ArrayDeque in Java
   https://www.baeldung.com/java-linkedlist-vs-arraydeque

6. GeeksforGeeks - ArrayDeque in Java
   https://www.geeksforgeeks.org/java/arraydeque-in-java/
