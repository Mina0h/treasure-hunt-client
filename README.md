# Treasure Hunt Game Client

This repository contains a university project developed as part of the Software Engineering I course at the University of Vienna during the Summer Semester 2025.

The goal of this project was to implement a Java client for a treasure hunt strategy game.  
The server and the communication protocol were provided as part of the course environment, so the main focus of my work was on the client side.

---

## Project Overview

In this project, I implemented a client that can:

- generate and validate half maps
- communicate with the game server
- reconstruct the full map from server data
- track and process the current game state
- make decisions based on the game situation
- visualize the game using a CLI interface

The client is designed to play autonomously using a simple strategy.

---

## My Contributions

My work mainly focused on:

- designing the client architecture
- implementing map handling and validation
- developing pathfinding logic (Dijkstra-based)
- handling server communication (polling)
- implementing game state processing
- building a CLI visualization of the game

---

## Technologies Used

- Java
- Object-Oriented Programming (OOP)
- Dijkstra Algorithm
- Client-Server Communication
- JUnit & Mockito (for testing)

---

## Project Structure

``` 
treasure-hunt-client/
├── README.md
├── docs/
├── src/
├── build/
```
- `src/` – main source code  
- `docs/` – documentation (requirements, architecture, development notes)  
- `build/` – executable jar file  

---

## How to Run

1. Build the project  
2. Run the client:

```
java -jar build/client.jar
```
---

## Notes

This project was developed as part of a university course.  
The server and communication protocol were provided, and the focus was on implementing the client logic.

The implementation is not perfect, but it reflects my understanding of software design, algorithms, and system interaction at that time.
