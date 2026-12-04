package com.example.roy.presentation.chats

import kotlin.time.Instant

/** Local display of a real message timestamp; never rounds or implies a meeting time. */
internal expect fun formatChatListMessageTime(instant: Instant, now: Instant): String
