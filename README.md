# Team Gossips game

A [libGDX](https://libgdx.com/) project generated with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff).


## Gameplay description

Currently, the server is configured to run only one game instance at a time, with a maximum capacity of two players. It is supposed to be a Fireboy Watergirl type puzzle game with monster fights at the end of the puzzle but it is far away from that right now. Currently you can shoot at each other or a monster in our custom made worlds in TiledMap.

- On the title screen, press "Start" to begin a new game or "Exit" to close the application.
- Wait for the second player to join—the game will begin automatically.
- Both players can move using the WASD keys and shoot bullets using the arrow keys.
- Theres a monster both players can shoot at currently
- Each bullet hit decreases the opponent’s lives by 1. The game ends when one player’s lives reach 0 or the monster dies from several hits.
- Monster moves and if it gets to a player then it damages the player by 1 and teleports to a random location in the world.
- If the monster is shot then he moves to a random location in the screen.
- Once the game is over, you have to close the game and start again to play it.

## How to run

1. Clone the project with either SSH or HTTPS.
2. Run Gradle->iti0301-2025-team-gossip->Tasks->build->build to build the project.
3. Open the project in an IDE, preferably IntelliJ. While it's possible to run the game from the command line, running multiple clients simultaneously can be tricky. Recommended to sync gradle and check if you are missing any dependencies before starting.
4. Launch the server by running `ServerLauncher.java` from the `server/src/main/java/ee/taltech/examplegame/server/ServerLauncher.java` package.
5. Launch two clients by running `Lwjgl3Launcher.java` from the `lwjgl3/src/main/java/ee/taltech/examplegame/lwjgl3/Lwjgl3Launcher.java` package.
   - It’s recommended to start the clients by pressing the green triangle at the top of the screen in IntelliJ.
   - To avoid issues when running multiple clients, select "Current file" in the Run Configuration settings.
6. Start playing!

!!! Kui on soov mängida läbi serveri siis tuleks vahetada `shared/src/main/java/constant/Constants.java` files serverIP "localhost"'i pealt 193.40.255.33 peale ja runnida lihtsalt 2 klient launcherit.


## Creators of the game:

Markus

Sander

Getter

## Technologies used:

-Java

-LibGDX

-Kryonet

-Gradle

-Lombok

## Features

- Multiplayer - can be played with up to 2 people
- Game menu - Start and exit button with lobby screen
- Shooting - you can shoot up, down, left and right
- Jumping and movement functionality
- AI enemy - enemy chases you and kills you if he hits you

## Platforms / main modules

- `core`: Main module with the application logic shared by all platforms. Contains mainly client-side logic.
- `lwjgl3`: Primary desktop platform using LWJGL3; was called 'desktop' in older docs. For running client side of the game.
- `server`: A separate application without access to the `core` module.
- `shared`: A common module shared by `core` (client) and `server` platforms. Contains shared constants, messages, etc.
