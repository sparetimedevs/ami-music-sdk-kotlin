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

package com.sparetimedevs.ami.music.data.kotlin.score

import arrow.core.nel
import com.sparetimedevs.ami.core.validation.NoValidationIdentifier
import com.sparetimedevs.ami.core.validation.ValidationError
import com.sparetimedevs.ami.core.validation.validationErrorForProperty
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import kotlin.test.Test

class ScoreTest {
    @Test
    fun `ScoreId validate should accept input of 128 characters`() {
        val input = "a".repeat(128)
        ScoreId.validate(input) shouldBeRight ScoreId.unsafeCreate(input)
    }

    @Test
    fun `ScoreId validate should yield validation error for empty input`() {
        ScoreId.validate("") shouldBeLeft
            ValidationError(
                "Score ID can't be empty, the input was ",
                validationErrorForProperty<ScoreId>(),
                NoValidationIdentifier,
            ).nel()
    }

    @Test
    fun `ScoreId validate should yield validation error for input longer than 128 characters`() {
        val input = "a".repeat(129)
        ScoreId.validate(input) shouldBeLeft
            ValidationError(
                "Score ID can't be longer than 128 characters, the input was $input",
                validationErrorForProperty<ScoreId>(),
                NoValidationIdentifier,
            ).nel()
    }

    @Test
    fun `ScoreTitle validate should return null for null or empty input`() {
        ScoreTitle.validate(null) shouldBeRight null
        ScoreTitle.validate("") shouldBeRight null
    }

    @Test
    fun `ScoreTitle validate should accept input of 512 characters`() {
        val input = "a".repeat(512)
        ScoreTitle.validate(input) shouldBeRight ScoreTitle.unsafeCreate(input)
    }

    @Test
    fun `ScoreTitle validate should yield validation error for input longer than 512 characters`() {
        val input = "a".repeat(513)
        ScoreTitle.validate(input) shouldBeLeft
            ValidationError(
                "Score title can't be longer than 512 characters, the input was $input",
                validationErrorForProperty<ScoreTitle>(),
                NoValidationIdentifier,
            ).nel()
    }
}
