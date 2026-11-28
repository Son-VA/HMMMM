package com.hmmmm.app.engine

data class GuideExampleTile(
    val letter: Char,
    val state: TileState,
)

data class GuideExampleRow(
    val tiles: List<GuideExampleTile>,
    val caption: String,
)

data class GameGuide(
    val modeId: String,
    val title: String,
    val tagline: String,
    val rules: List<String>,
    val examples: List<GuideExampleRow>,
    val tips: List<String> = emptyList(),
)

fun buildGameGuide(
    modeId: String,
    title: String,
    tagline: String,
    rules: List<String>,
    examples: List<GuideExampleRow>,
    tips: List<String> = emptyList(),
): GameGuide = GameGuide(
    modeId = modeId,
    title = title,
    tagline = tagline,
    rules = rules,
    examples = examples,
    tips = tips,
)

fun guideRow(
    word: String,
    vararg states: TileState,
    caption: String,
): GuideExampleRow {
    val upper = word.uppercase()
    require(upper.length == states.size) {
        "Word length (${upper.length}) must match states count (${states.size})"
    }
    return GuideExampleRow(
        tiles = upper.mapIndexed { idx, ch -> GuideExampleTile(ch, states[idx]) },
        caption = caption,
    )
}