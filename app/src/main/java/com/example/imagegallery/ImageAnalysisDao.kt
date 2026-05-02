package com.example.imagegallery

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ImageAnalysisDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalysis(result: AnalysisResult)

    @Query("SELECT * FROM analysis_results WHERE id = :id")
    suspend fun getAnalysis(id: String): AnalysisResult?
}
