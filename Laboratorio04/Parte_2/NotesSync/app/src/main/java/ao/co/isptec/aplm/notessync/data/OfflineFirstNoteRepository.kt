package ao.co.isptec.aplm.notessync.data

import kotlinx.coroutines.flow.Flow

/**
 * Repositório offline-first: o Room é a fonte de dados da interface (cache local)
 * e o Supabase é a fonte de verdade remota, usada para actualizar a cache.
 */
class OfflineFirstNoteRepository(
    private val noteDao: NoteDao,
    private val remote: SupabaseNoteRepository
) {
    // 1. A interface lê sempre da base de dados local
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()

    // 2. Actualiza a cache com as notas mais recentes do Supabase
    suspend fun refresh() {
        noteDao.replaceAll(remote.fetchAll())
    }

    // 3. Escreve primeiro no Supabase e guarda na cache a linha criada (com o id remoto)
    suspend fun insert(note: Note) {
        val created = remote.insert(note)
        noteDao.insertNote(created)
    }

    suspend fun delete(note: Note) {
        remote.delete(note)
        noteDao.deleteNote(note)
    }
}
