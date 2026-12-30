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

package com.sparetimedevs.ami.music.serialization

import arrow.core.nonEmptyListOf
import com.sparetimedevs.ami.core.ACCUMULATED_VALIDATION_ERRORS_MESSAGE_PREFIX
import com.sparetimedevs.ami.core.AccumulatedValidationErrors
import com.sparetimedevs.ami.core.validation.NoValidationIdentifier
import com.sparetimedevs.ami.core.validation.ValidationError
import com.sparetimedevs.ami.core.validation.ValidationErrorForProperty
import com.sparetimedevs.ami.music.data.kotlin.part.PartId
import com.sparetimedevs.ami.music.data.kotlin.score.ScoreId
import com.sparetimedevs.ami.music.input.validation.ValidationIdentifierForMeasure
import com.sparetimedevs.ami.music.input.validation.ValidationIdentifierForNote
import com.sparetimedevs.ami.music.input.validation.ValidationIdentifierForPart
import com.sparetimedevs.ami.music.input.validation.ValidationIdentifierForScore
import io.kotest.assertions.arrow.core.shouldBeLeft
import kotlinx.serialization.json.Json
import kotlin.test.Test

class FromJsonInvalidNoteFunctionalUnitTest {
    private val jsonParser = Json

    private val scoreIdentifier =
        ValidationIdentifierForScore(
            ScoreId.unsafeCreate("d737b4ae-fbaa-4b0d-9d36-d3651e30e93a"),
            NoValidationIdentifier,
        )

    @Test
    fun `fromJson with invalid notes in several parts returns every error with its note location`() {
        val input =
            score(
                part("p-1", measure(note()), measure(note(), note(noteName = "H"))),
                part("p-2", measure(note(octave = 13))),
            )

        val first =
            ValidationError(
                "Note name can't be value H",
                ValidationErrorForProperty("NoteName"),
                noteIdentifier(partId = "p-1", measureIndex = 1, noteIndex = 1),
            )
        val second =
            ValidationError(
                "Octave can't be greater than 12, the input was 13",
                ValidationErrorForProperty("Octave"),
                noteIdentifier(partId = "p-2", measureIndex = 0, noteIndex = 0),
            )

        fromJson(jsonParser, input) shouldBeLeft
            AccumulatedValidationErrors(
                ACCUMULATED_VALIDATION_ERRORS_MESSAGE_PREFIX + "${first.message}, ${second.message}",
                nonEmptyListOf(first, second),
            )
    }

    @Test
    fun `fromJson with a note that has several invalid values returns an error for each value`() {
        val input =
            score(
                part(
                    "p-1",
                    measure(note(noteValue = "ENDLESS", modifier = "TRIPLE", noteName = "H", alter = 11, octave = -13)),
                ),
            )

        val location = noteIdentifier(partId = "p-1", measureIndex = 0, noteIndex = 0)
        val errors =
            nonEmptyListOf(
                ValidationError(
                    "Note value can't be value ENDLESS",
                    ValidationErrorForProperty("NoteDuration"),
                    location,
                ),
                ValidationError(
                    "Note modifier can't be value TRIPLE",
                    ValidationErrorForProperty("NoteDuration"),
                    location,
                ),
                ValidationError("Note name can't be value H", ValidationErrorForProperty("NoteName"), location),
                ValidationError(
                    "Octave can't be lesser than -12, the input was -13",
                    ValidationErrorForProperty("Octave"),
                    location,
                ),
                ValidationError(
                    "Semitones can't be greater than 10.0, the input was 11.0",
                    ValidationErrorForProperty("Semitones"),
                    location,
                ),
            )

        fromJson(jsonParser, input) shouldBeLeft
            AccumulatedValidationErrors(
                ACCUMULATED_VALIDATION_ERRORS_MESSAGE_PREFIX + errors.joinToString { it.message },
                errors,
            )
    }

    private fun noteIdentifier(
        partId: String,
        measureIndex: Int,
        noteIndex: Int,
    ) = ValidationIdentifierForNote(
        noteIndex,
        ValidationIdentifierForMeasure(
            measureIndex,
            ValidationIdentifierForPart(PartId.unsafeCreate(partId), scoreIdentifier),
        ),
    )

    private fun score(vararg parts: String) =
        """{"id":"d737b4ae-fbaa-4b0d-9d36-d3651e30e93a","parts":[${parts.joinToString()}]}"""

    private fun part(
        id: String,
        vararg measures: String,
    ) = """{"id":"$id","measures":[${measures.joinToString()}]}"""

    private fun measure(vararg notes: String) = """{"notes":[${notes.joinToString()}]}"""

    private fun note(
        noteValue: String = "QUARTER",
        modifier: String = "NONE",
        noteName: String = "C",
        alter: Int = 0,
        octave: Int = 4,
    ) = """{"duration":{"noteValue":"$noteValue","modifier":"$modifier"},""" +
        """"pitch":{"noteName":"$noteName","alter":$alter,"octave":$octave},"noteAttributes":{}}"""
}
