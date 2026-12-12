/*
 * Copyright (c) 2024-2025 sparetimedevs and respective authors and developers.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.sparetimedevs.ami.music.input.validation

import com.sparetimedevs.ami.core.validation.NoValidationIdentifier
import com.sparetimedevs.ami.core.validation.ValidationError
import com.sparetimedevs.ami.core.validation.validationErrorForProperty
import com.sparetimedevs.ami.music.data.kotlin.note.Note
import com.sparetimedevs.ami.music.serialization.Chord
import com.sparetimedevs.ami.music.serialization.NoteAttributes
import com.sparetimedevs.ami.music.serialization.NoteDuration
import com.sparetimedevs.ami.music.serialization.Pitch
import com.sparetimedevs.ami.music.serialization.Rest
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class ValidateNoteTest {
    private val duration = NoteDuration("QUARTER", "NONE")
    private val noteAttributes = NoteAttributes(null, null, null, null)

    @Test
    fun `validate note should return validation error for unsupported note type`() {
        val rest = Rest(duration, noteAttributes)

        validateNote(3, rest) shouldBeLeft
            listOf(
                ValidationError(
                    message = "Note can't be of type Rest",
                    validationErrorForProperty = validationErrorForProperty<Note>(),
                    validationIdentifier = ValidationIdentifierForNote(3, NoValidationIdentifier),
                ),
            )
    }

    @Test
    fun `validate chord should accumulate errors of invalid pitches with their index`() {
        val validPitch = Pitch(alter = 0.0f, noteName = "C", octave = 4)
        val chord =
            Chord(
                duration = duration,
                noteAttributes = noteAttributes,
                pitches =
                    listOf(
                        validPitch.copy(octave = 127),
                        validPitch,
                        validPitch.copy(octave = 200),
                    ),
                rootNote = validPitch,
            )

        val errors = chord.validate().shouldBeLeft()

        errors shouldHaveSize 2
        errors.map { it.validationIdentifier } shouldBe
            listOf(
                ValidationIdentifierForPitchOfChord(0, NoValidationIdentifier),
                ValidationIdentifierForPitchOfChord(2, NoValidationIdentifier),
            )
    }
}
