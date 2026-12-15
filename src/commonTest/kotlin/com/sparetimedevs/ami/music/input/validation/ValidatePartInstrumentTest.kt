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

import arrow.core.nonEmptyListOf
import com.sparetimedevs.ami.core.validation.NoValidationIdentifier
import com.sparetimedevs.ami.core.validation.ValidationError
import com.sparetimedevs.ami.core.validation.validationErrorForProperty
import com.sparetimedevs.ami.music.data.kotlin.midi.MidiChannel
import com.sparetimedevs.ami.music.data.kotlin.midi.MidiProgram
import com.sparetimedevs.ami.music.data.kotlin.part.PartInstrument
import com.sparetimedevs.ami.music.data.kotlin.part.PartInstrumentName
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import kotlin.test.Test
import com.sparetimedevs.ami.music.serialization.PartInstrument as SerializablePartInstrument

class ValidatePartInstrumentTest {
    @Test
    fun `validate should accept null`() {
        val input: SerializablePartInstrument? = null
        input.validate() shouldBeRight null
    }

    @Test
    fun `validate should work with valid input`() {
        SerializablePartInstrument(name = "Grand Piano", midiChannel = 0, midiProgram = 1).validate() shouldBeRight
            PartInstrument(
                PartInstrumentName.unsafeCreate("Grand Piano"),
                MidiChannel.unsafeCreate(0),
                MidiProgram.unsafeCreate(1),
            )
    }

    @Test
    fun `validate should accumulate errors for invalid channel and program`() {
        SerializablePartInstrument(name = "Grand Piano", midiChannel = -1, midiProgram = 128).validate() shouldBeLeft
            nonEmptyListOf(
                ValidationError(
                    "Midi channel can't be negative, the input was -1",
                    validationErrorForProperty<MidiChannel>(),
                    NoValidationIdentifier,
                ),
                ValidationError(
                    "Midi program can't be bigger than 127, the input was 128",
                    validationErrorForProperty<MidiProgram>(),
                    NoValidationIdentifier,
                ),
            )
    }
}
