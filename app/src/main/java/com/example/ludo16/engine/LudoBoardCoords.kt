package com.example.ludo16.engine

data class GridPoint(val col: Int, val row: Int)

object LudoBoardCoords {
    // 52-tile clockwise outer track (col 0..14, row 0..14)
    val outerTrack: List<GridPoint> = listOf(
        GridPoint(1,6), GridPoint(2,6), GridPoint(3,6), GridPoint(4,6), GridPoint(5,6),
        GridPoint(6,5), GridPoint(6,4), GridPoint(6,3), GridPoint(6,2), GridPoint(6,1), GridPoint(6,0),
        GridPoint(7,0), GridPoint(8,0),
        GridPoint(8,1), GridPoint(8,2), GridPoint(8,3), GridPoint(8,4), GridPoint(8,5),
        GridPoint(9,6), GridPoint(10,6), GridPoint(11,6), GridPoint(12,6), GridPoint(13,6), GridPoint(14,6),
        GridPoint(14,7), GridPoint(14,8),
        GridPoint(13,8), GridPoint(12,8), GridPoint(11,8), GridPoint(10,8), GridPoint(9,8),
        GridPoint(8,9), GridPoint(8,10), GridPoint(8,11), GridPoint(8,12), GridPoint(8,13), GridPoint(8,14),
        GridPoint(7,14), GridPoint(6,14),
        GridPoint(6,13), GridPoint(6,12), GridPoint(6,11), GridPoint(6,10), GridPoint(6,9),
        GridPoint(5,8), GridPoint(4,8), GridPoint(3,8), GridPoint(2,8), GridPoint(1,8), GridPoint(0,8),
        GridPoint(0,7), GridPoint(0,6)
    )

    // Star / Safe indices on the 52-tile outer track
    val safeTrackIndices = setOf(0, 8, 13, 21, 26, 34, 39, 47)

    val homeStretches: Map<PlayerColor, List<GridPoint>> = mapOf(
        PlayerColor.RED to (1..5).map { GridPoint(it, 7) },
        PlayerColor.GREEN to (1..5).map { GridPoint(7, it) },
        PlayerColor.YELLOW to (13 downTo 9).map { GridPoint(it, 7) },
        PlayerColor.BLUE to (13 downTo 9).map { GridPoint(7, it) }
    )

    val yardSlots: Map<PlayerColor, List<GridPoint>> = mapOf(
        PlayerColor.RED to listOf(GridPoint(2,2), GridPoint(3,2), GridPoint(2,3), GridPoint(3,3)),
        PlayerColor.GREEN to listOf(GridPoint(11,2), GridPoint(12,2), GridPoint(11,3), GridPoint(12,3)),
        PlayerColor.YELLOW to listOf(GridPoint(11,11), GridPoint(12,11), GridPoint(11,12), GridPoint(12,12)),
        PlayerColor.BLUE to listOf(GridPoint(2,11), GridPoint(3,11), GridPoint(2,12), GridPoint(3,12))
    )

    val homeCenter: Map<PlayerColor, GridPoint> = mapOf(
        PlayerColor.RED to GridPoint(6, 7),
        PlayerColor.GREEN to GridPoint(7, 6),
        PlayerColor.YELLOW to GridPoint(8, 7),
        PlayerColor.BLUE to GridPoint(7, 8)
    )

    fun toGlobalTrackIndex(color: PlayerColor, stepsMoved: Int): Int? =
        if (stepsMoved in 0..50) (color.startTrackOffset + stepsMoved) % 52 else null

    fun getGridPoint(token: Token): GridPoint = when {
        token.isInYard -> yardSlots.getValue(token.color)[token.id]
        token.stepsMoved in 0..50 -> outerTrack[toGlobalTrackIndex(token.color, token.stepsMoved)!!]
        token.stepsMoved in 51..55 -> homeStretches.getValue(token.color)[token.stepsMoved - 51]
        else -> homeCenter.getValue(token.color)
    }
}

