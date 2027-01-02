package com.example.roy.presentation.auth.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/** Formats DDMMYYYY while keeping each digit individually editable. */
internal object BirthDateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val formatted = buildString {
            text.text.forEachIndexed { index, digit ->
                if (index == 2 || index == 4) append('.')
                append(digit)
            }
        }
        return TransformedText(AnnotatedString(formatted), object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val daySeparator = if (text.length > 2 && offset >= 2) 1 else 0
                val monthSeparator = if (text.length > 4 && offset >= 4) 1 else 0
                return offset + daySeparator + monthSeparator
            }

            override fun transformedToOriginal(offset: Int): Int {
                val daySeparator = if (offset > 2) 1 else 0
                val monthSeparator = if (offset > 5) 1 else 0
                return offset - daySeparator - monthSeparator
            }
        })
    }
}
