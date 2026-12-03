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

package com.sparetimedevs.ami.music.data.kotlin.midi

import arrow.core.nel
import com.sparetimedevs.ami.core.validation.NoValidationIdentifier
import com.sparetimedevs.ami.core.validation.ValidationError
import com.sparetimedevs.ami.core.validation.validationErrorForProperty
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import kotlin.test.Test

class MidiTest {
    @Test
    fun `validate channel should accept null`() {
        MidiChannel.validate(null) shouldBeRight null
    }

    @Test
    fun `validate channel should accept lower and upper bounds`() {
        MidiChannel.validate(0) shouldBeRight MidiChannel.unsafeCreate(0)
        MidiChannel.validate(127) shouldBeRight MidiChannel.unsafeCreate(127)
    }

    @Test
    fun `validate channel should yield validation error for negative number`() {
        MidiChannel.validate(-1) shouldBeLeft
            ValidationError(
                "Midi channel can't be negative, the input was -1",
                validationErrorForProperty<MidiChannel>(),
                NoValidationIdentifier,
            ).nel()
    }

    @Test
    fun `validate channel should yield validation error for number above 127`() {
        MidiChannel.validate(128) shouldBeLeft
            ValidationError(
                "Midi channel can't be bigger than 127, the input was 128",
                validationErrorForProperty<MidiChannel>(),
                NoValidationIdentifier,
            ).nel()
    }

    @Test
    fun `validate program should accept null`() {
        MidiProgram.validate(null) shouldBeRight null
    }

    @Test
    fun `validate program should accept lower and upper bounds`() {
        MidiProgram.validate(0) shouldBeRight MidiProgram.unsafeCreate(0)
        MidiProgram.validate(127) shouldBeRight MidiProgram.unsafeCreate(127)
    }

    @Test
    fun `validate program should yield validation error for negative number`() {
        MidiProgram.validate(-1) shouldBeLeft
            ValidationError(
                "Midi program can't be negative, the input was -1",
                validationErrorForProperty<MidiProgram>(),
                NoValidationIdentifier,
            ).nel()
    }

    @Test
    fun `validate program should yield validation error for number above 127`() {
        MidiProgram.validate(128) shouldBeLeft
            ValidationError(
                "Midi program can't be bigger than 127, the input was 128",
                validationErrorForProperty<MidiProgram>(),
                NoValidationIdentifier,
            ).nel()
    }
}
