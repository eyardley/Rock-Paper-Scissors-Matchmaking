# Features/Description
General Description: Rock Paper Scissors game that allows players to match with others and save scores based on username.

User Name: Players enter a user name on the homepage before entering a game. User name must be unique (may implement number identifier based on ip address hashed). The user name is linked to a total number of wins.

High Score: List of players with the highest scores. Scores linked to usernames in database and are based on lifetime score. Scores bumped in or out of list to fit capacity. Handling of tied scores to be determined.

Queue: Players will wait in a queue to be matched to another player once they have selected the find game/ play button. Players will be matched based on a first come first serve basis. (Maybe implement score based matchmaking later)

Game Room: Once players are matched together they are put into a game room where they will play Rock Paper Scissors with each other. Player pick between the three choices of rock, paper or scissors. That choice once selected is sent to websocket and once both players have selected a choice the result is sent back. The room score is updated and both players have a choice between staying to play another game or returning to the lobby.

# Tasks

Elliot Yardley - Front End State Logic, Emotes

Aashin Shazar - Database, Broadcast

Aaron Jacobson - Back End Game Logic

Luke Chang-Knezevich - UI Design, Axios Requests

Chen Hu - Database

# Markups

## Game Lobby
![Image of Game Lobby](https://github.com/sfsu-csc-413-fall19/final-project-powerpuff-freight-trains/blob/master/markups/lobby.PNG)

## Waiting Screen
![Image of Waiting Screen](https://github.com/sfsu-csc-413-fall19/final-project-powerpuff-freight-trains/blob/master/markups/waiting.PNG)

## Game State 1
![Image of Game State 1](https://github.com/sfsu-csc-413-fall19/final-project-powerpuff-freight-trains/blob/master/markups/game_state_1.PNG)

## Game State 2
![Image of Game State 2](https://github.com/sfsu-csc-413-fall19/final-project-powerpuff-freight-trains/blob/master/markups/game_state_2.PNG)

## Game State 3
![Image of Game State 3](https://github.com/sfsu-csc-413-fall19/final-project-powerpuff-freight-trains/blob/master/markups/game_state_3.PNG)

## Game State 4
![Image of Game State 4](https://github.com/sfsu-csc-413-fall19/final-project-powerpuff-freight-trains/blob/master/markups/game_state_4.PNG)

