package br.com.ddmsoftware.periodictableexplorer.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.ddmsoftware.periodictableexplorer.data.database.AppDatabase
import br.com.ddmsoftware.periodictableexplorer.data.entities.ContentVersionEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementTextEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.FavoriteElementEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ElementDaoTest {
    private lateinit var db: AppDatabase

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java).build()
    }

    @After fun tearDown() = db.close()

    private fun h() = ElementEntity(1, "H", 1.008, false, 1, 1, "s", "nonmetal", "gas", "1s1", 2.2, false)

    @Test fun replaceContentIsIdempotentAndKeepsFavorites() = runTest {
        val dao = db.elementDao()
        db.favoriteDao().upsert(FavoriteElementEntity(1, 10L))
        repeat(2) {
            dao.replaceContent(
                ContentVersionEntity(dataVersion = 1, appliedAtEpochMs = 0),
                listOf(h()),
                listOf(ElementTextEntity(1, "en", "Hydrogen")),
            )
        }
        assertEquals(1, dao.observeElements().first().size)
        assertEquals(1, dao.observeTexts("en", "en").first().size)
        assertEquals(1, db.favoriteDao().observeFavorites().first().size)
        assertEquals(1, dao.currentVersion())
    }
}
