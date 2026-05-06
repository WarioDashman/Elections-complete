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

**HashSet**: collections of elements where every element is unique. It uses a internal Hash table to store information, which provides constant-time  performance for operations, like add, remove and contains, because of hashing.

**Treeset**: A collection elements that can store unique elements in a sorted order.  It implements NavigableSet and is backed by a Red-Black tree, also known as a self-balancing binary search tree.

## Main- and Subquestions

In the event that we then use a Set interface we come up with this question:

## How do you make a responsible choice between HashSet and TreeSet in a concrete Java application when working with collections without duplicates?

And the subquestion im focussing on are these

### what are the requirements of choosing a collection type?

### How do HashSet and Treeset Perform in a simple benchmark?

### Based on what criteria can you make a desicion in a realistic scenario?
