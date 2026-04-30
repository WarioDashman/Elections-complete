## what are the requirements of choosing a collection type?

When it comes to find the right collection type is to find what are your demands or wishes for your application. Important requirements are for example:

* performance (many inserts? many lookups?)
* the need for sorting or not
* whether duplicates are allowed or not
* memory usage
* readability and clarity of the code

First you need to find out what it must do. If for example you want to build a algorithm to know if a certain name exist with the list interface, then you use the method contains(), which can be slower when it has to deal with a lot of Data. But you have no need to sort it since you only need to check if it exist. Memorywise it's fine, but certainly not better than a set, and as we have discovered, a list allows duplicates, where a Set doesn't.

In contrast, if we use the same example but with a hashset, the performance compared to list is much better, cause of the faster search speeds per search commando. Sorting is not necesarry, since sorting is not important. And the memory usage  might be a little overboard for hashing, but it mostly acceptable. And Lastly since you make use of a set interface, you know that you're dealing with unique elements. In the end, when comparing their difference between List and HashSet, the latter would then be the logical choice.

Another example could be A database with unique animal species, with a row where you can find the specific country where the animal lives. If you would use hashset, it needs a lot of inserts(add) with a few of iterations, which make hashset quite fast. But with TreeSet, it performs a little slower, but it always will sort the results. Speaking of sorting, with Hashset, there's no need for it since it always shows it in a unpridictable order, while TreeSet does it in alphabetical order. When you compare their memory usage, you'll see that hashset is more compact than treeSet, since the latter makes use of the tree structure. And readability should also be clear, since hash makes sure that you know that you want unique cities, but with tree, you see instantly, that it's unique and sorted.

Depending what you think is important, you then choose either

* Hashset, because you value unique elements and high performance without sorting
* TreeSet, when you want unique elements and that the set is sorted.
