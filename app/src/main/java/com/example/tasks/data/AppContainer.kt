package com.example.tasks.data

import android.content.Context

class AppContainer(context: Context) {

    private val database = TasksDatabase.getDatabase(context)

    val tasksRepository: TasksRepository by lazy {
        OfflineTasksRepository(database.taskDao(), context.dataStore)
    }
}
