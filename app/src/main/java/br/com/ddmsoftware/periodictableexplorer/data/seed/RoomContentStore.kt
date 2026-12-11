package br.com.ddmsoftware.periodictableexplorer.data.seed

import br.com.ddmsoftware.periodictableexplorer.data.dao.ElementDao
import br.com.ddmsoftware.periodictableexplorer.data.entities.ContentVersionEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementEntity
import br.com.ddmsoftware.periodictableexplorer.data.entities.ElementTextEntity
import javax.inject.Inject

class RoomContentStore @Inject constructor(
    private val dao: ElementDao,
) : ContentStore {
    override suspend fun currentVersion(): Int = dao.currentVersion() ?: 0

    override suspend fun replaceContent(
        version: ContentVersionEntity,
        elements: List<ElementEntity>,
        texts: List<ElementTextEntity>,
    ) = dao.replaceContent(version, elements, texts)
}
