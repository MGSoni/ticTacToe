# LLD Notes — Problem 001: Tic-Tac-Toe

Full walkthrough following the 7-step LLD process. This is the first LLD problem solved end-to-end — use this as a reference for the reasoning patterns, not just the final code.

---

## Step 1: Requirements

**Scope clarification:** Design an interactive application (not tied to CLI/website specifically — core engine stays UI-agnostic; a thin adapter layer would sit on top for whichever interface is chosen).

**Feature checklist:**
| Feature | In scope? |
|---|---|
| Leaderboard | No |
| Undo | Yes (infinite) |
| Bot | Yes |
| Bot difficulty levels | Yes (hook only — actual algorithm deferred) |
| Timer | No |
| Tournament | No |

**Clarifying requirements:**
1. Board size: **not fixed** — N×N, N configurable
2. Players: **more than 2** supported. Rule: **max players = board dimension − 1** (keeps player count sensible relative to board size)
3. Symbol assignment: each player gets a **unique symbol**; uniqueness validated once player count/symbols are specified
4. Turn order: **random start, then rotates in a fixed circle**
5. Win condition: row fills, column fills, or diagonal fills — **scoped down to row-only for this implementation**, deferring column/diagonal as a future extension
6. Draw condition: **board completely fills with no winner** (no early-draw detection needed)
7. Game end: **win or draw only**
8. Bot difficulty: **random move strategy implemented now** (picks next available empty cell); harder algorithms deferred, but the difficulty→strategy mapping is built to support adding them later without touching `Bot`'s own code

**Key lesson:** state scope cuts explicitly and out loud ("implement row-only for now, can extend to column/diagonal later") — this is a strength in an interview, not a weakness. Requirements gathering should take 5–7 min in a real interview; took much longer here because this was also the first time building the *process* itself.

---

## Step 2: Nouns (Classes)

Board, Cell, Player (abstract), HumanPlayer, BotPlayer, Game, Move, GameStatus, WinningStrategy, RowWinningStrategy, BotPlayingStrategy, RandomBotPlayingStrategy, BotPlayingStrategyFactory, BotDifficultyLevel, InvalidMoveException.

**Dropped during design:** `PlayerType` enum — redundant once `HumanPlayer`/`BotPlayer` exist as subclasses (polymorphism already tells you the type; storing it separately risks the two going out of sync).

---

## Step 3: Attributes — per class, with reasoning

**`Board`**: `dimension` (int), `board` (`List<List<Cell>>`) — both set at construction, immutable after.

**`Cell`**: `row`, `column` (immutable, set once in constructor — no setters), `symbol` (mutable via `setSymbol()`/`clearCell()`).

**`Player`** (abstract): `name`, `symbol` — both set via constructor, no setters (a player's identity/symbol shouldn't change mid-game).

**`BotPlayer`**: adds `botPlayingStrategy` (`BotPlayingStrategy`). **Does NOT store `botDifficultyLevel`** — it's used once in the constructor to resolve the strategy via the factory, then discarded. Storing it separately would duplicate information already captured in the strategy object.

**`Game`**: `board`, `players` (`List<Player>`), `moves` (`Deque<Move>` — not `List`, since access is always LIFO for undo), `gameStatus`, `lastMovePlayerIndex` (int), `winningStrategyList` (`List<WinningStrategy>`), `winner` (`Player`).

**`Move`**: `player`, `cell` — **immutable, no setters.** Reasoning: a move's facts (who, where) never change after creation; undo works by *removing* the Move object from history and separately clearing the Cell — it never mutates the Move itself.

**Key lesson — the 3-question method for attributes:**
1. What does this class need to know to do its own job?
2. Fixed at creation vs. mutates over time?
3. Does this belong here, or on a class I already reference? (avoid duplicating data)

---

## Step 4: Verbs (Behaviors) — per class, with reasoning

**`Board`**: constructor(dimension) — builds the full grid of `Cell` objects; `getCell(row, col)`; `placeSymbol(symbol, row, col)` — **encapsulates cell mutation, so `Game` never touches `Cell.setSymbol()` directly**; `isFull()` — iterates all cells; `printBoard()`.
- **Dropped `getBoard()`**: exposing the raw grid would let callers bypass `placeSymbol()` entirely and mutate cells directly, breaking encapsulation.

**`Cell`**: `isEmpty()` (`symbol == null`), `getSymbol()`, `clearCell()` (`symbol = null`), `setSymbol()`. **No row/col params on `clearCell()`** — the method is already invoked *on* a specific cell instance (`this`), so there's nothing left to specify.

**`Player`** (abstract): `abstract void makeMove(Board board)` — true abstract (no body at all), forcing every subclass to implement its own move logic. An empty-bodied concrete method would be wrong here — it wouldn't force subclasses to override.

**`HumanPlayer.makeMove()`**: reads row/col via a `Scanner` (created once in the constructor, not per-call — repeated `Scanner(System.in)` instances risk buffer inconsistencies), **converts 1-indexed user input to 0-indexed** right at the point of capture, then calls `board.placeSymbol(...)`.

**`BotPlayer.makeMove()`**: delegates to `botPlayingStrategy.makeNextMove(board)` to get a `Cell`, then calls `board.placeSymbol(this.getSymbol(), cell.getRow(), cell.getColumn())` itself. **Key design point:** `Game` never needs to know how a player picks a cell — it just trusts `player.makeMove(board)` to fully handle it, human or bot.

**`Game`**:
- `startGame()` — resets **runtime state only**: `lastMovePlayerIndex = -1`, `gameStatus = IN_PROGRESS`, `moves = new ArrayDeque<>()`. Does NOT create `board`/`players`/`winningStrategyList` — those are constructor-time dependencies (construction ≠ starting).
- `makeMove(player, row, col)` — full sequence: **validate (turn → bounds → cell-empty) → place → record move → check win → check draw → advance turn only if game continues.**
- `checkWin(player, cell)` — loops `winningStrategyList`, returns `true` if **any** strategy confirms a win (OR logic, matching "row OR column OR diagonal" from requirements).
- `checkDraw()` — delegates directly to `board.isFull()`.
- `undo()` — `pop()` last `Move` off the deque, clear that move's `Cell`, revert `lastMovePlayerIndex` (with wraparound), reset `gameStatus` to `IN_PROGRESS` (in case a win was undone).
- `endGame()` — checks `gameStatus` (WIN vs DRAW) and prints accordingly.

**`WinningStrategy`** (interface): `boolean checkIfWon(Board board, Player player, Cell cell)`. The `Cell` parameter was added mid-design — see Step 4.5 below.

**`BotPlayingStrategy`** (interface): `Cell makeNextMove(Board board)` — returns the **chosen cell**, not `void`. The strategy only *finds* an empty cell; it doesn't know or need to know the player's symbol. Placing the symbol is `BotPlayer`'s job.

**`BotPlayingStrategyFactory`**: **static method** `createBotPlayingStrategyFromDifficultyLevel(level)` — static because the factory holds no state; a `switch` on `BotDifficultyLevel` returns the matching `BotPlayingStrategy` implementation (all three levels currently map to `RandomBotPlayingStrategy`, since only "random" is implemented — the hook for real difficulty differentiation is in place for later).

**Key lesson — the 3-question method for verbs:**
1. What must this class *do*, based on its responsibilities?
2. Who is the natural owner of this action? (owner = the class with the data/state needed)
3. Does this verb move the system from state A → state B?

**Ordering bug caught and fixed:** `lastMovePlayerIndex` must only advance **after** win/draw is checked — if the turn advances first, a winning move gets attributed to the wrong "current player" when reported.

---

## Step 4.5: Return-type chain (a real design iteration worth remembering)

Initial instinct: `BotPlayingStrategy.makeNextMove()` returns `void` and places the symbol itself. Caught during review: the strategy doesn't have the player's symbol, so it can't place anything. Resolved chain:

- `Player.makeMove(Board)` → `void` (Game just trusts the player fully)
- `BotPlayer.makeMove(Board)` → `void`, but internally gets a `Cell` from the strategy and places the symbol itself
- `BotPlayingStrategy.makeNextMove(Board)` → returns `Cell` (the chosen empty cell — no symbol placement, no player awareness needed)

**General rule learned:** a method should only take parameters for information it doesn't already have access to via `this` or its own scope. `Cell.clearCell()` needs no row/col — it already *is* the cell. `Board.placeSymbol(row, col)` genuinely needs coordinates — `Board` holds many cells.

---

## Step 5: Relationships

| Pair | Relationship | Reasoning |
|---|---|---|
| Game — Board | **Composition** | Board has no meaning outside the specific game that created it; dies with the game |
| Game — Player | **Aggregation** | Same player can join a different game later — independent lifecycle |
| Game — Move | **Composition** | A move has no meaning detached from the game it happened in |
| Board — Cell | **Composition** | Cells don't exist independently of their board |
| Player — WinningStrategy | **No relationship** | Belongs to `Game`, not `Player` — correctly identified as a non-relationship rather than forcing one |

**Test to apply:** does this object's meaningful existence end when the "parent" does? If yes → composition. If the object can independently persist/be reused → aggregation.

---

## Step 6: Patterns

**Strategy pattern** — used for `BotPlayingStrategy` (difficulty-based move algorithms) and `WinningStrategy` (row/column/diagonal win checks). Reasoning: these represent **behavior that can change independently or at runtime** — a bot's difficulty could change mid-game without needing to swap the whole object, unlike with inheritance.

**Inheritance** — used for `Player` → `HumanPlayer`/`BotPlayer`. Reasoning: this is a genuine "is-a" relationship with **one method meaning the same conceptual thing** for both (`makeMove()`), and it's a small, closed set of variations decided at object-creation time — not something that needs to change at runtime.

**Factory pattern** — `BotPlayingStrategyFactory` maps `BotDifficultyLevel` → the correct `BotPlayingStrategy` implementation, keeping that mapping logic out of `BotPlayer` entirely (single responsibility).

**General rule learned:** use inheritance when the variation is in *identity* (fixed at creation); use Strategy/composition when the variation is in *behavior that might change independently or at runtime*. ("Favor composition over inheritance" — arrived at through reasoning, not just recited.)

---

## Step 6.5: A caching optimization that was correctly rejected

**Proposed:** cache per-row/per-column symbol counts (`HashMap<Symbol, Integer>` per row) to make `checkIfWon()` O(1) instead of O(N) per call.

**Bug found:** this cache would go stale on `undo()` — popping a move clears the `Cell` on the `Board`, but nothing would decrement the cached counts, silently desyncing cached state from actual board state.

**Decision:** rejected the cache. **Chose instead:** use `cell.getRow()` (passed into `checkIfWon()`) to scan only the *one row* the move happened in, rather than caching anything or scanning all rows. This gives most of the speedup (O(N) instead of O(N²) across all rows) with **zero added state and zero desync risk**, since it always reads live from `Board`.

**Lesson:** premature optimization that introduces a correctness bug is a bad trade — especially for interview code, where a clean, obviously-correct solution beats a clever-but-fragile one. Stateless optimizations (recomputing from live data, just scoped narrower) are safer than stateful caching whenever the underlying data can change via multiple code paths (like undo).

---

## Step 7: Code — final structure

All classes fully implemented, no known bugs remaining:
- `Board`, `Cell` — complete
- `Player` (abstract), `HumanPlayer`, `BotPlayer` — complete
- `Move`, `GameStatus` (enum: `IN_PROGRESS`, `WIN`, `DRAW`), `BotDifficultyLevel` (enum) — complete
- `WinningStrategy` + `RowWinningStrategy` — complete, includes the row-scoped optimization above
- `BotPlayingStrategy` + `RandomBotPlayingStrategy` + `BotPlayingStrategyFactory` — complete
- `InvalidMoveException extends RuntimeException` — used for all three `makeMove()` validation failures (wrong turn, out of bounds, cell occupied)
- `Game` — complete, ties everything together

**Why `RuntimeException` and not checked `Exception`:** an invalid move is a recoverable, expected condition, not a catastrophic failure — checked exceptions would force every caller to handle or declare it, which is noisy for something this routine.

---

## Step 8: Runtime testing — bugs design review didn't catch

Once actually run end-to-end, three real bugs surfaced that no amount of design-stage review had caught:

**1. Missing `toString()` on `Symbol`.** `Board.printBoard()` printed raw objects (`com.lld.tictactoe.models.Symbol@579bb367`) instead of the character, because `print()` implicitly calls `toString()`, and the default `Object.toString()` returns class name + memory hash unless overridden. **Fix:** override `toString()` on `Symbol` to return the character.

**2. `HumanPlayer.makeMove()` crashed with an uncaught `IndexOutOfBoundsException` on invalid input (e.g. entering row 4 on a 3×3 board).** Root cause: `HumanPlayer` called `board.getCell(row, col)` directly to build its return value — but `Board.getCell()` has no bounds checking, so an out-of-range index crashed immediately, **before** `Game.makeMove()`'s validation ever ran. This was a direct violation of "validation lives in one place" — `HumanPlayer` was performing a risky operation ahead of the one place that was supposed to guard against it.
**Fix:** `HumanPlayer.makeMove()` now returns `new Cell(row, col)` — a **freestanding object carrying only the coordinates**, never fetched from `Board`. The actual `board.getCell()` lookup only happens inside `Game.makeMove()`, safely after bounds have already been validated there. (`BotPlayer` never had this risk, since its strategy only ever picks cells it already confirmed exist on the board — the asymmetry between human and bot input is exactly why this mattered for one but not the other.)

**3. Even after fix #2, the (now correctly-thrown) `InvalidMoveException` still crashed the program — because nothing in `main` caught it.** Lesson revisited: an exception only recovers gracefully if something up the call stack catches it; throwing alone doesn't provide recovery. **Fix:** wrapped `game.makeMove(...)` in `main`'s loop with `try { ... } catch (InvalidMoveException e) { System.out.println(e.getMessage()); }` — letting the loop naturally re-prompt the same player (since a failed validation never advances `lastMovePlayerIndex`).

**4. Initial catch block printed a hardcoded generic message instead of `e.getMessage()`**, silently discarding the three distinct, purpose-built error messages from `Game.makeMove()`'s validation checks. Fix: always surface `e.getMessage()` in the catch block — otherwise there's no point writing specific exception messages at all.

**General lesson:** design review and runtime testing catch *different* categories of bugs. Careful reasoning at design time catches architectural issues (wrong ownership, wrong relationships, encapsulation leaks). Actually running the code catches things like: objects printing wrong, validation being bypassed by an earlier unsafe call in the chain, and exceptions being thrown correctly but never actually handled. **Always run the code before considering a problem done** — a full design walkthrough is necessary but not sufficient.

---

## Recurring mistakes to watch for in future problems (Parking Lot, etc.)

1. **Indexing consistency across the whole call chain** — a fix in one caller (e.g. converting 1-indexed to 0-indexed) can silently break another caller (e.g. a bot passing already-0-indexed coordinates) if the conversion happens in the wrong place. Always trace *every* caller, not just the one you're looking at.
2. **Check terminal/win conditions before advancing shared state** (like turn order) — otherwise the "current" actor's data is already stale by the time you check it.
3. **Don't let a method take a parameter for something it already knows via `this`.**
4. **Construction vs. starting are different moments** — required dependencies belong in the constructor; state resets belong in a separate "start"/"reset" method.
5. **Any state that's cached/derived from a live data source needs to be checked against every code path that can change that source** (especially undo/rollback flows) — if it can't be kept trivially in sync, prefer recomputing from the source over caching.
6. **Always actually run the code before calling a problem done.** Design review catches architectural bugs; running it catches missing `toString()` overrides, validation being bypassed by an earlier risky call, and exceptions thrown but never caught. A method that "looks safe on paper" (like returning `board.getCell(row, col)`) can crash the moment untrusted input reaches it before validation does.