/** Alien: tipo, posição, disparo e desenho. */

import pt.isel.canvas.*

// Imagens dos aliens (ficheiro invaders.png nos resources)
private const val SPRITES_FILE = "invaders"
private const val SPRITE_WIDTH = 112   // largura de cada imagem no ficheiro
private const val SPRITE_HEIGHT = 80   // altura de cada imagem no ficheiro

/**
 * Tipos de alien, com os pontos que valem e a linha onde estão as suas
 * imagens no ficheiro invaders.png (as duas imagens de cada tipo estão lado a lado).
 */
enum class AlienType(val points: Int, val spriteRow: Int) {
    SQUID(30, 0),
    CRAB(20, 1),
    OCTOPUS(10, 2)
}

/** Alien com a posição do canto superior esquerdo e o seu tipo. */
data class Alien(val x: Int, val y: Int, val type: AlienType)

/** Desloca o alien (dx, dy) pixels. */
fun Alien.move(dx: Int, dy: Int): Alien = copy(x = x + dx, y = y + dy)

/** Cria um tiro a sair do centro da base do alien. */
fun Alien.shoot(): Shot =
    createAlienShot(x + (ALIEN_WIDTH - SHOT_WIDTH) / 2, y + ALIEN_HEIGHT)

/** Desenha o alien usando a imagem 'frame' (0 ou 1) do seu tipo. */
fun drawAlien(canvas: Canvas, alien: Alien, frame: Int) {
    val spriteX = frame * SPRITE_WIDTH
    val spriteY = alien.type.spriteRow * SPRITE_HEIGHT
    val image = "$SPRITES_FILE|$spriteX,$spriteY,$SPRITE_WIDTH,$SPRITE_HEIGHT"
    canvas.drawImage(image, alien.x, alien.y, ALIEN_WIDTH, ALIEN_HEIGHT)
}
