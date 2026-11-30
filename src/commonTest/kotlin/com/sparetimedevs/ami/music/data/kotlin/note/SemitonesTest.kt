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

class SemitonesTest {
    @Test
    fun `validate should return valid semitones`() {
        Semitones.validate(2.5f) shouldBeRight Semitones.unsafeCreate(2.5f)
    }

    @Test
    fun `validate should accept the boundary values`() {
        Semitones.validate(-10.0f) shouldBeRight Semitones.unsafeCreate(-10.0f)
        Semitones.validate(10.0f) shouldBeRight Semitones.unsafeCreate(10.0f)
    }

    @Test
    fun `validate should yield validation error for input below the minimum`() {
        Semitones.validate(-10.5f) shouldBeLeft
            ValidationError(
                "Semitones can't be lesser than -10.0, the input was -10.5",
                validationErrorForProperty<Semitones>(),
                NoValidationIdentifier,
            ).nel()
    }

    @Test
    fun `validate should yield validation error for input above the maximum`() {
        Semitones.validate(10.5f) shouldBeLeft
            ValidationError(
                "Semitones can't be greater than 10.0, the input was 10.5",
                validationErrorForProperty<Semitones>(),
                NoValidationIdentifier,
            ).nel()
    }
}
