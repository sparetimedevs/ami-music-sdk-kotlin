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

package com.sparetimedevs.ami.music.data.kotlin.timesignature

import arrow.core.nel
import com.sparetimedevs.ami.core.validation.NoValidationIdentifier
import com.sparetimedevs.ami.core.validation.ValidationError
import com.sparetimedevs.ami.core.validation.validationErrorForProperty
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import kotlin.test.Test

class BeatTypeTest {
    @Test
    fun `validate should return valid BeatType`() {
        BeatType.validate(4) shouldBeRight BeatType.unsafeCreate(4)
    }

    @Test
    fun `validate should accept the lowest positive value`() {
        BeatType.validate(1) shouldBeRight BeatType.unsafeCreate(1)
    }

    @Test
    fun `validate should yield validation error for zero`() {
        BeatType.validate(0) shouldBeLeft
            ValidationError(
                "BeatType can't be zero or negative, the input was 0",
                validationErrorForProperty<BeatType>(),
                NoValidationIdentifier,
            ).nel()
    }

    @Test
    fun `validate should yield validation error for negative input`() {
        BeatType.validate(-3) shouldBeLeft
            ValidationError(
                "BeatType can't be zero or negative, the input was -3",
                validationErrorForProperty<BeatType>(),
                NoValidationIdentifier,
            ).nel()
    }
}
