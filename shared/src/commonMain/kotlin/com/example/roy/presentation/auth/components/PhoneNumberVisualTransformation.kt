package com.example.roy.presentation.auth.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.roy.domain.auth.MobilePhoneNumber

/** Inserts visual spaces and retains offsets for the underlying compact number. */
internal object PhoneNumberVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val value = text.text
        if (!value.startsWith("+7") || value.length > 12 || value.drop(2).any { it !in '0'..'9' }) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val displayed = StringBuilder()
        val originalOffsets = IntArray(value.length + 1)
        val displayedOffsets = mutableListOf(0)
        for (index in value.indices) {
            val separator = when (index) {
                2, 5, 8, 10 -> ' '
                else -> null
            }
            if (separator != null) {
                displayed.append(separator)
                displayedOffsets.add(index)
            }
            originalOffsets[index] = displayed.length
            displayed.append(value[index])
            displayedOffsets.add(index + 1)
        }
        originalOffsets[value.length] = displayed.length
        return TransformedText(AnnotatedString(displayed.toString()), object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = originalOffsets[offset]
            override fun transformedToOriginal(offset: Int): Int = displayedOffsets[offset]
        })
    }
}

internal object PhoneSuffixVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val prefix = MobilePhoneNumber.Prefix
        val transformed = PhoneNumberVisualTransformation.filter(AnnotatedString(prefix + text.text))
        return TransformedText(transformed.text, object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                transformed.offsetMapping.originalToTransformed(prefix.length + offset)

            override fun transformedToOriginal(offset: Int): Int =
                (transformed.offsetMapping.transformedToOriginal(offset) - prefix.length).coerceAtLeast(0)
        })
    }
}
