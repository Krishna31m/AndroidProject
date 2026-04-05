package com.ndhrw.di
import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.ndhrw.data.local.dao.*
import com.ndhrw.data.local.db.NDHRWDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): NDHRWDatabase =
        NDHRWDatabase.getInstance(ctx)

    @Provides @Singleton fun provideUserDao(db: NDHRWDatabase) = db.userDao()
    @Provides @Singleton fun provideRecordDao(db: NDHRWDatabase) = db.healthRecordDao()
    @Provides @Singleton fun provideVitalDao(db: NDHRWDatabase) = db.vitalDao()
    @Provides @Singleton fun provideMedDao(db: NDHRWDatabase) = db.medicationDao()
    @Provides @Singleton fun provideConsentDao(db: NDHRWDatabase) = db.consentDao()

    @Provides @Singleton fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    @Provides @Singleton fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
    @Provides @Singleton fun provideStorage(): FirebaseStorage = FirebaseStorage.getInstance()
}
