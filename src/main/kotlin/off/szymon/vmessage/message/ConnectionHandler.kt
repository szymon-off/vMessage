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

package off.szymon.vmessage.message

import com.velocitypowered.api.proxy.Player
import off.szymon.vmessage.VMessage
import off.szymon.vmessage.message.parser.DefaultParser

// a handler for messages about a player moving around the network (join, leave and change).
// implementations listen to the event and say what the placeholders are
abstract class ConnectionHandler(id: String) : MessagesHandler(id) {

    protected abstract fun getPlaceholders(player: Player): Map<String, String>

    fun broadcast(player: Player) {
        sendMessage(VMessage.get().proxy, format, DefaultParser(getPlaceholders(player), player))
    }

}
