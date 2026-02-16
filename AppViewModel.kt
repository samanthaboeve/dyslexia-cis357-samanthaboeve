package edu.gvsu.cis.dyslexia

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AppViewModel : ViewModel() {
    val wordStock = listOf("piano", "violin", "viola", "cello", "bass", "guitar", "ukulele",
        "mandolin", "banjo", "harp", "flute", "piccolo", "oboe", "clarinet", "bassoon", "saxophone",
        "trumpet", "trombone", "tuba", "horn", "accordion", "harmonica", "organ", "xylophone",
        "marimba", "vibraphone", "timpani", "snare", "cymbals", "bongos")
    private val _selectedWord = MutableStateFlow<String>("")
    val selectedWord = _selectedWord.asStateFlow()

    // Variables to track the number of moves
    private val _wordMoveCount = MutableStateFlow(0)
    val moveCount = _wordMoveCount.asStateFlow()

    // Variables to track the score of the game
    private val _score = MutableStateFlow(0)
    val score = _score.asStateFlow()

    private var remLetOriginalPos: Int? = null
    private val _letters = MutableStateFlow(listOf<Letter?>())
    val letters = _letters.asStateFlow()
    private val _removedLetter = MutableStateFlow<Letter?>(null)
    val removedLetter = _removedLetter.asStateFlow()

    // Variables to track the time
    private var _startTimeMillis: Long = 0L
    private val _totalTime = MutableStateFlow(0L)
    val totalTime = _totalTime.asStateFlow()

    // Variable to use in the wordSolved function
    private val _solved = MutableStateFlow(false)
    val solved = _solved.asStateFlow()

    val letterScore = mapOf('A' to 1, 'B' to 3, 'C' to 2, 'D' to 4,'E' to 1, 'F' to 3, 'G' to 1,
        'H' to 2,'I' to 1, 'J' to 3, 'K' to 1, 'L' to 4,'M' to 1, 'N' to 3, 'O' to 1, 'P' to 4,
        'Q' to 2, 'R' to 3, 'S' to 1, 'T' to 4,'U' to 1, 'V' to 3, 'W' to 1, 'X' to 4,
        'Y' to 3, 'Z' to 2)

    data class Letter(val character: Char = '#', val point: Int = 1)

    init {
        selectNewWord()
    }

    fun selectNewWord() {
        val newWord = wordStock.random().uppercase()
        _selectedWord.value = newWord
        _letters.value = newWord.map {char -> Letter(char, letterScore[char] ?:
        1)}.shuffled()
        // Updating the move count and time of the game
        _removedLetter.value =  null
        _wordMoveCount.value = 0
        _startTimeMillis = System.currentTimeMillis()
        _solved.value = false

    }

    fun removeLetterAt(pos: Int) {
        if (pos < 0 || pos >= letters.value.size) return
        val currentList = _letters.value.toMutableList()
        val letter = currentList[pos] ?: return
        _removedLetter.value = letter
        remLetOriginalPos = pos
        currentList[pos] = null
        _letters.value = currentList

    }

    fun unremoveLetter() {
        val letter = _removedLetter.value ?: return
        val originalPos = remLetOriginalPos ?: return

        val currentList = _letters.value.toMutableList()
        val nullIndex = currentList.indexOf(null)

        if (nullIndex == -1) return

        if (nullIndex != originalPos) {
            _wordMoveCount.value += 1
        }

        currentList[nullIndex] = letter
        _letters.value = currentList

        _removedLetter.value = null

        if (wordSolved()) {

            // Calculating the time
            val solvedTime = System.currentTimeMillis() - _startTimeMillis
            _totalTime.value = solvedTime


            // Tracking the score of the game
            val wordScore = _letters.value
                .filterNotNull()
                .sumOf { it.point }

            _score.value += wordScore
            _solved.value = true
        }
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

    // Function to tell when a word has been solved
    fun wordSolved(): Boolean {
        return _letters.value.map { it?.character ?: "" }.joinToString("") == _selectedWord.value
    }
}

