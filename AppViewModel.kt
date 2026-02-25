package edu.gvsu.cis.dyslexia

import androidx.compose.ui.graphics.Color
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

    data class WordRecord(val secretWord: String, val points: Int = 0, val moves: Int = 0,
                          val seconds: Long = 0L)

    private val _gameHistory = MutableStateFlow(listOf<WordRecord>())
    val gameHistory = _gameHistory.asStateFlow()


    private val _wordLengthRange = MutableStateFlow(3..15)
    val wordLengthRange = _wordLengthRange.asStateFlow()


    fun setWordLengthRange(range: IntRange) {
        _wordLengthRange.value = range
    }

    // Setting the default background color to light pink
    private val _letterBgColor = MutableStateFlow(Color(0xFFFFC0CB))
    val letterBgColor = _letterBgColor.asStateFlow()

    fun setLetterBgColor(r: Float, g: Float, b: Float) {
        _letterBgColor.value = Color(r, g, b)
    }

    init {
        selectNewWord()
    }

    fun selectNewWord() {

        // Making sure the new word is in the chosen word length range
        val range = _wordLengthRange.value
        val filteredWords = wordStock.filter { it.length in range }

        val newWord = filteredWords.random().uppercase()
        _selectedWord.value = newWord
        _letters.value = newWord.map { char -> Letter(char, letterScore[char] ?: 1) }.shuffled()


        _removedLetter.value = null
        _wordMoveCount.value = 0
        _startTimeMillis = System.currentTimeMillis()
        _solved.value = false

        // Record incomplete previous word
        if (!_solved.value && _selectedWord.value.isNotEmpty()) {
            val elapsedTime = (System.currentTimeMillis() - _startTimeMillis) / 1000
            _gameHistory.update {
                it + WordRecord(_selectedWord.value, 0, _wordMoveCount.value, elapsedTime)
            }
        }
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

            // Recording game history as complete
            _gameHistory.update {
                it + WordRecord(selectedWord.value,wordScore,
                    _wordMoveCount.value,solvedTime/1000)
            }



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

    fun sortByWord() {
        _gameHistory.update {
            it.sortedBy { it.secretWord }
        }
    }
    fun sortByPoints() {
        _gameHistory.update {
            it.sortedBy { it.points }
        }
    }
    fun sortByMoves() {
        _gameHistory.update {
            it.sortedByDescending { it.moves }
        }
    }
    fun sortByTime() {
        _gameHistory.update {
            it.sortedByDescending { it.seconds }
        }
    }

}
