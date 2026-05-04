# How do you make a responsible choice between HashSet and TreeSet in a concrete Java application when working with collections without duplicates?

With all the facts discovered and seeing usage of each class, i think the answer to all this, might be simpeler that what you may think.


First of all: In many use cases, you might use HashSet since it's faster than it;s counterpart TreeSet. But that does not mean it has no use of something.

because of the way each class is build and how beneficial each one can be in some scenario's, it's important that you first know these 3 requirements:

1. Does your data structure need to be ordered?
2. Does performance and memory usage not matter for this application?
3. does uniqueness of elements need to be guaranteed?
4. Do I need extra sorted operations, such as getting the smallest/largest element or all elements in a certain range?

Depending on what your answers are for your application, you decide then if HashSet or TreeSet is the best option.
