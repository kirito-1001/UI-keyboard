/*
 * Copyright (C) 2025 The FlorisBoard Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.patrickgold.florisboard.ime.uikb

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.jetpref.datastore.model.observeAsState
import dev.patrickgold.florisboard.ime.input.InputEventDispatcher
import dev.patrickgold.florisboard.ime.text.gestures.SwipeAction
import dev.patrickgold.florisboard.ime.text.key.KeyCode
import dev.patrickgold.florisboard.ime.input.LocalInputFeedbackController
import dev.patrickgold.florisboard.ime.keyboard.KeyData
import dev.patrickgold.florisboard.ime.text.keyboard.TextKeyData
import dev.patrickgold.florisboard.ime.theme.FlorisImeUi
import org.florisboard.lib.snygg.SnyggSelector
import org.florisboard.lib.snygg.ui.LocalSnyggColorOverride
import org.florisboard.lib.snygg.ui.ProvideSnyggFontScale
import org.florisboard.lib.snygg.ui.SnyggColorOverride
import org.florisboard.lib.snygg.ui.SnyggBox
import org.florisboard.lib.snygg.ui.SnyggIcon
import org.florisboard.lib.snygg.ui.SnyggText

/** Opacity of keys which cannot do anything right now. */
private const val DisabledAlpha = 0.38f

private val ActiveDotColor = Color(0xFF2ECC71)

/** Strength (0..1) of the key shine (glossy rim + corner glow); 0 while the switch in Settings > Appearance is off. */
@Composable
fun rememberKeyShine(): Float {
    val prefs by FlorisPreferenceStore
    val on by prefs.theme.uiKeyShine.observeAsState()
    val strength by prefs.theme.uiKeyShineStrength.observeAsState()
    // Strength 0 must still draw the edge light (snyggShine draws nothing at exactly 0), so a tiny value is used
    return if (on) (strength / 100f).coerceIn(0.001f, 1f) else 0f
}

/** The color of the key shine chosen in Settings > Appearance, or unspecified for automatic (black / white). */
@Composable
fun rememberKeyShineColor(): Color {
    val prefs by FlorisPreferenceStore
    val choice by prefs.theme.uiKeyShineColor.observeAsState()
    return uiKeyShineColorOf(choice)
}

/** The strength (0..1) of the rim of the light reflections chosen with the "Edge light" slider. */
@Composable
fun rememberKeyShineRim(): Float {
    val prefs by FlorisPreferenceStore
    val rim by prefs.theme.uiKeyShineRim.observeAsState()
    return (rim / 100f).coerceIn(0f, 1f)
}

/** True when the multicolor choice is selected for the light reflections. */
@Composable
fun rememberKeyShineMulti(): Boolean {
    val prefs by FlorisPreferenceStore
    val choice by prefs.theme.uiKeyShineColor.observeAsState()
    return choice == UiShineMulti
}

/** The number of the multicolor choice of the light reflections. */
const val UiShineMulti = 7

/** The colors of the light reflections by number (0 = automatic, 7 = multicolor has no single color). */
fun uiKeyShineColorOf(choice: Int): Color = when (choice) {
    1 -> Color(0xFFA7E1FB)
    2 -> Color.Black
    3 -> Color.White
    4 -> Color(0xFFFFD54F)
    5 -> Color(0xFFC9733A)
    6 -> Color(0xFFDC143C)
    else -> Color.Unspecified
}

/** The shape override for keys chosen in Settings > Keyboard > Key corners, or null to use the theme shape. */
@Composable
fun rememberKeyShapeOverride(): androidx.compose.ui.graphics.Shape? {
    val prefs by FlorisPreferenceStore
    val percent by prefs.keyboard.keyCornerPercent.observeAsState()
    return if (percent < 0) null else androidx.compose.foundation.shape.RoundedCornerShape(
        percent = (percent / 2).coerceIn(0, 50),
    )
}

/** The shape override for the popups chosen in Settings > Keyboard > Popup corners, or null to use the theme shape. */
@Composable
fun rememberPopupShapeOverride(): androidx.compose.ui.graphics.Shape? {
    val prefs by FlorisPreferenceStore
    val percent by prefs.keyboard.popupCornerPercent.observeAsState()
    return if (percent < 0) null else androidx.compose.foundation.shape.RoundedCornerShape(
        percent = (percent / 2).coerceIn(0, 50),
    )
}

/**
 * The colors of the enter key of the letters keyboard: the colors chosen in Settings > Key customization, or the default
 * green when no theme is chosen. Null when the theme decides (a theme colors the enter key by its key code). The edit
 * panel and the numeric panel use it so their enter key looks like the one on the letters keyboard.
 */
@Composable
fun rememberEnterColorOverride(): SnyggColorOverride? {
    val prefs by FlorisPreferenceStore
    val customizations by prefs.keyboard.keyCustomizations.observeAsState()
    val themeIndex by prefs.theme.uiThemeIndex.observeAsState()
    val themeImage by prefs.theme.uiThemeImagePath.observeAsState()
    val customThemeId by prefs.theme.uiCustomThemeId.observeAsState()
    val noUiTheme = themeIndex < 0 && themeImage.isBlank() && customThemeId.isBlank()
    val custom = customizations.find(KeyCode.ENTER)
    return remember(custom, noUiTheme) {
        if (custom != null && (custom.background != null || custom.foreground != null)) {
            SnyggColorOverride(
                elementName = FlorisImeUi.Key.elementName,
                background = custom.background?.let { Color(it) },
                foreground = custom.foreground?.let { Color(it) },
            )
        } else if (noUiTheme) {
            SnyggColorOverride(
                elementName = FlorisImeUi.Key.elementName,
                background = Color(0xFF43D17A),
                foreground = Color.White,
            )
        } else {
            null
        }
    }
}

/**
 * A key which looks like a normal keyboard key (same theme element) and sends a [KeyData] through the
 * [InputEventDispatcher], so repeat-on-hold, feedback and the normal key handling work as for the letter keys.
 */
@Composable
fun UiDispatchKey(
    keyData: KeyData,
    inputEventDispatcher: InputEventDispatcher,
    modifier: Modifier = Modifier,
    showDot: Boolean = false,
    enabled: Boolean = true,
    pictureSlot: UiCustomSlot? = null,
    colorOverride: SnyggColorOverride? = null,
    styleCode: Int? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val feedback = LocalInputFeedbackController.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val prefs by FlorisPreferenceStore
    val keyShape = rememberKeyShapeOverride()
    // [styleCode] makes the key look like the key with that code (the select key looks like enter while it is active)
    CompositionLocalProvider(LocalSnyggColorOverride provides colorOverride) {
    SnyggBox(
        elementName = FlorisImeUi.Key.elementName,
        attributes = mapOf(FlorisImeUi.Attr.Code to (styleCode ?: keyData.code)),
        selector = if (!enabled) SnyggSelector.DISABLED else if (isPressed) SnyggSelector.PRESSED else SnyggSelector.NONE,
        modifier = modifier.padding(2.dp).alpha(if (enabled) 1f else DisabledAlpha),
        shapeOverride = keyShape,
        shine = rememberKeyShine(),
        shineColor = rememberKeyShineColor(),
        shineRim = rememberKeyShineRim(),
        shineMulti = rememberKeyShineMulti(),
        clickAndSemanticsModifier = Modifier
            .indication(interactionSource, ripple())
            .pointerInput(keyData, enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (down.pressed != down.previousPressed) down.consume()
                    val press = PressInteraction.Press(down.position)
                    interactionSource.tryEmit(press)
                    inputEventDispatcher.sendDown(
                        keyData,
                        repeat = keyData.code == KeyCode.SPACE &&
                            prefs.gestures.spaceBarLongPress.get() == SwipeAction.REPEAT_SPACE,
                    )
                    feedback.keyPress(keyData)
                    val up = waitForUpOrCancellation()
                    if (up != null) {
                        interactionSource.tryEmit(PressInteraction.Release(press))
                        inputEventDispatcher.sendUp(keyData)
                    } else {
                        interactionSource.tryEmit(PressInteraction.Cancel(press))
                        inputEventDispatcher.sendCancel(keyData)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        // Picture of the active custom theme, only while the key can be used
        if (pictureSlot != null && enabled) UiCustomSlotPicture(pictureSlot, keyShape, isPressed)
        content()
        if (showDot) ActiveDot()
    }
    }
}

/**
 * A key which looks like a normal keyboard key and runs [onClick] on tap. Uses a normal click handler so it also works
 * inside scrolling lists.
 */
@Composable
fun UiTapKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showDot: Boolean = false,
    pictureSlot: UiCustomSlot? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val feedback = LocalInputFeedbackController.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val selector = when {
        !enabled -> SnyggSelector.DISABLED
        isPressed -> SnyggSelector.PRESSED
        else -> SnyggSelector.NONE
    }
    val keyShape = rememberKeyShapeOverride()
    SnyggBox(
        elementName = FlorisImeUi.Key.elementName,
        selector = selector,
        modifier = modifier.padding(2.dp).alpha(if (enabled) 1f else DisabledAlpha),
        shapeOverride = keyShape,
        shine = rememberKeyShine(),
        shineColor = rememberKeyShineColor(),
        shineRim = rememberKeyShineRim(),
        shineMulti = rememberKeyShineMulti(),
        clickAndSemanticsModifier = Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            onClick = {
                feedback.keyPress(TextKeyData.UNSPECIFIED)
                onClick()
            },
        ),
        contentAlignment = Alignment.Center,
    ) {
        if (pictureSlot != null && enabled) UiCustomSlotPicture(pictureSlot, keyShape, isPressed)
        content()
        if (showDot) ActiveDot()
    }
}

/** The green "active" dot in the top corner of a key. */
@Composable
fun BoxScope.ActiveDot() {
    Box(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(5.dp)
            .size(8.dp)
            .background(ActiveDotColor, CircleShape),
    )
}

/** Label of a key with an optional icon on its left (icon is roughly text sized). */
@Composable
fun UiKeyLabel(text: String, icon: ImageVector? = null) {
    ProvideSnyggFontScale(0.55f) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                SnyggIcon(
                    modifier = Modifier.size(15.dp),
                    imageVector = icon,
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(width = 3.dp, height = 1.dp))
            }
            SnyggText(text = text)
        }
    }
}
