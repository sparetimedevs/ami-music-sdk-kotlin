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

import com.sparetimedevs.ami.core.ParseError
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.serialization.json.Json
import kotlin.test.Test

class FromJsonFunctionalUnitTest {
    private val jsonParser = Json

    @Test
    fun `fromJson with truncated JSON returns a ParseError`() {
        val input = """{"id":"d737b4ae-fbaa-4b0d-9d36-d3651e30e93a","parts":["""

        val error = fromJson(jsonParser, input).shouldBeLeft().shouldBeInstanceOf<ParseError>()

        error.message shouldStartWith "There was an exception while parsing the input. The exception is: "
    }

    @Test
    fun `fromJson without the required parts field returns a ParseError naming that field`() {
        val input = """{"id":"d737b4ae-fbaa-4b0d-9d36-d3651e30e93a"}"""

        val error = fromJson(jsonParser, input).shouldBeLeft().shouldBeInstanceOf<ParseError>()

        error.message shouldStartWith "There was an exception while parsing the input. The exception is: "
        error.message shouldContain "'parts'"
    }
}
