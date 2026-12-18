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

package com.sparetimedevs.ami.music.data.kotlin.note

import arrow.core.nel
import com.sparetimedevs.ami.core.validation.NoValidationIdentifier
import com.sparetimedevs.ami.core.validation.ValidationError
import com.sparetimedevs.ami.core.validation.validationErrorForProperty
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import kotlin.test.Test

class NoteNameTest {
    @Test
    fun `validate should return the note name for every valid name`() {
        NoteName.entries.forEach { noteName ->
            NoteName.validate(noteName.name) shouldBeRight noteName
        }
    }

    @Test
    fun `validate should yield validation error for unknown value`() {
        NoteName.validate("H") shouldBeLeft
            ValidationError(
                "Note name can't be value H",
                validationErrorForProperty<NoteName>(),
                NoValidationIdentifier,
            ).nel()
    }

    @Test
    fun `validate should be case sensitive`() {
        NoteName.validate("a_flat") shouldBeLeft
            ValidationError(
                "Note name can't be value a_flat",
                validationErrorForProperty<NoteName>(),
                NoValidationIdentifier,
            ).nel()
    }
}
