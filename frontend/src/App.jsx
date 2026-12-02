import { useEffect, useState } from 'react';
import LeaderboardModal from './LeaderboardModal';

const puzzles = [
  { category: 'THING', answer: 'COMPUTER MOUSE' },
  { category: 'FOOD', answer: 'CHOCOLATE CAKE' },
  { category: 'PLACE', answer: 'PHILADELPHIA' },
  { category: 'ANIMAL', answer: 'GOLDEN RETRIEVER' },
  { category: 'THING', answer: 'VIDEO GAME' },
  { category: 'PHRASE', answer: 'LIVE LAUGH LOVE' },
];

const wheelSegments = [100, 200, 300, 400, 500, 600, 700, 800, 900, 1000, 'BANKRUPT', 'LOSE A TURN'];
const vowels = 'AEIOU';

function App() {
  const [puzzle, setPuzzle] = useState(() => puzzles[Math.floor(Math.random() * puzzles.length)]);
  const [guessedLetters, setGuessedLetters] = useState([]);
  const [roundEarnings, setRoundEarnings] = useState([0, 0, 0]);
  const [totalEarnings, setTotalEarnings] = useState([0, 0, 0]);
  const [currentPlayerIndex, setCurrentPlayerIndex] = useState(0);
  const [message, setMessage] = useState('Guess a consonant or solve the puzzle.');
  const [letterGuess, setLetterGuess] = useState('');
  const [vowelGuess, setVowelGuess] = useState('');
  const [solveGuess, setSolveGuess] = useState('');
  const [gameOver, setGameOver] = useState(false);
  const [winner, setWinner] = useState(null);
  const [rotation, setRotation] = useState(0);
  const [isSpinning, setIsSpinning] = useState(false);
  const [spinValue, setSpinValue] = useState(0);
  const [wheelResult, setWheelResult] = useState('Spin that wheel!');

    const [showLeaderboard, setShowLeaderboard] = useState(false);
const [leaderboard, setLeaderboard] = useState(() => {
  try {
    const saved = window.localStorage.getItem('wof_all_time_leaderboard');
    return saved ? JSON.parse(saved) : [];
  } catch {
    return [];
  }
});

useEffect(() => {
  try {
    window.localStorage.setItem('wof_all_time_leaderboard', JSON.stringify(leaderboard));
  } catch {
   
  }
}, [leaderboard]);

const recordLeaderboardWin = (playerName, gameWinnings) => {
  const safeAmount = Math.max(0, Number(gameWinnings) || 0);
  setLeaderboard((prev) => {
    const existingIndex = prev.findIndex(
      (item) => item.playerName.toLowerCase() === playerName.toLowerCase()
    );

    if (existingIndex === -1) {
      return [
        ...prev,
        {
          playerName,
          allTimeWinnings: safeAmount,
          bestGameWinnings: safeAmount,
          gamesPlayed: 1,
        },
      ];
    }

    return prev.map((item, idx) =>
      idx === existingIndex
        ? {
            ...item,
            allTimeWinnings: item.allTimeWinnings + safeAmount,
            bestGameWinnings: Math.max(item.bestGameWinnings, safeAmount),
            gamesPlayed: item.gamesPlayed + 1,
          }
        : item
    );
  });
};

const clearLeaderboard = () => {
  setLeaderboard([]);
  window.localStorage.removeItem('wof_all_time_leaderboard');
};

 const finishPuzzle = (bankAmount = roundEarnings[currentPlayerIndex]) => {
  if (gameOver) return;
  setGameOver(true);
  setWinner(`Player ${currentPlayerIndex + 1}`);
  setTotalEarnings((totals) => totals.map((amount, index) =>
    index === currentPlayerIndex ? amount + bankAmount : amount
  ));
  setRoundEarnings((earnings) => earnings.map((amount, index) =>
    index === currentPlayerIndex ? 0 : amount
  ));
  recordLeaderboardWin(`Player ${currentPlayerIndex + 1}`, bankAmount);
  setMessage(`Congratulations, Player ${currentPlayerIndex + 1}! You solved the puzzle and banked $${bankAmount}!`);
};

  const passTurn = (messageForNextPlayer) => {
    const nextPlayerIndex = (currentPlayerIndex + 1) % 3;
    setCurrentPlayerIndex(nextPlayerIndex);
    setSpinValue(0);
    setMessage(`${messageForNextPlayer} Player ${nextPlayerIndex + 1}'s turn.`);
  };

  const startNewPuzzle = () => {
    let nextPuzzle = puzzles[Math.floor(Math.random() * puzzles.length)];
    if (puzzles.length > 1 && nextPuzzle === puzzle) {
      nextPuzzle = puzzles[(puzzles.indexOf(nextPuzzle) + 1) % puzzles.length];
    }
    setPuzzle(nextPuzzle);
    setGuessedLetters([]);
    setRoundEarnings([0, 0, 0]);
    setCurrentPlayerIndex(0);
    setGameOver(false);
    setWinner(null);
    setSpinValue(0);
    setMessage('Guess a consonant or solve the puzzle.');
    setLetterGuess('');
    setVowelGuess('');
    setSolveGuess('');
    setWheelResult('Spin that wheel!');
  };

  const checkBoard = (letters, bankAmount = roundEarnings[currentPlayerIndex]) => {
    const allRevealed = [...puzzle.answer].every((character) => character === ' ' || letters.includes(character));
    if (allRevealed) finishPuzzle(bankAmount);
    return allRevealed;
  };

  const guessLetter = () => {
    if (isSpinning) return;
    if (gameOver) return window.alert('This puzzle has already been solved.');
    if (spinValue <= 0) {
      setMessage('Spin the wheel before guessing a consonant.');
      return;
    }
    const letter = letterGuess.trim().toUpperCase();
    if (!/^[A-Z]$/.test(letter)) return window.alert('Please enter one letter from A to Z.');
    if (vowels.includes(letter)) return window.alert('Please enter a consonant.');
    if (guessedLetters.includes(letter)) return window.alert('You already guessed that letter.');

    const nextGuesses = [...guessedLetters, letter];
    const occurrences = [...puzzle.answer].filter((character) => character === letter).length;
    setGuessedLetters(nextGuesses);
    setLetterGuess('');
    if (occurrences) {
      const winnings = occurrences * (spinValue || 500);
      const updatedRoundEarnings = roundEarnings[currentPlayerIndex] + winnings;
      setRoundEarnings((earnings) => earnings.map((amount, index) =>
        index === currentPlayerIndex ? amount + winnings : amount
      ));
      setSpinValue(0);
      const puzzleSolved = checkBoard(nextGuesses, updatedRoundEarnings);
      if (!puzzleSolved) {
        passTurn(`Correct! The letter ${letter} appears ${occurrences} time(s). You earned $${winnings}. This spin is over.`);
      }
    } else {
      passTurn(`Sorry, ${letter} is not in the puzzle. Your turn is over.`);
    }
  };

  const buyVowel = () => {
    if (isSpinning) return;
    if (gameOver) return window.alert('This puzzle has already been solved.');
    if (spinValue > 0) {
      setMessage('Use the result of your spin before buying a vowel.');
      return;
    }
    if (roundEarnings[currentPlayerIndex] < 250) return window.alert('You need at least $250 in round earnings to buy a vowel.');
    const vowel = vowelGuess.trim().toUpperCase();
    if (!/^[A-Z]$/.test(vowel)) return window.alert('Please enter one letter from A to Z.');
    if (!vowels.includes(vowel)) return window.alert('Please enter a vowel (A, E, I, O, U).');
    if (guessedLetters.includes(vowel)) return window.alert('That vowel has already been guessed.');

    const nextGuesses = [...guessedLetters, vowel];
    const occurrences = [...puzzle.answer].filter((character) => character === vowel).length;
    const updatedRoundEarnings = roundEarnings[currentPlayerIndex] - 250;
    setGuessedLetters(nextGuesses);
    setRoundEarnings((earnings) => earnings.map((amount, index) =>
      index === currentPlayerIndex ? amount - 250 : amount
    ));
    setVowelGuess('');
    if (occurrences) {
      setMessage(`Good buy! The vowel ${vowel} appears ${occurrences} time(s). ($250 deducted)`);
      checkBoard(nextGuesses, updatedRoundEarnings);
    } else {
      passTurn(`Sorry, ${vowel} is not in the puzzle. ($250 deducted) Your turn is over.`);
    }
  };

  const solvePuzzle = () => {
    if (isSpinning) return;
    if (gameOver) return window.alert('This puzzle has already been solved.');
    const answer = solveGuess.trim().toUpperCase();
    if (!answer) return window.alert('Please enter your answer.');
    if (answer === puzzle.answer) finishPuzzle();
    else {
      setSolveGuess('');
      passTurn('Incorrect solution. Your turn is over.');
    }
  };

  const spinWheel = () => {
    if (gameOver || isSpinning || spinValue > 0) return;
    const winningIndex = Math.floor(Math.random() * wheelSegments.length);
    const visualIndex = (winningIndex + 3) % wheelSegments.length;
    const segmentAngle = 360 / wheelSegments.length;
    const targetAngle = (360 - (visualIndex * segmentAngle + segmentAngle / 2)) % 360;
    const currentAngle = ((rotation % 360) + 360) % 360;
    const difference = (targetAngle - currentAngle + 360) % 360 || 360;
    setRotation(rotation + 1800 + difference);
    setIsSpinning(true);
    setWheelResult('Spinning...');

    window.setTimeout(() => {
      const prize = wheelSegments[winningIndex];
      setIsSpinning(false);
      if (prize === 'BANKRUPT') {
        setRoundEarnings((earnings) => earnings.map((amount, index) =>
          index === currentPlayerIndex ? 0 : amount
        ));
        setSpinValue(0);
        setWheelResult('Spin result: BANKRUPT!');
        passTurn(`Player ${currentPlayerIndex + 1} landed on BANKRUPT. Their round earnings are lost.`);
      } else if (prize === 'LOSE A TURN') {
        setWheelResult('Spin result: LOSE A TURN!');
        passTurn(`Player ${currentPlayerIndex + 1} lost a turn.`);
      } else {
        setSpinValue(prize);
        setWheelResult(`Spin result: $${prize}`);
        setMessage(`You spun $${prize}! Now guess a consonant.`);
      }
    }, 3000);
  };

  const handleEnter = (event, action) => {
    if (event.key === 'Enter') {
      event.preventDefault();
      action();
    }
  };

  return (
    <>
      <h1>Wheel of Fortune</h1>
      <main id="content">
        <section id="gameArea">
          <section id="boardSection" aria-label="Puzzle board">
            <div id="board">
              {puzzle.answer.split(' ').map((word, wordIndex) => (
                <div className="wordRow" key={`${word}-${wordIndex}`}>
                  {[...word].map((letter, index) => (
                    <div className={`letterBox${guessedLetters.includes(letter) || gameOver ? ' revealed' : ''}`} key={`${letter}-${index}`}>
                      {guessedLetters.includes(letter) || gameOver ? letter : ''}
                    </div>
                  ))}
                </div>
              ))}
            </div>
            <div id="category">{puzzle.category}</div>
            <div id="message" role="status" aria-live="polite">{message}</div>
            {winner && <p id="winnerMessage" role="status" aria-live="polite">Winner: {winner}</p>}
          </section>

          <section id="wheelSection" aria-label="Prize wheel">
            <h2>Wheel</h2>
            <div id="wheelWrap">
              <div id="wheel" style={{ transform: `rotate(${rotation}deg)` }}>
                {wheelSegments.map((segment, index) => (
                  <div className="wheel-slice" key={segment} style={{ transform: `rotate(${index * 30 + 15}deg)` }}>
                    <span className="slice-text">{typeof segment === 'number' ? `$${segment}` : segment}</span>
                  </div>
                ))}
                <div id="wheelCenter" />
              </div>
            </div>
            <p id="wheelResult" aria-live="polite">{wheelResult}</p>
            <button type="button" id="btnSpin" onClick={spinWheel} disabled={isSpinning || gameOver || spinValue > 0}>
              {isSpinning ? 'Spinning...' : 'Spin'}
            </button>
          </section>
        </section>

        <section id="guessSection">
          <h2>Guess a Letter</h2>
          <div className="guessRow">
            <label htmlFor="letterGuess">Enter a consonant:</label>
            <input id="letterGuess" type="text" maxLength="1" value={letterGuess} disabled={isSpinning || gameOver} onChange={(event) => setLetterGuess(event.target.value)} onKeyDown={(event) => handleEnter(event, guessLetter)} />
            <button type="button" onClick={guessLetter} disabled={isSpinning || gameOver}>Guess Letter</button>
          </div>
          <div className="guessRow">
            <label htmlFor="vowelGuess">Buy a vowel ($250):</label>
            <input id="vowelGuess" type="text" maxLength="1" value={vowelGuess} disabled={isSpinning || gameOver || spinValue > 0} onChange={(event) => setVowelGuess(event.target.value)} onKeyDown={(event) => handleEnter(event, buyVowel)} />
            <button type="button" onClick={buyVowel} disabled={isSpinning || gameOver || spinValue > 0}>Buy Vowel</button>
          </div>
          <div className="guessRow">
            <label htmlFor="solveGuess">If ready to solve:</label>
            <input id="solveGuess" type="text" value={solveGuess} disabled={isSpinning || gameOver} onChange={(event) => setSolveGuess(event.target.value)} onKeyDown={(event) => handleEnter(event, solvePuzzle)} />
            <button type="button" onClick={solvePuzzle} disabled={isSpinning || gameOver}>Solve</button>
          </div>
         <div className="guessRow buttonRow">
            <button type="button" id="btnNewGame" onClick={startNewPuzzle} disabled={isSpinning}>New Puzzle</button>
            <button type="button" id="btnLeaderboard" onClick={() => setShowLeaderboard((open) => !open)}>
              {showLeaderboard ? 'Hide Leaderboard' : 'Leaderboard'}
            </button>
          </div>
        </section>

        <section id="playersSection" aria-label="Player scores">
          {[1, 2, 3].map((playerNumber) => (
            <section className={`playerBox${currentPlayerIndex === playerNumber - 1 && !gameOver ? ' currentPlayer' : ''}`} id={`player${playerNumber}`} key={playerNumber} aria-current={currentPlayerIndex === playerNumber - 1 ? 'true' : undefined}>
              <h2>Player {playerNumber}{currentPlayerIndex === playerNumber - 1 && !gameOver ? ' (Current Turn)' : ''}</h2>
              <label htmlFor={`roundMoney${playerNumber}`}>Round Money:</label>
              <input id={`roundMoney${playerNumber}`} type="text" value={roundEarnings[playerNumber - 1]} disabled readOnly />
              <br />
              <label htmlFor={`totalMoney${playerNumber}`}>Total Money:</label>
              <input id={`totalMoney${playerNumber}`} type="text" value={totalEarnings[playerNumber - 1]} disabled readOnly />
            </section>
          ))}
        </section>

<LeaderboardModal
          entries={leaderboard}
          isOpen={showLeaderboard}
          onClose={() => setShowLeaderboard(false)}
          onClear={clearLeaderboard}
        />

      </main>
    </>
  );
}

export default App;
