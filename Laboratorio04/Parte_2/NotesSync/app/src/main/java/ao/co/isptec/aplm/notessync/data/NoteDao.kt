package ao.co.isptec.aplm.notessync.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<Note>)

    @Query("DELETE FROM notes")
    suspend fun deleteAll()

    // Substitui a cache pelo conteúdo remoto numa única transacção
    @Transaction
    suspend fun replaceAll(notes: List<Note>) {
        deleteAll()
        insertAll(notes)
    }

    @Delete
    suspend fun deleteNote(note: Note)
}
