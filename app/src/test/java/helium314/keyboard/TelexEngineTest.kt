// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard

import helium314.keyboard.event.TelexEngine
import java.io.File
import java.text.Normalizer
import kotlin.test.Test
import kotlin.test.assertEquals

class TelexEngineTest {
    private fun type(keys: String) = TelexEngine().also { engine -> keys.forEach(engine::type) }.text

    private fun check(vararg expected: Pair<String, String>) =
        assertEquals(expected.toMap(), expected.associate { it.first to type(it.first) })

    @Test fun modernTonePlacement() = check(
        "hoaf" to "hoà", "thuys" to "thuý", "thuyj" to "thuỵ", "khoer" to "khoẻ", "hoafn" to "hoàn",
        "quys" to "quý", "muaf" to "mùa", "cuar" to "của", "giaf" to "già", "gif" to "gì", "khuyur" to "khuỷu"
    )

    @Test fun freeTonePlacement() = check(
        "tieengs" to "tiếng", "tieesng" to "tiếng", "tiengse" to "tiếng", "dduwowngf" to "đường",
        "duongdwf" to "đường", "nguoiwf" to "người", "vieetj" to "việt", "vietej" to "việt", "didf" to "đì"
    )

    @Test fun horns() = check(
        "thuowr" to "thuở", "thuowng" to "thương", "huowu" to "hươu", "tuwf" to "từ", "tw" to "tư",
        "muwa" to "mưa", "giuwax" to "giữa", "quow" to "quơ", "hoawcj" to "hoặc"
    )

    @Test fun changeAndRemoveMarks() = check(
        "asf" to "à", "asz" to "a", "ass" to "as", "aaa" to "aa", "ddd" to "dd", "ww" to "w", "tesst" to "test"
    )

    @Test fun keepCase() = check("DDuwowngf" to "Đường", "TIEENGS" to "TIẾNG", "Ddaf" to "Đà")

    @Test fun otherWordsStayAsTyped() = check(
        "next" to "next", "windows" to "windows", "wifi" to "wifi", "facebook" to "facebook", "google" to "google",
        "tests" to "tests", "banana" to "banana", "email" to "email", "class" to "class", "ddc" to "đc"
    )

    @Test fun deleteRemovesWhatIsVisible() {
        val engine = TelexEngine()
        "tieengs".forEach(engine::type)
        engine.deleteLast()
        assertEquals("tiến", engine.text)
        "f".forEach(engine::type)
        assertEquals("tiền", engine.text)
    }

    @Test fun existingTextIsNotReinterpreted() {
        val engine = TelexEngine()
        engine.setText("as")
        assertEquals("as", engine.text)
        engine.setText("tiêng")
        engine.type('s')
        assertEquals("tiếng", engine.text)
    }

    /** Every common syllable, with marks typed right after the letter, at the end, and mixed. */
    @Test fun allCommonSyllables() {
        val failures = File("src/test/resources/vietnamese_syllables.txt").readLines().flatMap { syllable ->
            keysFor(syllable).filter { type(it) != syllable }.map { "$syllable: $it -> ${type(it)}" }
        }
        assertEquals(emptyList(), failures)
    }

    private fun keysFor(syllable: String): Set<String> {
        val toneKeys = mapOf('\u0301' to "s", '\u0300' to "f", '\u0309' to "r", '\u0303' to "x", '\u0323' to "j")
        val letters = mutableListOf<String>()
        val marks = mutableListOf<String>()
        var tone = ""
        var tonedLetter = -1
        for (c in syllable) {
            if (c == 'đ') {
                letters += "d"
                marks += "d"
                continue
            }
            val parts = Normalizer.normalize(c.toString(), Normalizer.Form.NFD)
            letters += parts.take(1)
            var mark = ""
            for (part in parts.drop(1)) {
                val toneKey = toneKeys[part]
                if (toneKey != null) {
                    tone = toneKey
                    tonedLetter = letters.lastIndex
                } else {
                    mark = if (part == '\u0302') parts.take(1) else "w"
                }
            }
            marks += mark
        }
        val base = letters.joinToString("")
        val allMarks = marks.filter { it.isNotEmpty() }.distinct().joinToString("")
        return setOf(
            letters.indices.joinToString("") { letters[it] + marks[it] } + tone,
            letters.indices.joinToString("") { letters[it] + marks[it] + if (it == tonedLetter) tone else "" },
            base + allMarks + tone,
            base + tone + allMarks
        )
    }
}
