package com.example.replit_smish

/**
 * Kotlin port of the classic Porter stemming algorithm (Porter, 1980).
 * Mirrors nltk.stem.PorterStemmer, which was used when training the TF-IDF
 * vocabulary in Colab — this MUST stay in sync with that preprocessing or
 * words won't map to the same vocabulary entries the model was trained on.
 */
class PorterStemmer {
    private var b = CharArray(64)
    private var k = 0
    private var j = 0

    private fun cons(idx: Int): Boolean = when (b[idx]) {
        'a', 'e', 'i', 'o', 'u' -> false
        'y' -> if (idx == 0) true else !cons(idx - 1)
        else -> true
    }

    private fun m(): Int {
        var n = 0
        var idx = 0
        while (idx <= j && cons(idx)) idx++
        if (idx > j) return n
        idx++
        while (true) {
            while (idx <= j && !cons(idx)) idx++
            if (idx > j) return n
            idx++
            n++
            while (idx <= j && cons(idx)) idx++
            if (idx > j) return n
            idx++
        }
    }

    private fun vowelinstem(): Boolean {
        for (idx in 0..j) if (!cons(idx)) return true
        return false
    }

    private fun doublec(idx: Int): Boolean =
        idx >= 1 && b[idx] == b[idx - 1] && cons(idx)

    private fun cvc(idx: Int): Boolean {
        if (idx < 2 || !cons(idx) || cons(idx - 1) || !cons(idx - 2)) return false
        val ch = b[idx]
        return ch != 'w' && ch != 'x' && ch != 'y'
    }

    private fun ends(s: String): Boolean {
        val l = s.length
        val n = k - l + 1
        if (n < 0) return false
        for (idx in 0 until l) if (b[n + idx] != s[idx]) return false
        j = k - l
        return true
    }

    private fun setto(s: String) {
        for (idx in s.indices) b[j + 1 + idx] = s[idx]
        k = j + s.length
    }

    private fun r(s: String) {
        if (m() > 0) setto(s)
    }

    private fun step1() {
        if (b[k] == 's') {
            if (ends("sses")) k -= 2
            else if (ends("ies")) setto("i")
            else if (k >= 1 && b[k - 1] != 's') k--
        }
        if (ends("eed")) {
            if (m() > 0) k--
        } else if ((ends("ed") || ends("ing")) && vowelinstem()) {
            k = j
            if (ends("at")) setto("ate")
            else if (ends("bl")) setto("ble")
            else if (ends("iz")) setto("ize")
            else if (doublec(k)) {
                val ch = b[k]
                k--
                if (ch == 'l' || ch == 's' || ch == 'z') k++
            } else if (m() == 1 && cvc(k)) setto("e")
        }
    }

    private fun step2() {
        if (ends("y") && vowelinstem()) b[k] = 'i'
    }

    private fun step3() {
        if (k == 0 || b[k - 1] !in "acelost") return
        when {
            ends("ational") -> r("ate")
            ends("tional") -> r("tion")
            ends("enci") -> r("ence")
            ends("anci") -> r("ance")
            ends("izer") -> r("ize")
            ends("bli") -> r("ble")
            ends("alli") -> r("al")
            ends("entli") -> r("ent")
            ends("eli") -> r("e")
            ends("ousli") -> r("ous")
            ends("ization") -> r("ize")
            ends("ation") -> r("ate")
            ends("ator") -> r("ate")
            ends("alism") -> r("al")
            ends("iveness") -> r("ive")
            ends("fulness") -> r("ful")
            ends("ousness") -> r("ous")
            ends("aliti") -> r("al")
            ends("iviti") -> r("ive")
            ends("biliti") -> r("ble")
            ends("logi") -> r("log")
        }
    }

    private fun step4() {
        if (k == 0) return
        when {
            ends("icate") -> r("ic")
            ends("ative") -> r("")
            ends("alize") -> r("al")
            ends("iciti") -> r("ic")
            ends("ical") -> r("ic")
            ends("ful") -> r("")
            ends("ness") -> r("")
        }
    }

    private fun step5() {
        if (k == 0) return
        val matched = when {
            ends("al") -> true
            ends("ance") -> true
            ends("ence") -> true
            ends("er") -> true
            ends("ic") -> true
            ends("able") -> true
            ends("ible") -> true
            ends("ant") -> true
            ends("ement") -> true
            ends("ment") -> true
            ends("ent") -> true
            ends("ion") -> j >= 0 && (b[j] == 's' || b[j] == 't')
            ends("ou") -> true
            ends("ism") -> true
            ends("ate") -> true
            ends("iti") -> true
            ends("ous") -> true
            ends("ive") -> true
            ends("ize") -> true
            else -> false
        }
        if (matched && m() > 1) k = j
    }

    private fun step6() {
        j = k
        if (b[k] == 'e') {
            val a = m()
            if (a > 1 || (a == 1 && !cvc(k - 1))) k--
        }
        if (b[k] == 'l' && doublec(k) && m() > 1) k--
    }

    fun stem(word: String): String {
        if (word.length <= 2) return word
        if (b.size < word.length + 10) b = CharArray(word.length + 10)
        for (idx in word.indices) b[idx] = word[idx]
        k = word.length - 1

        step1(); step2(); step3(); step4(); step5(); step6()

        return String(b, 0, k + 1)
    }
}