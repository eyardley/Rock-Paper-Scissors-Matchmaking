import React from 'react';
import axios from 'axios';
import './App.css';
import MatchMakingScreen from './MatchMakingScreen';
import LoginScreen from './LoginScreen';
import GameScreen from './GameScreen';
import use, {useState,useEffect} from "react";

function App() {


  const [userName, setUserName] = React.useState(''); // creates state variable, retuns tuple
  const [opUserName, setOpUserName] = React.useState('Opponent');
  
  const [activePlayers, setActivePlayers] = React.useState(0);

  const [wins, setWins] = React.useState(0);
  const [opWins, setOpWins] = React.useState(0);

  // Possible values: Login | Loading | Playing
  const [screenState, setScreenState] = React.useState('Login');

  // Possible values: None | Rock | Paper | Scissors
  const [hasThrown, setHasThrown] = React.useState('None');

  const [opHasThrown, setOpHasThrown] = React.useState(false);

  // Possible values: None | Win | Loss | Tie
  const [matchResults, setMatchResults] = React.useState('None');
  const [resultMessage, setResultMessage] = React.useState('');

  // Possible Values: NA | True | False
  const [oppRematch, setOppRematch] = React.useState('NA');
  const [userRematch, setUserRematch] = React.useState(false);

  // Login error message to display
  const [loginError, setloginError] = React.useState('');

  const[emotes, setEmotes] = React.useState([]);
  
  const ws = React.useRef(new WebSocket(`ws://${window.location.host}/ws`));
  //const ws = React.useRef(new WebSocket('ws://localhost:42069/ws'));

  // TODO: add http for high scores
  const [scores, setScores] = React.useState([]);

  const getTop = () => {;
    axios.get('/getTop')
      .then((res) => {
        setScores(res.data.res)
      })
      .catch(console.log)
  };

  const getUserWins = (userName) => {
    axios.get(`/getUser?userName=${userName}`)
      .then((res) => {
        setWins(res.data.wins);
      })
      .catch(console.log)
  };

  const getOppData = (userName) => {
    axios.get(`/getUser?userName=${userName}`)
      .then((res) => {
        setOpUserName(res.data.name);
        setOpWins(res.data.wins);
      })
      .catch(console.log)
  };

  // TODO: Http Request for userDto, given opp's userName

  ws.current.onopen = () => {
    console.log('connection open!')
    
  };

  ws.current.onclose = () => {
    resetGameState();
    setloginError('Lost connection to server.');
    setScreenState('Login');
    console.log('connection closed');
  };

  ws.current.onerror = () => {
    resetGameState();
    setloginError('Something went wrong.');
    setScreenState('Login');
    console.log('ws error');
  };

  // Message Types Received: LoginSuccess | LoginFailure | OppHasThrown | WaitingOnOpp | Throw | Error | MatchFound
  // Message Types Sent: Login | Throw | PlayAgain | Leave | Error
  ws.current.onmessage = (message) => {

    try {
      console.log(message);
      const messageObj = JSON.parse(message.data);

      switch(messageObj.type) {
        case 'NewUser':
          // update active player count
          setActivePlayers(messageObj.data);
          break;

        case 'NewTop5':
          if(screenState === 'Login') {
            getTop();
          }  
          break;
        
        case 'LoginSuccessful':
          getUserWins(userName);
          setScreenState('Loading');
          break;

        case 'LoginFailure':
          // Display error message
          setloginError(messageObj.data);
          break;

        case 'MatchFound':
          // Set up match
          // clear any old emotes
          getOppData(messageObj.data);
          setEmotes([]);
          setScreenState('Playing');
          break;

        case 'OppHasThrown':
          // case when the op has thrown and the user has not
          setOpHasThrown(true);
          break;

        case 'WaitingOnOpp':
          // case when user has thrown but op has not
          // TODO: do we need this?
          break;

        case 'Emote':
          // Display the emote sent by the op
          setEmotes([messageObj.data,  ...emotes]);
          break;
  
        case 'MatchFinished':
          processResult(messageObj.data);
          break;

        case 'OppRematch':
          // Reset the game state if the user has also selected a rematch
          setOppRematch('True');
          break;

        case 'RematchFound':
            resetGameState();
            break;

        case 'OppLeft':
          setOppRematch('False');  
          if(userRematch) {
            // Put user back in the queue
            resetGameState();
            setScreenState('Loading');
            newMatch();
          }
          if(matchResults === 'None') {
            setMatchResults('Tie');
          }
          break;

        default:
          // TODO: send error message
      }
    }
    catch (error) {
      console.log(error);
    }

    // TODO: Remove once proper backend is implemented
    if (message.data === 'Login Successful') {
      setScreenState('Playing');
    }
  };

  const processResult = (result) => {
    // Set the message based on the result and what the user selected
    if (result === 'Win') {
      if (hasThrown === 'Rock') {
        setResultMessage("You Win! Rock Breaks Scissors!");
      }
      else if (hasThrown === 'Paper') {
        setResultMessage("You Win! Paper Covers Rock!");
      }
      else {
        setResultMessage("You Win! Scissors Cuts Paper!");
      }
    }
    else if (result === 'Loss') {
      if (hasThrown === 'Rock') {
        setResultMessage("You Lose. Paper Covers Rock!");
      }
      else if (hasThrown === 'Paper') {
        setResultMessage("You Lose. Scissors Cuts Paper!");
      }
      else {
        setResultMessage("You Lose. Rock Breaks Scissors!");
      }
    }
    else {
      setResultMessage("It's a Tie!")
    }

    // Update wins and display the result
    updateWins(result);
    setMatchResults(result);
  };

  const resetGameState = () => {
    setHasThrown('None');
    setOpHasThrown(false);
    setMatchResults('None');
    setResultMessage('');
    setUserRematch(false);
    setOppRematch('NA');
  };

  const updateWins = (result) => {
    if (result === 'Win') {
      setWins(wins + 1);
    }
    else if (result === 'Loss') {
      setOpWins(opWins + 1);
    }
  };

  const login = () => {
    const message = {
      type: 'Login',
      data: userName,
    };
    // Clear any error messages
    setloginError('');
    ws.current.send(JSON.stringify(message));
  };

  const throws = (data) => {
    const message = {
      type: 'Throw',
      data: data,
    };
    setHasThrown(data);
    ws.current.send(JSON.stringify(message));
  };

  const emote = (data) => {
    const message = {
      type: 'Emote',
      data: data,
    };

    ws.current.send(JSON.stringify(message));
  }
  
  const rematch = () => {
    const message = {
      type: 'Rematch',
      data: '',
    };
    setUserRematch(true);
    ws.current.send(JSON.stringify(message));
  };

  const logout = () => {
    const message = {
      type: 'Logout',
      data: '',
    };
    resetGameState();
    getTop();
    setScreenState('Login');
    ws.current.send(JSON.stringify(message));
  };

  const newMatch = () => {
    const message = {
      type: 'NewMatch',
      data: '',
    };
    resetGameState();
    setScreenState('Loading');
    ws.current.send(JSON.stringify(message));
  };

  // State object that is passed to each screen component
  const stateObj = {
    scores: scores,
    activePlayers : activePlayers,
    setActivePlayers : setActivePlayers,
    userName : userName,
    setUserName : setUserName,
    opUserName : opUserName,
    setOpUserName : setOpUserName,
    wins : wins,
    setWins : setWins,
    opWins : opWins,
    setOpWins: setOpWins,
    matchResults : matchResults,
    setMatchResults : setMatchResults,
    resultMessage : resultMessage,
    setResultMessage: setResultMessage,
    screenState : screenState,
    setScreenState : setScreenState,
    loginError : loginError,
    setloginError : setloginError,
    hasThrown : hasThrown,
    setHasThrown : setHasThrown,
    opHasThrown : opHasThrown,
    setOpHasThrown : setOpHasThrown,
    emote : emote,
    emotes : emotes,
    login : login,
    throws : throws,
    rematch : rematch,
    logout : logout,
    newMatch : newMatch,
    oppRematch : oppRematch,
    setOppRematch : setOppRematch,
    userRematch : userRematch,
    setUserRematch : setUserRematch
  }

  // Display the screen based on the state
  useEffect(getTop,[]);

  switch (screenState) {
    case 'Playing':
      return GameScreen(stateObj);

    case 'Loading':
      return MatchMakingScreen(stateObj);

    default:
      return LoginScreen(stateObj);
  }
}

export default App;
