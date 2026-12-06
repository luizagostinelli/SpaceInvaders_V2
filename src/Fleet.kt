/** Frota de aliens: criação, movimento em conjunto, disparo e desenho. */

import pt.isel.canvas.*

private const val ALIENS_PER_ROW = 11
private const val FLEET_TOP_Y = 40
private const val FLEET_LEFT_X = (AREA_WIDTH - ALIENS_PER_ROW * ALIEN_WIDTH) / 2
private const val STEP_X = 4        // deslocamento lateral em cada movimento
private const val STEP_DOWN = 20    // descida quando atinge o limite lateral
private const val RIGHT = 1
private const val FRAMES = 2        // número de imagens de cada alien

/** Tipo de alien de cada linha, de cima para baixo. */
private val ROW_TYPES = listOf(
    AlienType.SQUID, AlienType.SQUID,
    AlienType.CRAB, AlienType.CRAB,
    AlienType.OCTOPUS
)

/**
 * Frota de aliens: os aliens vivos, o sentido do movimento
 * (1 = direita, -1 = esquerda) e a imagem atual (0 ou 1).
 */
data class Fleet(val aliens: List<Alien>, val direction: Int, val frame: Int)

/** Cria a frota inicial: 5 linhas de 11 aliens, a mover-se para a direita. */
fun newFleet(): Fleet {
    val aliens = ROW_TYPES.flatMapIndexed { row, type ->
        (0 until ALIENS_PER_ROW).map { col ->
            Alien(FLEET_LEFT_X + col * ALIEN_WIDTH, FLEET_TOP_Y + row * ALIEN_HEIGHT, type)
        }
    }
    return Fleet(aliens, RIGHT, 0)
}

/** Verdadeiro se mover os aliens 'dx' pixels faria algum sair da área. */
private fun Fleet.wouldLeaveArea(dx: Int, areaWidth: Int): Boolean =
    aliens.any { alien -> alien.x + dx < 0 || alien.x + dx + ALIEN_WIDTH > areaWidth }

/**
 * Move a frota um passo: para o lado, ou, se atingir o limite lateral,
 * para baixo trocando de sentido. Alterna sempre a imagem dos aliens.
 */
fun Fleet.move(areaWidth: Int): Fleet {
    val dx = direction * STEP_X
    val nextFrame = (frame + 1) % FRAMES
    return if (wouldLeaveArea(dx, areaWidth))
        Fleet(aliens.map { alien -> alien.move(0, STEP_DOWN) }, -direction, nextFrame)
    else
        Fleet(aliens.map { alien -> alien.move(dx, 0) }, direction, nextFrame)
}

/** Tiro de um alien escolhido aleatoriamente (null se não houver aliens). */
fun Fleet.randomShot(): Shot? =
    if (aliens.isEmpty()) null else aliens.random().shoot()

/** Verdadeiro se algum alien chegou à linha da nave. */
fun Fleet.reachedLine(lineY: Int): Boolean =
    aliens.any { alien -> alien.y + ALIEN_HEIGHT >= lineY }

/** Remove da frota os aliens indicados. */
fun Fleet.remove(destroyed: List<Alien>): Fleet =
    copy(aliens = aliens.filter { alien -> alien !in destroyed })

/** Desenha todos os aliens da frota com a imagem atual. */
fun drawFleet(canvas: Canvas, fleet: Fleet) {
    for (alien in fleet.aliens) {
        drawAlien(canvas, alien, fleet.frame)
    }
}
