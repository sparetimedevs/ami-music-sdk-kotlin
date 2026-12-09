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

package com.sparetimedevs.ami.core.validation

import arrow.core.EitherNel
import arrow.core.left
import arrow.core.nel
import arrow.core.right
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import kotlin.test.Test

class CombineAllValidationErrorsTest {
    private fun error(message: String): ValidationError =
        ValidationError(message, ValidationErrorForProperty("test"), NoValidationIdentifier)

    @Test
    fun `combineAllValidationErrors should return empty list for no elements`() {
        emptyList<EitherNel<ValidationError, Int>>().combineAllValidationErrors() shouldBeRight emptyList()
    }

    @Test
    fun `combineAllValidationErrors should keep all values in order when all are valid`() {
        listOf(1.right(), 2.right(), 3.right()).combineAllValidationErrors() shouldBeRight listOf(1, 2, 3)
    }

    @Test
    fun `combineAllValidationErrors should accumulate all errors in order and not fail fast`() {
        val first = error("first")
        val second = error("second")
        val third = error("third")

        listOf<EitherNel<ValidationError, Int>>(
            first.nel().left(),
            1.right(),
            second.nel().left(),
            third.nel().left(),
        ).combineAllValidationErrors() shouldBeLeft listOf(first, second, third)
    }
}
