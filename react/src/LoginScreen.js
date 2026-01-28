import React from 'react';
import Highscores from './HighScores';

const LoginScreen = (stateObj) => {
    return (
        <div className="App">
          <header className="App-header">
            <div>
              <h1>Rock, Paper, Scissors</h1>
            </div>
            <div>
              Active Players: {stateObj.activePlayers}
            </div>
            {stateObj.loginError !== '' && (
              <div className='Error-Message'>
                {stateObj.loginError}
              </div>
            )}
            <input className="username" value={stateObj.userName} onChange={e => stateObj.setUserName(e.target.value)} placeholder="Enter your username" />
            <div><br /></div>
            <button className="loginbutton" onClick={stateObj.login}>Play</button>
            <div><br/></div>
            <Highscores scores={stateObj.scores}/>
          </header>
        </div>
      );
};

export default LoginScreen;