# Hashset vs TreeSet: the better use for sorting

## Introduction

In cases when you're creating or saving data, it's always important to find out that everyting has been saved in the correct way. That is to make sure that the data stays intact when something terible happens, suchas a natural disaster.

But the issue with some of the interfaces in the Java Collection framework, is that not all interfaces work the same way as the other one. THe list interface for example is very flexible for multiple use cases, since duplpicates in that interface arer aloud. You can also be assured that the order you gave them will b preserved and shown when you run the application. But with Set it's not the case depending on what for set interface your're using.

So in a case of a project where you want to use the set interface and preserve the order of the list you given them, we firs have to know waht Set actually is, what it does and what the sub versions are and what they do

## Set

The set interface is part of the Java collection frame work. This one is mostly used for storing a collection of unique elements.

As an interface, Set does not allow duplicates and does not preserve the order of elements, with some expemptions of using a different kind of Set.

### Implementation

Classes that implement the Set class are HashSet and TreeSet. There is also another Set class, called LinkedHashSet, but this will be not so intensively mentioned in this research.

## Function of Hash/TreeSet

Now taht we know what the classes are, it is then good to find out what those classes do and what the differences are of each other

**HashSet**: collections of elements where every element is unique. It uses a internal Hash table to store information, which provides constant-time  performance for operations, like add, remove and contains, because of hashing. It also can contain at most one null value.

**Treeset**: A collection elements that can store unique elements in a sorted order.  It implements NavigableSet and is backed by a Red-Black tree, also known as a self-balancing binary search tree.

## Main- and Subquestions

In the event that we then use a Set interface we come up with this question:

#### **How do you make a responsible choice between HashSet and TreeSet in a concrete Java application when working with collections without duplicates?**

And the subquestion im focussing on are these:

* what are the requirements of choosing a collection type?
* How do HashSet and Treeset Perform in a simple benchmark?
* Based on what criteria can you make a desicion in a realistic scenario?

## What are the requirements of choosing a collection type?

When it comes to find the right collection type is to find what are your demands or wishes for your application. Important requirements are for example:

* performance (many inserts? many lookups?)
* the need for sorting or not
* whether duplicates are allowed or not
* memory usage
* readability and clarity of the code

First you need to find out what it must do. If for example you want to build a algorithm to know if a certain name exist with the list interface, then you use the method contains(), which can be slower when it has to deal with a lot of Data. But you have no need to sort it since you only need to check if it exist. Memorywise it's fine, but certainly not better than a set, and as we have discovered, a list allows duplicates, where a Set doesn't.

In contrast, if we use the same example but with a hashset, the performance compared to list is much better, cause of the faster search speeds per search commando. Sorting is not necesarry, since sorting is not important. And the memory usage  might be a little overboard for hashing, but it mostly acceptable. And Lastly since you make use of a set interface, you know that you're dealing with unique elements. In the end, when comparing their difference between List and HashSet, the latter would then be the logical choice.

Another example could be A database with unique animal species, with a row where you can find the specific country where the animal lives. If you would use hashset, it needs a lot of inserts(add) with a few of iterations, which make hashset quite fast. But with TreeSet, it performs a little slower, but it always will sort the results. Speaking of sorting, with Hashset, there's no need for it since it always shows it in a unpridictable order, while TreeSet does it in alphabetical order. When you compare their memory usage, you'll see that hashset is more compact than treeSet, since the latter makes use of the tree structure. And readability should also be clear, since hash makes sure that you know that you want unique cities, but with tree, you see instantly, that it's unique and sorted.
