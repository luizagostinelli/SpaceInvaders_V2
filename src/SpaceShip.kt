/** Nave do jogador: estado, movimento, disparo e desenho. */

import pt.isel.canvas.*

// Imagem da nave (ficheiro spaceship.png nos resources)
private const val SHIP_IMAGE = "spaceship"

// Velocidade do tiro da nave
const val SHIP_SHOT_SPEED = 4

// Movimentação da nave
private const val MID_SHIP = SHIP_WIDTH / 2                 // 25
private const val MIN_SHIP_X = SHIP_WIDTH / 2
private const val MAX_SHIP_X = AREA_WIDTH - SHIP_WIDTH / 2  // 675

/** Nave com a posição X do canto esquerdo e a lista de projéteis ativos. */
data class SpaceShip(val x: Int, val shots: List<Shot>)

/** Cria a nave centrada na área, sem projéteis. */
fun newShip(area: Area): SpaceShip {
    val x = (area.width - SHIP_WIDTH) / 2
    return SpaceShip(x, emptyList())
}

/** Coordenada X do tiro, centrado sobre a nave. */
private fun shotX(ship: SpaceShip): Int =
    ship.x + (SHIP_WIDTH - SHOT_WIDTH) / 2

/** Limita o X do centro da nave para ela não sair da área. */
private fun limitX(x: Int): Int {
    if (x < MIN_SHIP_X) return MIN_SHIP_X
    if (x > MAX_SHIP_X) return MAX_SHIP_X
    return x
}

/** Move a nave para ficar centrada no X do rato, sem sair da área. */
fun moveShip(ship: SpaceShip, mouseX: Int): SpaceShip {
    val centerX = limitX(mouseX)
    return ship.copy(x = centerX - MID_SHIP)
}

/** Dispara a partir do topo da nave, mas só se não existir já um projétil da nave. */
fun fire(ship: SpaceShip): SpaceShip {
    if (ship.shots.isNotEmpty()) return ship
    val shot = Shot(x = shotX(ship), y = SHIP_Y - SHOT_HEIGHT, speed = -SHIP_SHOT_SPEED)
    return ship.copy(shots = listOf(shot))
}

/** Desenha a imagem da nave e o seu projétil. */
fun drawShip(canvas: Canvas, ship: SpaceShip) {
    canvas.drawImage(SHIP_IMAGE, ship.x, SHIP_Y, SHIP_WIDTH, SHIP_HEIGHT)
    for (shot in ship.shots) {
        drawShot(canvas, shot, WHITE)
    }
}
