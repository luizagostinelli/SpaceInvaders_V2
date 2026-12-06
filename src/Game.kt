/** Estado do jogo e funções que juntam a nave, os aliens, os tiros e o desenho. */

import pt.isel.canvas.*

private const val CANCELLED_SHOT_POINTS = 1   // pontos por cada tiro anulado

// Desenho da pontuação e das mensagens
private const val TEXT_MARGIN = 10
private const val SCORE_FONT_SIZE = 24
private const val MESSAGE_FONT_SIZE = 40
private const val MESSAGE_X = AREA_WIDTH / 2 - 110
private const val MESSAGE_Y = AREA_HEIGHT / 2 + 60

/** Estados possíveis do jogo. */
enum class GameState { PLAYING, WON, LOST }

/** Estado do jogo: área, nave, frota de aliens, tiros dos aliens, pontuação e estado. */
data class Game(
    val area: Area,
    val ship: SpaceShip,
    val fleet: Fleet,
    val alienShots: List<Shot>,
    val score: Int,
    val state: GameState
)

/** Verdadeiro se o jogo já terminou (vitória ou derrota). */
val Game.over: Boolean get() = state != GameState.PLAYING

/** Cria o jogo inicial: nave centrada, frota completa, sem tiros e pontuação 0. */
fun newGame(area: Area): Game =
    Game(area, newShip(area), newFleet(), emptyList(), 0, GameState.PLAYING)

/** Move a nave para o X do rato. */
fun Game.moveShip(mouseX: Int): Game =
    if (over) this else copy(ship = moveShip(ship, mouseX))

/** A nave dispara. */
fun Game.fire(): Game =
    if (over) this else copy(ship = fire(ship))

/**
 * Move a frota de aliens (a cada segundo) e um alien aleatório dispara.
 * O jogo é perdido se algum alien chegar à linha da nave.
 */
fun Game.moveAliens(): Game {
    if (over) return this
    val movedFleet = fleet.move(area.width)
    return copy(
        fleet = movedFleet,
        alienShots = alienShots + listOfNotNull(movedFleet.randomShot()),
        state = if (movedFleet.reachedLine(SHIP_Y)) GameState.LOST else state
    )
}

/**
 * Avança o jogo um passo: move os tiros, anula tiros que se tocam,
 * destrói os aliens atingidos, atualiza a pontuação e deteta o fim do jogo.
 */
fun Game.next(): Game {
    if (over) return this
    val movedAlienShots = moveShots(alienShots, area.height)
    val movedShipShots = moveShots(ship.shots, area.height)

    // Tiros que se tocam anulam-se
    val shipShotsLeft = removeHit(movedShipShots, movedAlienShots)
    val alienShotsLeft = removeHit(movedAlienShots, movedShipShots)
    val cancelled = movedShipShots.size - shipShotsLeft.size

    // Cada tiro da nave destrói no máximo um alien
    val destroyed = shipShotsLeft.mapNotNull { shot ->
        fleet.aliens.firstOrNull { alien -> shot.hitsAlien(alien) }
    }
    val finalShipShots = shipShotsLeft.filter { shot ->
        destroyed.none { alien -> shot.hitsAlien(alien) }
    }
    val newFleet = fleet.remove(destroyed)
    val points = cancelled * CANCELLED_SHOT_POINTS + destroyed.sumOf { alien -> alien.type.points }

    val newState = when {
        alienShotsLeft.any { shot -> shot.hitsShip(ship) } -> GameState.LOST
        newFleet.aliens.isEmpty() -> GameState.WON
        else -> GameState.PLAYING
    }
    return copy(
        ship = ship.copy(shots = finalShipShots),
        fleet = newFleet,
        alienShots = alienShotsLeft,
        score = score + points,
        state = newState
    )
}

/** Limpa o canvas e desenha os aliens, a nave, os tiros, a pontuação e a mensagem final. */
fun Canvas.drawGame(game: Game) {
    erase()
    drawFleet(this, game.fleet)
    drawShip(this, game.ship)
    for (shot in game.alienShots) {
        drawShot(this, shot, RED)
    }
    drawText(TEXT_MARGIN, game.area.height - TEXT_MARGIN, "${game.score}", WHITE, SCORE_FONT_SIZE)
    when (game.state) {
        GameState.WON -> drawText(MESSAGE_X, MESSAGE_Y, "YOU WIN", GREEN, MESSAGE_FONT_SIZE)
        GameState.LOST -> drawText(MESSAGE_X, MESSAGE_Y, "GAME OVER", RED, MESSAGE_FONT_SIZE)
        GameState.PLAYING -> {}
    }
}
