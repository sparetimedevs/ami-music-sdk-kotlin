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

import arrow.core.EitherNel
import arrow.core.nel
import arrow.core.raise.either
import arrow.core.raise.ensureNotNull
import com.sparetimedevs.ami.core.validation.NoValidationIdentifier
import com.sparetimedevs.ami.core.validation.ValidationError
import com.sparetimedevs.ami.core.validation.ValidationIdentifier
import com.sparetimedevs.ami.core.validation.validationErrorForProperty
import kotlinx.serialization.Serializable

@Serializable
public data class NoteDuration(
    val noteValue: NoteValue,
    val modifier: NoteModifier = NoteModifier.NONE,
) {
    val value: Double = noteValue.value * modifier.value

    public companion object {
        public fun validate(
            input: Double,
            validationIdentifier: ValidationIdentifier = NoValidationIdentifier,
        ): EitherNel<ValidationError, NoteDuration> =
            either {
                val noteDurations =
                    NoteValue.entries.flatMap { noteValue ->
                        NoteModifier.entries.map { modifier -> NoteDuration(noteValue, modifier) }
                    }
                ensureNotNull(noteDurations.find { it.value == input }) {
                    ValidationError(
                        "Input for note duration is not a valid value, the value is: $input",
                        validationErrorForProperty<NoteDuration>(),
                        validationIdentifier,
                    ).nel()
                }
            }
    }
}

@Suppress("ktlint:standard:enum-entry-name-case")
@Serializable
public enum class NoteValue(
    public val value: Double,
) {
    MAXIMA(8.0),
    LONG(4.0),
    DOUBLE_WHOLE(2.0),
    WHOLE(1.0),
    HALF(0.5),
    QUARTER(0.25),
    _8TH(0.125),
    _16TH(0.0625),
    _32ND(0.03125),
    _64TH(0.015625),
    _128TH(0.0078125),
    _256TH(0.00390625),
    _512TH(0.001953125),
    _1024TH(0.0009765625),
    _2048TH(0.00048828125),
    _4096TH(0.000244140625),
    ;

    public companion object {
        public fun validate(
            input: String,
            validationIdentifier: ValidationIdentifier = NoValidationIdentifier,
        ): EitherNel<ValidationError, NoteValue> =
            either {
                ensureNotNull(entries.find { it.name == input }) {
                    ValidationError(
                        "Note value can't be value $input",
                        validationErrorForProperty<NoteDuration>(),
                        validationIdentifier,
                    ).nel()
                }
            }
    }
}

@Serializable
public enum class NoteModifier(
    public val value: Double,
) {
    NONE(1.0),
    DOTTED(1.5),
    DOUBLE_DOTTED(1.25),
    TRIPLE_DOTTED(1.125),
    QUADRUPLE_DOTTED(1.0625),
    QUINTUPLE_DOTTED(1.03125),
    SEXTUPLE_DOTTED(1.015625),
    SEPTUPLE_DOTTED(1.0078125),
    OCTUPLE_DOTTED(1.00390625),
    ;

    public companion object {
        public fun validate(
            input: String,
            validationIdentifier: ValidationIdentifier = NoValidationIdentifier,
        ): EitherNel<ValidationError, NoteModifier> =
            either {
                ensureNotNull(entries.find { it.name == input }) {
                    ValidationError(
                        "Note modifier can't be value $input",
                        validationErrorForProperty<NoteDuration>(),
                        validationIdentifier,
                    ).nel()
                }
            }
    }
}
