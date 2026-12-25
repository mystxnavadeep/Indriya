package com.mystx.indriya

import org.junit.Assert.assertEquals
import org.junit.Test

class ChoopuTest {
    @Test fun requiresOptInEvenWhenOcrFinishesAfterStop() {
        assertEquals(Choopu.Off, Choopu.Off.scanChanged(true))
    }

    @Test fun guidesSelectionReviewAndSave() {
        val pick = Choopu.start(false)
        assertEquals(Choopu.Pick, pick.reviewed())
        val review = pick.scanChanged(true)
        assertEquals(Choopu.Review, review)
        assertEquals(Choopu.Save, review.reviewed())
    }

    @Test fun existingScanSkipsPickerAndChangesInvalidateReview() {
        val review = Choopu.start(true)
        assertEquals(Choopu.Review, review)
        assertEquals(Choopu.Review, review.reviewed().scanChanged(true))
        assertEquals(Choopu.Pick, review.reviewed().scanChanged(false))
    }
}
