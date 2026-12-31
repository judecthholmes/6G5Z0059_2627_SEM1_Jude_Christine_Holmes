# 6G5Z0059 board game coursework

Console version of the board game from the assessment brief. It is a Maven and Spring Boot project
using Java 25.

## how to run

- You need Java 25.
- Start the game: `./mvnw spring-boot:run`
- Run the tests: `./mvnw test`
- You can also open the project in IntelliJ and run `GameApplication`.

At the moment the game plays the two worked examples from the brief. It uses a fixed list of dice
rolls so the output can be checked against the examples in appendix a.

## package layout

- `uk.ac.mmu.game.application` - spring configuration
- `uk.ac.mmu.game.domain.board` - board, positions and paths
- `uk.ac.mmu.game.domain.player` - players and colours
- `uk.ac.mmu.game.domain.dice` - dice shaker interface and implementations
- `uk.ac.mmu.game.domain.rules` - end, hit and turn order rules
- `uk.ac.mmu.game.domain.game` - game class and turn outcome
- `uk.ac.mmu.game.usecase.playgame` - play game use case
- `uk.ac.mmu.game.infrastructure.driving.console` - console runner and output

The infrastructure depends on the usecase and the usecase depends on the domain. The domain does
not depend on anything else.

## done so far

- basic game on a 5x5 board with two players and two dice
- paths work for any board size
- overshoot end rule, hits ignored, no wormholes
- fixed dice for testing and random dice for normal play
- unit tests for the examples and the board paths

## todo

- exact end rule, hit rule and teleport rule
- 6x6 board with 4 players
- single die variation
- game states with the state pattern
- save and replay games
- console menu for choosing a saved game
