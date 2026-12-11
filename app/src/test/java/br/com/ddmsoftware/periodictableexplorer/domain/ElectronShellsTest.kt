package br.com.ddmsoftware.periodictableexplorer.domain

import br.com.ddmsoftware.periodictableexplorer.domain.model.ElectronShells
import org.junit.Assert.assertEquals
import org.junit.Test

class ElectronShellsTest {
    @Test fun hydrogen() = assertEquals(listOf(1), ElectronShells.fromConfiguration("1s1"))
    @Test fun sodium() = assertEquals(listOf(2, 8, 1), ElectronShells.fromConfiguration("[Ne] 3s1"))
    @Test fun iron() = assertEquals(listOf(2, 8, 14, 2), ElectronShells.fromConfiguration("[Ar] 3d6 4s2"))
    @Test fun gold() = assertEquals(
        listOf(2, 8, 18, 32, 18, 1),
        ElectronShells.fromConfiguration("[Xe] 4f14 5d10 6s1"),
    )
    @Test fun oganesson() = assertEquals(
        listOf(2, 8, 18, 32, 32, 18, 8),
        ElectronShells.fromConfiguration("[Rn] 5f14 6d10 7s2 7p6"),
    )
}
