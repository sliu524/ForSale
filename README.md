# For Sale UI branch
A console game inspired by the board game **For Sale** — bid on properties, then sell them for the best price. No GUI: everything runs in the terminal.

## Requirements

- [JDK 17+](https://adoptium.net/) — you already have **Temurin JDK 25** on this Mac.

```bash
java -version
javac -version
```

### Terminal PATH (optional)

If `java` is not found in a new terminal, add this to `~/.zshrc`:

```bash
export JAVA_HOME=$(/usr/libexec/java_home)
export PATH="$JAVA_HOME/bin:$PATH"
```

Then run `source ~/.zshrc`.

## Run

**Easiest** — from the project root:

```bash
chmod +x run.sh   # once
./run.sh
```

**Manual compile & run:**

```bash
mkdir -p bin
javac -d bin src/forsale/*.java
java -cp bin forsale.ForSaleGame
```

## Cursor / VS Code

1. Open this folder in Cursor.
2. Install the recommended **Extension Pack for Java** when prompted (or search `vscjava.vscode-java-pack`).
3. Wait for the Java language server to finish loading (status bar).
4. **Run → Run For Sale** from the Run and Debug panel, or open `ForSaleGame.java` and click **Run** above `main`.
5. **Terminal → Run Build Task** (`Cmd+Shift+B`) compiles; task **java: run For Sale** runs the game.

You will be prompted for four players. Each player needs a **name** and a **type** (`1` = Human, `2` = AI).

Rules print once at the start. Each turn you **Bid** or **Pass**. Funds ($18,000 start) carry across all 5 rounds — you pay when you pass (half your bid) or win the highest card (full bid).

## Project layout

```
src/forsale/
  ForSaleGame.java   # Main entry
  ConsoleSetup.java  # Player setup prompts
  Player.java        # Player data
```

## Current features

- Four-player setup (Human or AI)
- **5 bidding rounds** — four random cards (1–20) each round
- **$18,000** per player at the start of each round
- On your turn: **bid** or **take the lowest** remaining card
  - All bids in **$1,000** steps
  - **Humans:** enter the **total** bid; minimum raise is **+$1,000** above highest (up to +$5,000)
  - **AI:** always opens at **$1,000**; raises exactly **+$1,000**
  - Only **Human** players are prompted; AI decides automatically
  - Bids cannot exceed **18,000** or your remaining funds
  - Taking the lowest costs **half** your current bid; you leave the auction
  - Last player in wins the **highest** card and pays their **full** bid
- Every move is printed live, with a **round move log** at the end of each round

Selling phase is planned next.
