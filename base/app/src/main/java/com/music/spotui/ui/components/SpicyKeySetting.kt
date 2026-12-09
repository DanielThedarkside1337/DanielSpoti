package com.music.spotui.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.spotui.data.preferences.SpicyPref
import com.music.spotui.ui.theme.AppAccent
import com.music.spotui.ui.theme.AppMuted
import com.music.spotui.ui.theme.AppText
import com.music.spotui.ui.theme.tone

/**
 * The Spicy Lyrics key, in Settings (both looks): the publishable `sl_pk_…` its API answers with.
 * Empty means the source is never asked, so the row doubles as the source's own switch. Kept here
 * rather than in each settings screen, which would be the same field twice.
 *
 * The value is saved when the field is left (or Done is pressed), not on every keystroke: saving
 * drops the lyrics found before, and doing that mid-word would clear them a dozen times.
 */
@Composable
fun SpicyKeySetting(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val focus = LocalFocusManager.current
    var text by remember { mutableStateOf(SpicyPref.key) }
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it.trim() },
            singleLine = true,
            label = { Text(stringResource(app.myspoti.engine.R.string.settings_spicy_key_title), color = AppMuted) },
            placeholder = { Text(stringResource(app.myspoti.engine.R.string.settings_spicy_key_hint), color = AppMuted) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AppText, unfocusedTextColor = AppText,
                focusedBorderColor = AppAccent, unfocusedBorderColor = tone(0xFF3E3E3E),
                cursorColor = AppAccent,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { SpicyPref.set(ctx, text); focus.clearFocus() }),
            modifier = Modifier.fillMaxWidth().onFocusChanged { if (!it.isFocused) SpicyPref.set(ctx, text) },
        )
        Text(
            stringResource(app.myspoti.engine.R.string.settings_spicy_key_detail),
            color = AppMuted, fontSize = 12.sp,
            modifier = Modifier.padding(top = 6.dp, start = 4.dp),
        )
    }
}
