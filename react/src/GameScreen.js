import React from 'react';

// TODO: Implement Game Screen
// Added some buttons
// Response from the server is returned via the console atm
const GameScreen = (stateObj) => {
  return (
    <div className="App">
      <header className="App-header">

        <div className="user-stats">
          {stateObj.opUserName} - Wins: {stateObj.opWins}
        </div>

        <div className='user-move'>
          {stateObj.opHasThrown ?(
            <div>
            {stateObj.opUserName} has thrown.
            <br/>
            <img src="check.gif"width="300px"height="auto"/>
          </div>
          ) : (
            <div>
            Waiting for {stateObj.opUserName} to throw.
            <br/>
            <img src="Question.gif"width="100px"height="auto"/>
          </div>
          )}
        </div>

        <div><br/></div>

        {stateObj.matchResults !== 'None' && (
          <div>
            <div>
              {stateObj.resultMessage}
            </div>
            {stateObj.oppRematch === 'True' && (
              <div>
                {stateObj.opUserName} has requested a rematch.
              </div>
            )}
            {stateObj.oppRematch === 'False' && (
              <div>
                {stateObj.opUserName} has left the match.
              </div>
            )}
            {stateObj.userRematch && (
              <div>
                You have requested a rematch.
              </div>
            )}
            <button className="rematchbutton" disabled={stateObj.userRematch || stateObj.oppRematch === 'False'} onClick={stateObj.rematch}>Rematch</button>
            <button className="rematchbutton" disabled={stateObj.userRematch && stateObj.oppRematch !== 'False'} onClick={stateObj.newMatch}>New Match</button>
            <button className="rematchbutton" disabled={stateObj.userRematch && stateObj.oppRematch !== 'False'} onClick={stateObj.logout}>Logout</button>
            <div><br/></div>
          </div>
        )}
        
        <div className="user-stats">
          {stateObj.userName} - Wins: {stateObj.wins}
        </div>

        <div className='user-move'>
          {stateObj.hasThrown === 'None' ? (
              <div>
                Select what you would like to throw.
              <br/>
              <img src="Question.gif"width="100px"height="auto"/>
              </div>
            ) : (
              <div>
                You have selected to throw {stateObj.hasThrown}.
                <br/>
                <img src="check.gif"width="300px"height="auto"/>
              </div>
          )}
        </div>

        <div>
          <button className="gamebutton" disabled={stateObj.hasThrown !== 'None'} onClick={() => stateObj.throws('Rock')}>R</button>
          <button className="gamebutton" disabled={stateObj.hasThrown !== 'None'} onClick={() => stateObj.throws('Paper')}>P</button>
          <button className="gamebutton" disabled={stateObj.hasThrown !== 'None'} onClick={() => stateObj.throws('Scissors')}>S</button>
        </div>

        <h3>Message Log:</h3>
        <div className='emotes-wrapper'>
          <div className='emote-log'>
            {stateObj.emotes.map(emote =>
              <div> 
                {emote}
                <br />
              </div>
            )}
          </div>
        </div>

        <div>
          <button className="emotebutton" onClick={() => stateObj.emote('Hello!')}>Hello!</button>
          <button className="emotebutton" onClick={() => stateObj.emote('Nice!')}>Nice!</button>
          <button className="emotebutton" onClick={() => stateObj.emote('Your Move.')}>Your Move.</button>
          <button className="emotebutton" onClick={() => stateObj.emote('Good Game!')}>Good Game!</button>
        </div>

      </header>
    </div>
  );
};

export default GameScreen;