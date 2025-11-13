# MST Updater (Java, Maven)

This project builds a Minimum Spanning Tree (MST) using Kruskal’s algorithm, removes one MST edge, identifies the resulting connected components, and finds the minimum-weight replacement edge that reconnects the components while keeping the structure an MST.

## Features

* Build MST using Kruskal’s algorithm and Union-Find
* Remove any selected edge from the MST
* Detect the two components created after edge removal
* Find the minimum-weight edge that reconnects the components (cut property)
* Print full details: MST edges, removed edge, components, replacement edge, updated MST, total weight

## Requirements

* Java 17 or newer
* Maven 3.9 or newer

## Build and Run

### 1. Build the project

Navigate to the directory containing `pom.xml` and run:

```bash
mvn -q -DskipTests package
```

This produces the executable JAR:

```
target/mst-updater-1.0-jar-with-dependencies.jar
```

### 2. Run the program

```bash
java -jar target/mst-updater-1.0-jar-with-dependencies.jar <graph-file> [edgeIndexToRemove]
```

If `edgeIndexToRemove` is omitted, the program removes the first MST edge by default.

Example:

```bash
java -jar target/mst-updater-1.0-jar-with-dependencies.jar src/main/resources/sample.txt 1
```

## Input Format

First line:

```
n m
```

Where
`n` — number of vertices
`m` — number of edges

Next `m` lines:

```
u v w
```

Where
`u`, `v` — vertex indices (1-based)
`w` — edge weight

## Example Input (`sample.txt`)

```
6 9
1 2 3
1 3 1
2 3 3
2 4 1
3 5 5
4 5 6
4 6 4
5 6 2
3 4 2
```

## Example Output

```
MST edges (index: edge):
 1: (1 -- 3, w=1)
 2: (2 -- 4, w=1)
 3: (5 -- 6, w=2)
 4: (3 -- 4, w=2)
 5: (4 -- 6, w=4)
Total weight: 10

Removing edge: (1 -- 3, w=1)
Component A: [1]
Component B: [2, 3, 4, 5, 6]

Replacement edge chosen: (1 -- 2, w=3)

New MST edges:
  (2 -- 4, w=1)
  (5 -- 6, w=2)
  (3 -- 4, w=2)
  (4 -- 6, w=4)
  (1 -- 2, w=3)
New total weight: 12
```

## Algorithm Overview

1. **MST Construction**
   Kruskal’s algorithm sorts edges by weight and adds them to the tree using Union-Find to avoid cycles.

2. **Edge Removal and Components**
   Removing a single MST edge always splits the tree into two connected components.

3. **Finding the Replacement Edge**
   The program scans all edges of the original graph and selects the minimum-weight edge that connects the two components. By the cut property, this edge is guaranteed to produce a valid new MST.

## Notes

* The program assumes the graph is undirected.
* If the input graph is disconnected, MST construction will fail.
* If several edges have the same minimal weight across the cut, any of them is acceptable.
