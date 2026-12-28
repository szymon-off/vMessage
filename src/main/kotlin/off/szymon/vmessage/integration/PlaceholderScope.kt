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

// Some messages (like /message) are about two players, so "the player's prefix" doesn't say which one is meant.
// NONE is the plain placeholder ($prefix$, &meta&), what it stands for is up to the message (for /message it's the other player).
// SENDER and RECEIVER are the ones that always mean the same player ($sender_prefix$, &receiver_meta&).
enum class PlaceholderScope(private val namePrefix: String) {
    NONE(""),
    SENDER("sender_"),
    RECEIVER("receiver_");

    // "prefix" -> $prefix$, $sender_prefix$ or $receiver_prefix$
    fun dollar(name: String): String = "$" + namePrefix + name + "$"

    // "meta" -> &meta&, &sender_meta& or &receiver_meta&
    fun ampersand(name: String): String = "&" + namePrefix + name + "&"

}
