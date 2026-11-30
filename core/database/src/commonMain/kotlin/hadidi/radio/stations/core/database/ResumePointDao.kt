package hadidi.radio.stations.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ResumePointDao {

    /** Emits again after every write, so that the screens follow the progress of the listener. */
    @Query("SELECT * FROM resume_points")
    fun observeAll(): Flow<List<ResumePointEntity>>

    @Query("SELECT * FROM resume_points WHERE episode_id = :episodeId")
    suspend fun find(episodeId: String): ResumePointEntity?

    @Upsert
    suspend fun upsert(resumePoint: ResumePointEntity)

    @Query("DELETE FROM resume_points WHERE episode_id = :episodeId")
    suspend fun delete(episodeId: String)

    /** Keeps the table small: only the [count] most recently updated rows survive. */
    @Query(
        "DELETE FROM resume_points WHERE episode_id NOT IN " +
            "(SELECT episode_id FROM resume_points ORDER BY updated_at_millis DESC LIMIT :count)",
    )
    suspend fun keepMostRecent(count: Int)
}
