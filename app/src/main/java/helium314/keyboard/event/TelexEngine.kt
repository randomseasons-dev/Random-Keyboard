// SPDX-License-Identifier: GPL-3.0-only

package helium314.keyboard.event

/**
 * Vietnamese Telex for a single word.
 *
 * Tone marks go where modern spelling puts them (hoà, thuý, thuỵ), and mark and tone keys work
 * right after the vowel or anywhere later in the word (tieesng and tieengs both give tiếng).
 * When the letters stop looking like a Vietnamese syllable, the word goes back to the keys that
 * were typed, so "user" or "next" can be written without switching language.
 */
class TelexEngine {
    /** The word as it should be displayed. */
    var text = ""
        private set

    /** The keys behind [text], used to restore words that turn out not to be Vietnamese. */
    private var keys = ""

    /** Set once a mark was undone by repeating its key, or the word was restored: letters stay as typed. */
    private var plain = false

    fun reset() = setText("")

    /** Continue from text that is already written, without interpreting it as Telex keys. */
    fun setText(newText: String) {
        text = newText
        keys = newText
        plain = false
    }

    fun deleteLast() {
        if (text.isNotEmpty())
            setText(text.substring(0, text.offsetByCodePoints(text.length, -1)))
    }

    fun type(key: Char) {
        keys += key
        if (plain) {
            text += key
            return
        }
        val word = Syllable.parse(text)
        if (word == null) {
            text += key
            return
        }
        when (val result = word.applyKey(key.lowercaseChar())) {
            Result.NotAMark -> append(key)
            Result.Undone -> {
                // ww gives w if the ư did not come from a typed u
                val wasLoneW = key.lowercaseChar() == 'w' && keys.none { it.lowercaseChar() in "uư" }
                val repeated = keys.length > 1 && keys[keys.length - 2].lowercaseChar() == key.lowercaseChar()
                text = when {
                    wasLoneW -> keys.dropLast(1)
                    repeated -> word.render() + key // tesst gives test
                    else -> keys // tests is just that
                }
                plain = true
            }
            Result.Applied -> text = word.render()
        }
    }

    private fun append(key: Char) {
        // a w that has no vowel to change stands for ư
        val letter = when (key) { 'w' -> 'ư'; 'W' -> 'Ư'; else -> key }
        val appended = Syllable.parse(text + letter)
        if (appended != null) {
            text = appended.render()
            return
        }
        // Abbreviations like đc and đt have no vowel and are meant to keep their đ.
        val keepsMarks = text.none { it.lowercaseChar() in ALL_VOWELS }
        if (keepsMarks) {
            text += key
        } else {
            text = keys
            plain = true
        }
    }

    private enum class Result { Applied, Undone, NotAMark }

    /**
     * A word split into letters without tone, plus the tone. Only exists for words that are,
     * or can still become, a Vietnamese syllable.
     */
    private class Syllable private constructor(
        private val letters: CharArray, // lower case, with marks (ă â đ ê ô ơ ư) but without tone
        private val upper: BooleanArray,
        private var tone: Int
    ) {
        private var onset = 0 // number of letters before the vowels
        private var codaStart = 0

        private val vowels get() = String(letters, onset, codaStart - onset)
        private val coda get() = String(letters, codaStart, letters.size - codaStart)

        fun applyKey(key: Char): Result = when (key) {
            in TONE_KEYS -> applyTone(TONE_KEYS.indexOf(key))
            'd' -> applyD()
            'a', 'e', 'o' -> applyCircumflex(key)
            'w' -> applyW()
            else -> Result.NotAMark
        }

        private fun applyTone(newTone: Int): Result {
            if (vowels.isEmpty() || (newTone == 0 && tone == 0)) return Result.NotAMark
            if (newTone == tone) {
                tone = 0
                return Result.Undone
            }
            if (!toneFitsCoda(newTone, coda)) return Result.NotAMark
            tone = newTone
            return Result.Applied
        }

        private fun applyD(): Result = when {
            onset != 1 -> Result.NotAMark
            letters[0] == 'd' -> {
                letters[0] = 'đ'
                Result.Applied
            }
            letters[0] == 'đ' -> {
                letters[0] = 'd'
                Result.Undone
            }
            else -> Result.NotAMark
        }

        private fun applyCircumflex(key: Char): Result {
            val marked = when (key) { 'a' -> 'â'; 'e' -> 'ê'; else -> 'ô' }
            if (marked in vowels) {
                replaceVowels(vowels.replace(marked, key))
                return Result.Undone
            }
            val candidate = when (key) {
                'a' -> vowels.replace('ă', 'a').replaceFirst('a', marked)
                'e' -> vowels.replaceFirst('e', marked)
                else -> vowels.replace("ươ", "uo").replace("ưo", "uo").replace('ơ', 'o').replaceFirst('o', marked)
            }
            return tryVowels(candidate)
        }

        private fun applyW(): Result {
            if (vowels.isEmpty()) return Result.NotAMark
            val old = vowels
            val simple = old.replace('ô', 'o').replace('â', 'a')
            val new = when {
                "uo" in simple || "ưo" in simple || "uơ" in simple ->
                    if (coda.isEmpty() && simple == "uo" && String(letters, 0, onset) in ONSETS_WITH_UO_HORN) "uơ"
                    else simple.replace("uo", "ươ").replace("ưo", "ươ").replace("uơ", "ươ")
                "ươ" in simple -> null
                simple == "oa" -> "oă"
                simple == "ua" -> "ưa"
                'ă' in simple || 'ơ' in simple || 'ư' in simple -> null
                'u' in simple -> simple.replaceFirst('u', 'ư')
                'o' in simple -> simple.replaceFirst('o', 'ơ')
                'a' in simple -> simple.replaceFirst('a', 'ă')
                else -> return Result.NotAMark
            }
            if (new == null) {
                replaceVowels(simple.replace('ă', 'a').replace('ơ', 'o').replace('ư', 'u'))
                return Result.Undone
            }
            return tryVowels(new)
        }

        private fun tryVowels(new: String): Result {
            if (new == vowels || !vowelsFit(new, coda)) return Result.NotAMark
            replaceVowels(new)
            return Result.Applied
        }

        private fun replaceVowels(new: String) = new.forEachIndexed { i, c -> letters[onset + i] = c }

        fun render(): String {
            val toneAt = if (tone == 0) -1 else onset + tonePosition()
            return buildString {
                for (i in letters.indices) {
                    val c = if (i == toneAt) VOWELS_BY_TONE[tone][VOWELS_BY_TONE[0].indexOf(letters[i])] else letters[i]
                    append(if (upper[i]) c.uppercaseChar() else c)
                }
            }
        }

        private fun tonePosition(): Int {
            val v = vowels
            val marked = v.indexOfLast { it in "ăâêôơ" }
            return when {
                marked >= 0 -> marked
                'ư' in v -> v.indexOf('ư')
                v.length == 1 -> 0
                coda.isNotEmpty() -> v.length - 1
                v.length == 3 -> 1
                v in TONE_ON_SECOND_VOWEL -> 1
                else -> 0
            }
        }

        companion object {
            /** Returns null if [word] can't be the start of a Vietnamese syllable. */
            fun parse(word: String): Syllable? {
                val letters = CharArray(word.length)
                val upper = BooleanArray(word.length)
                var tone = 0
                for (i in word.indices) {
                    val c = word[i].lowercaseChar()
                    upper[i] = word[i].isUpperCase()
                    val toneOfLetter = VOWELS_BY_TONE.indexOfFirst { c in it }
                    if (toneOfLetter > 0) {
                        if (tone != 0) return null
                        tone = toneOfLetter
                        letters[i] = VOWELS_BY_TONE[0][VOWELS_BY_TONE[toneOfLetter].indexOf(c)]
                    } else {
                        letters[i] = c
                    }
                }
                val syllable = Syllable(letters, upper, tone)
                return if (syllable.split()) syllable else null
            }
        }

        /** Finds onset, vowels and coda. Returns false if they don't fit together. */
        private fun split(): Boolean {
            val all = String(letters)
            onset = all.indexOfFirst { it in PLAIN_VOWELS }.let { if (it < 0) all.length else it }
            // the u in qu and the i in gi belong to the consonant if another vowel follows
            if ((all.startsWith("qu") || all.startsWith("gi")) && all.length > 2 && all[2] in PLAIN_VOWELS) onset = 2
            codaStart = (onset until all.length).firstOrNull { all[it] !in PLAIN_VOWELS } ?: all.length
            if (all.substring(0, onset) !in ONSETS) return false
            if (onset == 1 && all[0] == 'q' && vowels != "u") return onset == all.length
            if (vowels.isEmpty()) return coda.isEmpty()
            // uơ only exists at the end of a word, elsewhere it is ươ
            if (vowels.startsWith("uơ") && all.length > onset + 2) letters[onset] = 'ư'
            return vowelsFit(vowels, coda) && toneFitsCoda(tone, coda)
        }
    }

    private companion object {
        val VOWELS_BY_TONE = arrayOf(
            "aăâeêioôơuưy",
            "áắấéếíóốớúứý",
            "àằầèềìòồờùừỳ",
            "ảẳẩẻểỉỏổởủửỷ",
            "ãẵẫẽễĩõỗỡũữỹ",
            "ạặậẹệịọộợụựỵ"
        )
        val PLAIN_VOWELS = VOWELS_BY_TONE[0]
        val ALL_VOWELS = VOWELS_BY_TONE.joinToString("")
        const val TONE_KEYS = "zsfrxj" // same order as VOWELS_BY_TONE

        fun setOfWords(words: String) = words.split(' ').toHashSet()

        val ONSETS = setOfWords("b c ch d đ g gh gi h k kh l m n ng ngh nh p ph q qu r s t th tr v x") + ""
        val ONSETS_WITH_UO_HORN = setOfWords("h th kh") + ""

        // Includes forms that only appear while typing, like ie before iê.
        val VOWELS_WITH_OPTIONAL_CODA = setOfWords(
            "a ă â e ê i ie iê o ô ơ oa oă oe oo u ư ua uâ ue uê uo uô ưo ươ uy uye uyê y ye yê"
        )
        val VOWELS_WITHOUT_CODA = setOfWords(
            "ai ao au âu ay ây eo eu êu ia ieu iêu iu oai oao oay oeo oi ôi ơi uơ ưa uay uây ui ưi uoi uôi " +
                "ươi ưoi uou ươu ưou uu ưu uya uyu yeu yêu"
        )
        val CODAS = setOfWords("c ch m n ng nh p t")
        val VOWELS_BEFORE_CH_NH = setOfWords("a e ê i oa ue uê uy y")
        val TONE_ON_SECOND_VOWEL = setOfWords("oa oe uy ue uo ie ye")

        fun vowelsFit(vowels: String, coda: String): Boolean = when (coda) {
            "" -> vowels in VOWELS_WITH_OPTIONAL_CODA || vowels in VOWELS_WITHOUT_CODA
            "ch", "nh" -> vowels in VOWELS_BEFORE_CH_NH
            "ng" -> vowels in VOWELS_WITH_OPTIONAL_CODA && vowels != "i" && vowels != "y"
            "k" -> vowels == "a" || vowels == "ă" // Đắk Lắk
            else -> coda in CODAS && vowels in VOWELS_WITH_OPTIONAL_CODA
        }

        // syllables that end in a stop only take sắc and nặng
        fun toneFitsCoda(tone: Int, coda: String): Boolean =
            tone == 0 || tone == 1 || tone == 5 || coda !in setOf("c", "ch", "p", "t", "k")
    }
}
