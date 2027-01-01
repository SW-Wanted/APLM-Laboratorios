package ao.co.isptec.aplm.notessync.data

import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable

// Linha a inserir: sem id, que é gerado pela base de dados (coluna identity)
@Serializable
data class NewNote(
    val title: String,
    val content: String,
    val timestamp: Long
)

class SupabaseNoteRepository {
    private val notesTable = supabase.postgrest["notes"]

    fun getAllNotes(): Flow<List<Note>> = flow {
        emit(fetchAll())
    }

    suspend fun fetchAll(): List<Note> =
        notesTable.select {
            order("timestamp", Order.DESCENDING)
        }.decodeList<Note>()

    suspend fun insert(note: Note): Note =
        notesTable.insert(NewNote(note.title, note.content, note.timestamp)) {
            select()
        }.decodeSingle<Note>()

    suspend fun delete(note: Note) {
        notesTable.delete {
            filter {
                eq("id", note.id)
            }
        }
    }
}
