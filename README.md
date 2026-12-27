# Smart City Navigation System

A Java application with a graphical map and a console interface for the Data Structures individual term project. The city is synthetic and roads are directed. Distances are in kilometres.

## Open the navigation window
Open **Smart City Navigation** from the Desktop shortcut, or run **Smart City Navigation.jar** with Java 17 or later. To rebuild from source, double-click **OPEN NAVIGATION.bat** with a Java JDK installed.

Choose From and To, then select Compare routes. Teal shows the shortest-distance route and dashed orange shows the fewest-road route. Click two map nodes to select endpoints. Add road and Remove road use the selected endpoints. Changes last for the current session.

## Quick start
Run `./run.ps1` in PowerShell from this directory. Run `./test.ps1` for tests and timings.

## Requirements
Java 17 or later and the official Princeton algs4 library. Place algs4.jar in lib/. Obtain it from https://algs4.cs.princeton.edu/code/algs4.jar

## Run (PowerShell)
From the project directory:
```powershell
New-Item -ItemType Directory -Force out
javac --release 17 -encoding UTF-8 -cp lib/algs4.jar -d out src/city/*.java
java -cp "out;lib/algs4.jar" city.Main
java -cp "out;lib/algs4.jar" city.Tests
java -cp "out;lib/algs4.jar" city.Benchmark
java -cp "out;lib/algs4.jar" city.Generator data/generated.csv 100
java -cp "out;lib/algs4.jar" city.Generator data/city.csv
```
Both interfaces load data/city.csv by default. An alternative file can be passed as the first argument. Enter location names exactly as displayed. Changes last for the current session.

## Data format
L,name defines a location. R,from,to,km defines a directed road. Locations must precede roads. Names cannot contain commas or |. Positive finite weights are required. Lines starting with # are comments.

## Design
CityViewer provides the graphical map and controls. CityMap owns names and roads and rebuilds an algs4 graph for each query. Routes implements Dijkstra relaxation using IndexMinPQ. Tests also check the result against the library DijkstraSP. BFS uses algs4 BreadthFirstDirectedPaths on an unweighted projection. Tests cover normal and invalid inputs. Generator creates larger synthetic maps for Benchmark.

## Demonstration
Choose Compare, enter Central Station and University. Then list roads, add or remove a road, and compare again. BFS minimizes segments, while Dijkstra minimizes distance.

## Repository
GitHub repository: https://github.com/atakanarik1/Smart-City-Navigation-System

## Sources
Princeton Algorithms, 4th Edition, https://algs4.cs.princeton.edu/
All city data is synthetic. Review and understand every class before presenting. Follow your course's rules on acknowledging AI assistance.


## Assistance and review
The implementation, report and slides were prepared with AI assistance. Review the code, reproduce the tests, and follow your course requirements for acknowledging assistance.
