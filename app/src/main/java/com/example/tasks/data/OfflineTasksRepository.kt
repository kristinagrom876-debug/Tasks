package com.example.tasks.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class OfflineTasksRepository(
    private val taskDao: TaskDao,
    private val dataStore: DataStore<Preferences>
) : TasksRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getTasksStream(): Flow<List<Task>> =
        combine(getSelectedDateStream(), getSortOrderStream()) { date, sortOrder ->
            date to sortOrder
        }.flatMapLatest { (date, sortOrder) ->
            when (sortOrder) {
                SortOrder.DATE_ASC -> taskDao.getTasksByDateAsc(date)
                SortOrder.DATE_DESC -> taskDao.getTasksByDateDesc(date)
                SortOrder.TITLE_ASC -> taskDao.getTasksByTitle(date)
            }
        }

    override fun getTaskStream(id: Int): Flow<Task?> = taskDao.getTask(id)

    override fun getSelectedDateStream(): Flow<String> = dataStore.data.map { preferences ->
        preferences[SELECTED_DATE_KEY] ?: LocalDate.now().toString()
    }

    override fun getSortOrderStream(): Flow<SortOrder> = dataStore.data.map { preferences ->
        SortOrder.fromValue(preferences[SORT_ORDER_KEY] ?: SortOrder.DATE_ASC.value)
    }

    override suspend fun insertTask(task: Task) = taskDao.insert(task)

    override suspend fun deleteTask(task: Task) = taskDao.delete(task)

    override suspend fun updateTask(task: Task) = taskDao.update(task)

    override suspend fun saveSelectedDate(date: String) {
        dataStore.edit { preferences ->
            preferences[SELECTED_DATE_KEY] = date
        }
    }

    override suspend fun saveSortOrder(sortOrder: SortOrder) {
        dataStore.edit { preferences ->
            preferences[SORT_ORDER_KEY] = sortOrder.value
        }
    }
}
