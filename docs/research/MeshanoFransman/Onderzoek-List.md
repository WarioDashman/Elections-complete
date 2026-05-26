\(O(1)\) and \(O(n)\) are terms from Big O notation used to describe the efficiency of a computer algorithm. Specifically, they measure how the execution time or memory usage of a program changes as the size of the input data (\(n\)) grows

## What is an ArrayList?

An ArrayList uses a dynamic array. This means it’s essentially a resizable array that can grow or shrink as needed. It stores elements next to each other in memory which makes it a contiguous memory, which also makes accessing data very fast. It has fast acces using indexes due to array indexing O(1). Since elements are stored in contiguous memory locations, accessing any element by its index is fast and efficient — this happens in constant time. All the elements are stored in a single block

Characteristics of an ArrayList
- Dynamic array
- Resizable
- Fast random acces O(1)
- Contiguous memory locations
- Single block memory

## What is a LinkedList?

A LinkedList uses a doubly linked list. Each element is stored in a node, and each node contains a reference to both the next and the previous element in the list. This allows easier insertion and removal of elements. It has higher memory usage because of node objects storing element references.

Characteristics of a LinkedList
- Doubly linked list
- Node
- Reference next and previous elements (Easier insertion/removal)(O(1))
- Higher memory usage

## What are the similarities between an ArrayList and a LinkedList?

Both ArrayList and LinkedList:

Both the ArrayList and the LinkedList implement the interface List. They both allow null and duplicate elements. They also both maintain inserttion order. So for example it doesn't filter an element on alphabetical order or time. 

- Implementation of Interface List
- Null elements
- Duplicate elements
- Maintain insertion order


## What are the differences between an ArrayList and a LinkedList?

The Lists also have differences. They both have a different data structure. The arraylist uses a dynamic array and the linked list a doubly linked list. They both have different acces speed to elements. The arraylist is faster in accessing a random element than the linked list, on the other hand the linked list is faster in inserting and deleting a element. Lastly the arraylist has the upper hand in memory usage because it uses less memory than the linked list.

Feature	- ArrayList	| LinkedList
Data Structure - Dynamic Array | Doubly Linked Nodes
Access Speed - Fast	| Slower
Insert/Delete in Middle - Slower | Faster
Memory Usage - Less memory | More memory
Best Use - Reading/accessing data often	| Adding/removing data often

## Which one is better?

There is no single “best” option. It depends on what your program needs. If you want fast acces to data, or want to read elements or use indexes often you are better off using an ArrayList.

If you frequently are going to insert or remove elements or modify the list and don't really care about the speed of accessing elements you are better of using a LinkedList.

Choose ArrayList when:
- You need fast access to data
- You mostly read elements
- You use indexes often

Choose LinkedList when:
- You frequently insert or remove elements
- You modify the list often
- Access speed is less important