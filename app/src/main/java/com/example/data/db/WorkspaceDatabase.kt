package com.example.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "workspace_artifacts")
data class WorkspaceArtifact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // "logo", "website", "code", "branding", "chat", "spreadsheet"
    val content: String,
    val extraData: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface WorkspaceDao {
    @Query("SELECT * FROM workspace_artifacts ORDER BY timestamp DESC")
    fun getAllArtifacts(): Flow<List<WorkspaceArtifact>>

    @Query("SELECT * FROM workspace_artifacts WHERE type = :type ORDER BY timestamp DESC")
    fun getArtifactsByType(type: String): Flow<List<WorkspaceArtifact>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtifact(artifact: WorkspaceArtifact): Long

    @Query("DELETE FROM workspace_artifacts WHERE id = :id")
    suspend fun deleteArtifactById(id: Int)

    @Query("DELETE FROM workspace_artifacts")
    suspend fun clearAllArtifacts()
}

@Database(entities = [WorkspaceArtifact::class], version = 1, exportSchema = false)
abstract class WorkspaceDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao

    companion object {
        @Volatile
        private var INSTANCE: WorkspaceDatabase? = null

        fun getDatabase(context: Context): WorkspaceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WorkspaceDatabase::class.java,
                    "workspace_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
