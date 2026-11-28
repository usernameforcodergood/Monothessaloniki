# Monothessaloniki

A Monopoly-style board game themed around Thessaloniki, written in Java (Swing).

![Board](board_screenshot.png)

## Structure

- `src/Game.java` – entry point and UI
- `src/GameManager.java` – game flow, turns, quest cards
- `src/Board.java` – board rendering and special squares
- `src/Player.java`, `src/Dice.java` – players and dice
- `src/Square.java`, `src/PropertySquare.java`, `src/TaxSquare.java` – square types
- `src/MonothessalonikiTests.java` – tests (run as a Java application)
- `*.png` in the project root – board images (must stay in the working directory)

## Run

**Eclipse:** File → Import → General → Existing Projects into Workspace → select this folder → run `src/Game.java`.

**Command line** (from the project root):

```bash
javac -d bin src/*.java
java -cp bin Game
```

Tests:

```bash
java -cp bin MonothessalonikiTests
```
