package br.com.ddmsoftware.periodictableexplorer.domain

import br.com.ddmsoftware.periodictableexplorer.domain.model.TablePosition
import org.junit.Assert.assertEquals
import org.junit.Test

class TablePositionTest {
    @Test fun mainBodyUsesPeriodAndGroup() =
        assertEquals(TablePosition(4, 8), TablePosition.of(26, group = 8, period = 4))

    @Test fun lanthanidesStartAtColumnThreeOfRowNine() {
        assertEquals(TablePosition(9, 3), TablePosition.of(57, null, 6))
        assertEquals(TablePosition(9, 17), TablePosition.of(71, null, 6))
    }

    @Test fun actinidesStartAtColumnThreeOfRowTen() {
        assertEquals(TablePosition(10, 3), TablePosition.of(89, null, 7))
        assertEquals(TablePosition(10, 17), TablePosition.of(103, null, 7))
    }
}
