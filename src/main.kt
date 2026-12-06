/**
 * 13D
 *
 * Luiz Henrique Andreato Agostinelli 55507
 * Ângelo Santos 55466
 */

// Ponto de entrada do jogo, que liga o canvas, os eventos e os temporizadores ao estado do jogo.

import pt.isel.canvas.*

private const val FIRE_KEY = ' '

// Temporização
const val MS_PER_SEC = 1000
const val FRAMES_PER_SEC = 70
const val FRAME_PERIOD = MS_PER_SEC / FRAMES_PER_SEC   // ~14 ms
const val ALIEN_MOVE_PERIOD = MS_PER_SEC               // os aliens movem-se a cada segundo

/** Representa as dimensões da área jogável do jogo. */
data class Area(val width: Int = AREA_WIDTH, val height: Int = AREA_HEIGHT)

fun main() {
    onStart {
        val arena = Canvas(AREA_WIDTH, AREA_HEIGHT, BLACK)
        var game = newGame(Area())   // único ponto de mutabilidade

        arena.onMouseMove { me ->
            game = game.moveShip(me.x)
        }

        arena.onMouseDown {
            game = game.fire()
        }

        arena.onKeyPressed { k ->
            if (k.char == FIRE_KEY) {
                game = game.fire()
            }
        }

        arena.onTimeProgress(FRAME_PERIOD) {
            game = game.next()
            arena.drawGame(game)
        }

        arena.onTimeProgress(ALIEN_MOVE_PERIOD) {
            game = game.moveAliens()
        }
    }
    onFinish {
        println("Fim do jogo.")
    }
}
