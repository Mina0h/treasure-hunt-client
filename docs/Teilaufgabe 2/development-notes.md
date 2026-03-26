# Development Notes and Technical Decisions

This document describes the technical decisions, external references, and implementation details used in this project.

---

## Network Handling

The client communicates with the server using a polling mechanism.  
To ensure stable communication and prevent server overload, a minimum interval between requests was implemented.

### Key Points
- Implemented request timing control using delay logic
- Ensured a minimum interval (~0.4 seconds) between server requests
- Adapted the logic to fit the client-server communication flow

### References
- https://codegym.cc/ko/groups/posts/ko.659.javaui-thread-sleep-mesodeu

---

## Map Generation

To validate the generated maps, concepts such as BFS (Breadth-First Search) and flood-fill were studied.  
The final validation logic was implemented independently.

### Key Points
- Detection of isolated fields
- Validation of map constraints
- Ensuring connectivity of the generated map

### References
- https://velog.io/@jungedlin/FloodFill  
- https://eastc.tistory.com/entry/c-알고리즘-공부-9-BFS-넓이-우선-탐색  

---

## Pathfinding (Dijkstra Algorithm)

For pathfinding, the Dijkstra algorithm was used to compute the shortest path between positions on the map.  
The implementation was developed independently and adapted to the terrain-based movement system.

### Key Points
- Custom shortest path calculation
- Terrain-based movement cost (e.g., grass vs. mountain)
- Avoidance of invalid tiles (e.g., water)
- Dynamic path recalculation based on game state

### References
- https://velog.io/@sin1768/다익스트라Dijkstra-알고리즘-With-Java  

---

## Data Structures

To correctly handle coordinate comparison in collections, custom implementations of `equals()` and `hashCode()` were used.

### Key Points
- Ensured correct behavior in HashMap and HashSet
- Prevented duplicate or incorrect coordinate handling
- Improved reliability of pathfinding and map processing

### References
- https://stackoverflow.com/questions/2265503/why-do-i-need-to-override-the-equals-and-hashcode-methods-in-java  

---

## Game Strategy Logic

The `StrategyController` was designed to focus exclusively on movement decision logic.  
Other responsibilities were separated to improve modularity and reduce coupling.

### Key Points
- Separation of concerns
- Strategy-based decision making (e.g., treasure search vs. fort search)
- Improved maintainability through modular design

### Notes
- The class design was refined based on feedback during project evaluation.

---

## Additional Notes

- The overall architecture follows object-oriented design principles such as:
  - Separation of concerns
  - Low coupling and high cohesion
- External resources were used to understand algorithms and concepts, but the final implementation was written independently.
