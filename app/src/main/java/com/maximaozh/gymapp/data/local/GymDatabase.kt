package com.maximaozh.gymapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.maximaozh.gymapp.data.local.dao.DictionaryDao
import com.maximaozh.gymapp.data.local.dao.MembershipDao
import com.maximaozh.gymapp.data.local.dao.ResetRequestDao
import com.maximaozh.gymapp.data.local.dao.UserDao
import com.maximaozh.gymapp.data.local.dao.VisitDao
import com.maximaozh.gymapp.data.local.entity.CachedMembershipEntity
import com.maximaozh.gymapp.data.local.entity.CachedResetRequestEntity
import com.maximaozh.gymapp.data.local.entity.CachedUserEntity
import com.maximaozh.gymapp.data.local.entity.CachedVisitEntity
import com.maximaozh.gymapp.data.local.entity.CoachEntity
import com.maximaozh.gymapp.data.local.entity.MembershipStatusEntity
import com.maximaozh.gymapp.data.local.entity.MembershipTypeEntity
import com.maximaozh.gymapp.data.local.entity.RoleEntity

@Database(
    entities = [
        CachedUserEntity::class,
        CachedMembershipEntity::class,
        CachedVisitEntity::class,
        CachedResetRequestEntity::class,
        RoleEntity::class,
        MembershipTypeEntity::class,
        MembershipStatusEntity::class,
        CoachEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class GymDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun membershipDao(): MembershipDao
    abstract fun visitDao(): VisitDao
    abstract fun resetRequestDao(): ResetRequestDao
    abstract fun dictionaryDao(): DictionaryDao

    companion object {
        private const val DB_NAME = "gym.db"

        fun build(context: Context): GymDatabase =
            Room.databaseBuilder(context, GymDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration(true)
                .build()
    }
}
