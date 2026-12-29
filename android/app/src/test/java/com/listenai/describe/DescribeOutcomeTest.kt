package com.listenai.describe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DescribeOutcomeTest {
    @Test fun aFinishedDescriptionNeedsNoMessage() {
        assertNull(DescribeOutcome.messageAfterStream(42, "A dog on a sofa.", "A dog on a sofa."))
    }

    @Test fun aThrownOrEmptyStreamSaysSoInsteadOfThePlaceholder() {
        assertEquals(DescribeOutcome.NOTHING_DESCRIBED, DescribeOutcome.messageAfterStream(0, "", null))
        assertEquals(DescribeOutcome.NOTHING_DESCRIBED, DescribeOutcome.messageAfterStream(5, "   ", ""))
    }

    @Test fun anEngineErrorAlreadyShownIsKept() {
        assertNull(DescribeOutcome.messageAfterStream(0, "", "(error: out of memory)"))
    }
}
