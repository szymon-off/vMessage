/*
 * vMessage
 * Copyright (c) 2026.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * See the LICENSE file in the project root for details.
 */

package off.szymon.vmessage.integration

import com.velocitypowered.api.proxy.Player

interface IntegrationParser {

    // scope says which of the placeholders are meant, see PlaceholderScope
    fun parse(string: String, player: Player, scope: PlaceholderScope = PlaceholderScope.NONE): String

}