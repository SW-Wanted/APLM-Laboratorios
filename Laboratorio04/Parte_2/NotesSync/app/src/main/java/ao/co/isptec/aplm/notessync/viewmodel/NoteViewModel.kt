package ao.co.isptec.aplm.notessync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.notessync.data.Note
import ao.co.isptec.aplm.notessync.data.SupabaseNoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SupabaseNoteRepository()

    private val _allNotes = MutableStateFlow<List<Note>>(emptyList())
    val allNotes: StateFlow<List<Note>> = _allNotes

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

    // A consulta remota emite uma só vez: a lista é recarregada após cada operação
    fun refresh() {
        viewModelScope.launch {
            try {
                _allNotes.value = repository.fetchAll()
                _status.value = "Sincronizado com o Supabase"
            } catch (e: Exception) {
                _status.value = "Erro de ligação: ${e.message}"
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
                    refresh()
                } catch (e: Exception) {
                    _status.value = "Erro ao guardar: ${e.message}"
                }
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            try {
                repository.delete(note)
                refresh()
            } catch (e: Exception) {
                _status.value = "Erro ao apagar: ${e.message}"
            }
        }
    }
}
