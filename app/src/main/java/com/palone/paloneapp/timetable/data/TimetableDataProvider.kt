package com.palone.paloneapp.timetable.data

import android.util.Log
import com.palone.paloneapp.timetable.data.models.TimetableData
import com.palone.paloneapp.timetable.domain.timetableDataManager.TimetableDataManager
import com.palone.paloneapp.utils.timetableDataResponseToListOfTimetableDataParser.TimetableDataResponseToListOfTimetableDataParserInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class TimetableDataProvider {
    suspend fun getTimetableData(
        filePath: String,
        timetableDataManager: TimetableDataManager,
        timetableDataParser: TimetableDataResponseToListOfTimetableDataParserInterface
    ): Flow<List<TimetableData>> =
        flow {
            emit(timetableDataManager.getTimetableDataFromLocalJsonFile(filePath, "latest_timetable_data.json"))
            try {
                val remote = TimetableRemoteDataProvider()
                val version = remote.resolveTimetableVersion()
                if (version == null) {
                    Log.e("Timetable", "Nie udało się ustalić wersji planu")
                    return@flow
                }
                val data = remote.getRemoteTimetableData(timetableDataParser, version)
                if (data.isNotEmpty()) {
                    timetableDataManager.saveTimetableDataToLocalJsonFile(data, filePath, "latest_timetable_data.json")
                    emit(timetableDataManager.getTimetableDataFromLocalJsonFile(filePath, "latest_timetable_data.json"))
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Timetable", "Refresh failed", e)
            }
        }
}
