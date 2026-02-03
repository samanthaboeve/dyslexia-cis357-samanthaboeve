package edu.gvsu.cis.dyslexia

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AppViewModel : ViewModel() {
    val wordStock = listOf("helium", "oxygen", "hydrogen", "carbon", "nitrogen", "neon")
    private val _selectedWord = MutableStateFlow<String>("")
    val selectedWord = _selectedWord.asStateFlow()
    private val _letters = MutableStateFlow(listOf<Char?>())
    val letters = _letters.asStateFlow()
    private val _removedLetter = MutableStateFlow<Char?>(null)
    val removedLetter = _removedLetter.asStateFlow()

    init {
        selectNewWord()
    }

    fun selectNewWord() {
        _selectedWord.update { wordStock.random().uppercase() }
        _letters.update { _selectedWord.value.toCharArray().toList().shuffled() }
        _removedLetter.update { null }

    }

    fun removeLetterAt(pos: Int) {
        if (pos < 0 || pos >= letters.value.size) return
        _removedLetter.update { letters.value[pos] }
        _letters.update {
            it.mapIndexed { index, ch ->
                // Place a NULL at the desired pos
                if (index != pos) ch else null
            }
        }
    }

    fun unremoveLetter() {
        if (_removedLetter.value == null) return
        _letters.update {
            it.map { ch ->
                if (ch != null) ch else _removedLetter.value
            }
        }
        _removedLetter.update { null }

    }

    fun swapLetters(aPos: Int, bPos: Int) {
        if (aPos >= _letters.value.size || bPos >= _letters.value.size) return
        if (aPos == bPos) return
        val mutCopy = _letters.value.toMutableList()
        val temp = mutCopy[aPos]
        mutCopy[aPos] = mutCopy[bPos]
        mutCopy[bPos] = temp
        _letters.update { mutCopy }
    }
}