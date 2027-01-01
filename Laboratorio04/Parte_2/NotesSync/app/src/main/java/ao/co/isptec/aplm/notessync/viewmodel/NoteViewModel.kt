package ao.co.isptec.aplm.notessync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.notessync.data.Note
import ao.co.isptec.aplm.notessync.data.NoteDatabase
import ao.co.isptec.aplm.notessync.data.OfflineFirstNoteRepository
import ao.co.isptec.aplm.notessync.data.SupabaseNoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = OfflineFirstNoteRepository(
        NoteDatabase.getDatabase(application).noteDao(),
        SupabaseNoteRepository()
    )

    // Observa a cache local: actualiza-se sozinha quando o Room muda
    val allNotes: StateFlow<List<Note>> = repository.allNotes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _noteTitle = MutableStateFlow("")
    val noteTitle: StateFlow<String> = _noteTitle

    private val _noteContent = MutableStateFlow("")
    val noteContent: StateFlow<String> = _noteContent

    private val _status = MutableStateFlow("")
    val status: StateFlow<String> = _status

    init {
        refresh()
    }

    fun updateTitle(title: String) {
        _noteTitle.value = title
    }

    fun updateContent(content: String) {
        _noteContent.value = content
    }

    fun refresh() {
        viewModelScope.launch {
            _status.value = try {
                repository.refresh()
                "Sincronizado com o Supabase"
            } catch (e: Exception) {
                "Sem ligação: a mostrar a cache local"
            }
        }
    }

    fun saveNote() {
        val title = noteTitle.value
        val content = noteContent.value

        if (title.isNotBlank() || content.isNotBlank()) {
            viewModelScope.launch {
                try {
                    repository.insert(Note(title = title, content = content))
                    _noteTitle.value = ""
                    _noteContent.value = ""
                    _status.value = "Nota guardada no Supabase e na cache"
                } catch (e: Exception) {
                    _status.value = "Sem ligação: a nota não foi guardada"
                }
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            try {
                repository.delete(note)
                _status.value = "Nota apagada"
            } catch (e: Exception) {
                _status.value = "Sem ligação: a nota não foi apagada"
            }
        }
    }
}
