package skill.template
import android.app.Application
import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
@HiltAndroidApp class SkillApplication:Application()
@Module @InstallIn(SingletonComponent::class)
object Injection {
    @Provides @Singleton fun database(@ApplicationContext context:Context):AppDatabase = Room.databaseBuilder(context,AppDatabase::class.java,"history.db").build()
    @Provides fun dao(db:AppDatabase):HistoryDao=db.historyDao()
    @Provides @Singleton fun settings(@ApplicationContext context:Context)=Settings(context)
}
