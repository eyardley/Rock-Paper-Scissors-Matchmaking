import React from 'react';

const Highscores = ({scores}) => {
    return (
        <div className="Highscore-wrapper">
          <div className="Highscore">
            {scores.map(score=>
                <div id={score.name}>
                  {score.name} : {score.wins}
                  <br/>
                </div>)}
          </div>
        </div>
    );
}

export default Highscores;