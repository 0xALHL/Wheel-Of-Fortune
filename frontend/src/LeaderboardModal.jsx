export default function LeaderboardModal({ entries = [], isOpen, onClose, onClear }) {
  if (!isOpen) return null;

  const sortedEntries = [...entries].sort(
    (a, b) => b.allTimeWinnings - a.allTimeWinnings
  );

  return (
    <section id="leaderboardSection" aria-label="All-time winnings leaderboard">
      <div className="leaderboardHeader">
        <h2>All-Time Leaderboard</h2>
        <div>
          {onClear && sortedEntries.length > 0 && (
            <button type="button" onClick={onClear}>
              Reset Board
            </button>
          )}
          <button type="button" onClick={onClose}>
            Close
          </button>
        </div>
      </div>

      {sortedEntries.length === 0 ? (
        <p className="leaderboardEmpty">No winnings recorded yet. Solve a puzzle to get on the board!</p>
      ) : (
        <div className="leaderboardTableWrap">
          <table>
            <thead>
              <tr>
                <th>Rank</th>
                <th>Player</th>
                <th>All-Time Winnings</th>
                <th>Best Game</th>
                <th>Games</th>
              </tr>
            </thead>
            <tbody>
              {sortedEntries.map((entry, index) => (
                <tr key={entry.playerName}>
                  <td><span className={`leaderboardRank${index === 0 ? ' topRank' : ''}`}>#{index + 1}</span></td>
                  <td>{entry.playerName}</td>
                  <td>${entry.allTimeWinnings.toLocaleString()}</td>
                  <td>${entry.bestGameWinnings.toLocaleString()}</td>
                  <td>{entry.gamesPlayed}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
