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

import net.kyori.adventure.text.Component
import off.szymon.fishy.api.messenger.FishyMessenger
import off.szymon.vmessage.VMessage
import off.szymon.vmessage.config.Config

// see ConnectionHandler for join, leave and change, and ChatHandler for chat
abstract class MessagesHandler(val id: String) : FishyMessenger(Component.empty()) {

    // read every time, so it's never outdated after a reload
    protected val format: String
        get() = Config.get().root.node("messages", id, "format").getString("")

    open fun register() {
        VMessage.get().proxy.eventManager.register(VMessage.get(), this)
    }

}
