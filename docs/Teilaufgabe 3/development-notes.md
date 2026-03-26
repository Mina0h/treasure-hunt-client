# Development Notes and Technical Decisions

This document describes the key technical concepts, external references, and implementation decisions made during the development of this project.

---

## Network Handling

The client communicates with the server using a polling mechanism.  
To ensure stable communication, a minimum delay between consecutive requests was implemented.

### Key Points
- Implemented request timing control to avoid server overload
- Ensured a minimum interval (~0.4 seconds) between requests
- Integrated communication logic into the client architecture
- Used modern Java features such as `record` for data representation

### References
- https://codegym.cc/ko/groups/posts/ko.659.javaui-thread-sleep-mesodeu  
- https://colevelup.tistory.com/28  

---

## User Interface & MVC Design

The CLI-based user interface was structured following MVC principles introduced in the course.

### Key Points
- Separation between logic and presentation
- Clear responsibility distribution between components
- CLI used for visualizing game state and interactions

### References
- SE1 / SE2 course materials  

---

## Map Generation

To validate generated maps, BFS (Breadth-First Search) and flood-fill techniques were studied.  
The validation logic was implemented independently.

### Key Points
- Detection of isolated fields
- Ensuring connectivity constraints
- Validation of terrain distribution rules
- Implementation of notification mechanisms

### References
- https://velog.io/@jungedlin/FloodFill  
- https://eastc.tistory.com/entry/c-알고리즘-공부-9-BFS-넓이-우선-탐색  
- https://americanopeople.tistory.com/395  

---

## Pathfinding

Pathfinding strategies were implemented based on shortest-path algorithms.

### Key Points
- Studied A* and Dijkstra algorithms
- Implemented custom pathfinding logic adapted to terrain costs
- Dynamic path recalculation based on game state

### References
- https://codegym.cc/ko/groups/posts/ko.957.a-java--  
- https://newcodes.tistory.com/entry/A-알고리즘이-도대체-뭔데-with-java  
- https://youtu.be/Svuhp1mvV_k  
- https://velog.io/@jm450_/휴리스틱-A-알고리즘  

---

## Data Structures

Custom equality logic was implemented for coordinate handling.

### Key Points
- Overriding `equals()` and `hashCode()`
- Correct behavior in HashMap and HashSet
- Reliable coordinate comparison

### References
- https://stackoverflow.com/questions/2265503/why-do-i-need-to-override-the-equals-and-hashcode-methods-in-java  

---

## Game Strategy Logic

The decision-making logic was centralized in the `StrategyController`.

### Key Points
- Focus on move decision logic only
- Separation of responsibilities from other components
- Strategy switching based on game state

### Notes
- The structure was refined based on feedback during project evaluation

---

## Logging

Logging mechanisms were implemented to support debugging and monitoring.

### Key Points
- Use of logger instances
- Different logging levels for clarity

### References
- SE1 course materials  

---

## Error Handling

Exception handling was designed using structured exception hierarchies.

### Key Points
- Use of checked and unchecked exceptions
- Improved robustness of the system

### References
- SE1 lecture materials  

---

## Testing

Testing was performed using modern Java testing frameworks.

### Key Points
- Use of JUnit 5 for unit testing
- Use of Mockito for mocking dependencies
- Verification of method calls and behavior

### References
- https://www.baeldung.com/java-unit-test-private-methods  
- https://medium.com/@AlexanderObregon/how-to-test-private-methods-in-java-ec1872e81911  
- https://www.nextree.io/mockito/  
- https://www.digitalocean.com/community/tutorials/mockito-verify  

---
