package skill.template
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "records") // technical-literal: sql
data class AppRecord(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String, val body: String)
@Dao
interface RecordDao {
    @Query("SELECT * FROM records ORDER BY id DESC") fun observe(): Flow<List<AppRecord>> // technical-literal: sql
    @Insert suspend fun insert(row: AppRecord): Long
    @Query("DELETE FROM records WHERE id = :id") suspend fun delete(id: Long) // technical-literal: sql
}
@Database(entities = [AppRecord::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() { abstract fun recordDao(): RecordDao }
