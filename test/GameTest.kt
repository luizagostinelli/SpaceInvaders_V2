/** Testes unitários das regras principais do jogo. */

import kotlin.test.Test
import kotlin.test.assertEquals

class SpaceInvadersTest {

    private val area = Area()

    /** Cria um jogo de teste com os aliens e tiros indicados (nave no X = 0). */
    private fun testGame(
        aliens: List<Alien>,
        shipShots: List<Shot> = emptyList()
    ) = Game(area, SpaceShip(0, shipShots), Fleet(aliens, 1, 0), emptyList(), 0, GameState.PLAYING)

    /** Um tiro da nave que acerta num Squid dá 30 pontos e remove o alien e o tiro. */
    @Test
    fun destroyingAlienGivesItsPoints() {
        val game = testGame(
            aliens = listOf(Alien(100, 100, AlienType.SQUID), Alien(300, 100, AlienType.CRAB)),
            shipShots = listOf(Shot(110, 130, speed = -4))
        ).next()

        assertEquals(30, game.score)
        assertEquals(1, game.fleet.aliens.size)
        assertEquals(0, game.ship.shots.size)
        assertEquals(GameState.PLAYING, game.state)
    }

    /** No limite direito a frota desce 20 px, não anda para o lado e inverte o sentido. */
    @Test
    fun fleetGoesDownAndTurnsAtRightEdge() {
        val fleet = Fleet(listOf(Alien(AREA_WIDTH - ALIEN_WIDTH, 100, AlienType.SQUID)), 1, 0)

        val moved = fleet.move(AREA_WIDTH)

        assertEquals(120, moved.aliens[0].y)
        assertEquals(AREA_WIDTH - ALIEN_WIDTH, moved.aliens[0].x)
        assertEquals(-1, moved.direction)
    }

    /** Se um alien chega à linha da nave depois de a frota se mover, o jogo é perdido. */
    @Test
    fun alienReachingShipLineLosesTheGame() {
        val game = testGame(
            aliens = listOf(Alien(AREA_WIDTH - ALIEN_WIDTH, SHIP_Y - ALIEN_HEIGHT - 10, AlienType.SQUID))
        ).moveAliens()

        assertEquals(GameState.LOST, game.state)
    }
}