# PG7 Tetris

A recreation of Tetris - made using JavaFx and IntelliJ IDEA.

## Requirements and running

Use JDK 25 and open `pom.xml` as a Maven project in IntelliJ IDEA.
Run `tetris.Main`, or run `mvn javafx:run` from the project root.
Run the tests with `mvn clean test`.

## Project structure

The source layout follows the model/view/controller organization of
[Tank Fight](https://github.com/LarryAtGU/tank-fight-java).

```text
src/main/java/tetris/
  Main.java                  Application entry point
  TetrisApplication.java     JavaFX startup and shared score repository
  model/                     Board, pieces, game rules, scores and settings
  controller/                GameController and player input adapters
  view/                      Screens, renderer and audio presentation
src/main/resources/          Images, audio and stylesheets
src/test/java/tetris/
  model/                     Game rules and score repository tests
  controller/                Gravity, movement and pause tests
```

`GameEngine` owns the game state and rules. `GameController` handles player
actions, gravity and pause timing. The JavaFX screens build the interface,
forward events to the controller and render the model. Player input adapters
depend on the controller rather than a screen. Model classes do not depend on
the view or controller; piece colours continue to use JavaFX's `Color` type.

Maven manages the JavaFX and JUnit dependencies. Resources use absolute classpath
paths so moving Java packages does not change image, audio or stylesheet loading.
Game settings and high scores are saved together in `~/.tetris/settings.json`.









<h2> Team </h2>

| Name | ID |
| :--- | :--- |
| Rista Botha | s5418874
Aspen Reinstadler | s5438182
Brighton Ribosa | s5432379
Jovana Savic | s5339879
Rana Toor | s5371045





