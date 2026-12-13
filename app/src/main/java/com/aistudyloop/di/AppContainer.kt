package com.aistudyloop.di

import android.content.Context
import com.aistudyloop.BuildConfig
import com.aistudyloop.application.StudyLoopService
import com.aistudyloop.data.file.AttachmentReader
import com.aistudyloop.data.local.RoomStudyRepository
import com.aistudyloop.data.local.StudyDatabase
import com.aistudyloop.data.remote.RemoteStudyTutor
import com.aistudyloop.data.remote.StudyApi
import com.aistudyloop.reminder.ReminderScheduler

/** Wires the app together once per process. The only place that knows concrete implementations. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database by lazy { StudyDatabase.create(appContext) }

    val studyLoopService by lazy {
        StudyLoopService(RoomStudyRepository(database), RemoteStudyTutor(StudyApi.create(BuildConfig.API_BASE_URL)))
    }
    val attachmentReader by lazy { AttachmentReader(appContext.contentResolver) }
    val reminderScheduler by lazy { ReminderScheduler(appContext) }
}
