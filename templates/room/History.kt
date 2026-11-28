package skill.template
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Entity(tableName = "history") // technical-literal: sql
data class History(@PrimaryKey(autoGenerate = true) val id: Long = 0, val expression: String, val result: String)
@Dao
interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY id DESC") fun observe(): Flow<List<History>> // technical-literal: sql
    @Insert suspend fun insert(row: History): Long
    @Query("DELETE FROM history WHERE id = :id") suspend fun delete(id: Long) // technical-literal: sql
}
@Database(entities = [History::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() { abstract fun historyDao(): HistoryDao }
