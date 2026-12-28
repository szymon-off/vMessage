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

package off.szymon.vmessage.command.message

import com.velocitypowered.api.proxy.Player
import net.kyori.adventure.audience.Audience
import off.szymon.fishy.api.messenger.parser.MessageParser
import off.szymon.fishy.api.messenger.parser.MultiParser
import off.szymon.fishy.api.messenger.parser.PlaceholderParser
import off.szymon.fishy.api.messenger.parser.PlaceholderParserBuilder
import off.szymon.vmessage.integration.IntegrationManager
import off.szymon.vmessage.integration.PlaceholderScope
import off.szymon.vmessage.message.ServerAliases

// the message is expected to be sanitized by the caller already (see MessageSanitizer)
// the same parser is used for both copies of the message, the audience is who is reading the copy
class MessageCommandParser(val sender: Player, val receiver: Player, val message: String): MessageParser {

    override fun parse(string: String, audience: Audience): String {
        // $prefix$, &meta& and PlaceholderAPI placeholders (the ones without sender_ or receiver_) are about the other player,
        // so everyone sees the one they are talking to
        val other = if (audience == receiver) sender else receiver

        val builder = PlaceholderParserBuilder()

        builder.addPlaceholder($$"$sender$", sender.username)
        builder.addPlaceholder($$"$receiver$", receiver.username)
        builder.addPlaceholder($$"$sender_server$", ServerAliases.get().getServerName(sender.currentServer))
        builder.addPlaceholder($$"$receiver_server$", ServerAliases.get().getServerName(receiver.currentServer))

        val integrationManager = IntegrationManager.get()

        return MultiParser(
            builder.build(),
            integrationManager.asMessageParser(sender, PlaceholderScope.SENDER),
            integrationManager.asMessageParser(receiver, PlaceholderScope.RECEIVER),
            integrationManager.asMessageParser(other),
            PlaceholderParser($$"$message$" to message), // parse message at the end
        ).parse(string, audience)
    }

}
