package com.periodicexplorer.data.seed

import com.periodicexplorer.data.dao.ElementDao
import com.periodicexplorer.data.entities.ContentVersionEntity
import com.periodicexplorer.data.entities.ElementEntity
import com.periodicexplorer.data.entities.ElementTextEntity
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
