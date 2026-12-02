package com.periodicexplorer.utils

import com.periodicexplorer.domain.model.Element
import java.math.BigDecimal

/** Massa atômica para exibição: número de massa entre colchetes quando não há valor padrão. */
fun Element.formattedAtomicMass(): String =
    if (atomicMassIsMassNumber) "[${atomicMass.toInt()}]"
    else BigDecimal.valueOf(atomicMass).stripTrailingZeros().toPlainString()
