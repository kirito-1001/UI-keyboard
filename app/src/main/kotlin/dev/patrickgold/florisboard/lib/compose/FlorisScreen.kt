/*
 * Copyright (C) 2021-2025 The FlorisBoard Contributors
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

package dev.patrickgold.florisboard.lib.compose

import android.app.Activity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import dev.patrickgold.florisboard.app.FlorisPreferenceModel
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.app.LocalNavController
import dev.patrickgold.jetpref.datastore.ui.LocalPrefCardColor
import dev.patrickgold.jetpref.datastore.ui.LocalPrefGroupState
import dev.patrickgold.jetpref.datastore.ui.PrefGroupState
import dev.patrickgold.jetpref.datastore.ui.PreferenceLayout
import dev.patrickgold.jetpref.datastore.ui.PreferenceUiContent
import org.florisboard.lib.android.AndroidVersion
import org.florisboard.lib.compose.FlorisAppBar
import org.florisboard.lib.compose.FlorisIconButton
import org.florisboard.lib.compose.autoMirrorForRtl
import org.florisboard.lib.compose.florisVerticalScroll

@Composable
fun FlorisScreen(builder: @Composable FlorisScreenScope.() -> Unit) {
    val scope = remember { FlorisScreenScopeImpl() }
    builder(scope)
    scope.Render()
}

typealias FlorisScreenActions = @Composable RowScope.() -> Unit
typealias FlorisScreenBottomBar = @Composable () -> Unit
typealias FlorisScreenContent = PreferenceUiContent<FlorisPreferenceModel>
typealias FlorisScreenFab = @Composable () -> Unit
typealias FlorisScreenNavigationIcon = @Composable () -> Unit

interface FlorisScreenScope {
    var title: String

    var navigationIconVisible: Boolean

    var previewFieldVisible: Boolean

    var scrollable: Boolean

    var iconSpaceReserved: Boolean

    /** Optional picture (drawable id) drawn behind the whole screen, fixed; its middle sits behind the first content row. */
    var backgroundImage: Int?

    fun actions(actions: FlorisScreenActions)

    fun bottomBar(bottomBar: FlorisScreenBottomBar)

    fun content(content: FlorisScreenContent)

    fun floatingActionButton(fab: FlorisScreenFab)

    fun navigationIcon(navigationIcon: FlorisScreenNavigationIcon)
}

private class FlorisScreenScopeImpl : FlorisScreenScope {
    override var title: String by mutableStateOf("")
    override var navigationIconVisible: Boolean by mutableStateOf(true)
    override var previewFieldVisible: Boolean by mutableStateOf(false)
    override var scrollable: Boolean by mutableStateOf(true)
    override var iconSpaceReserved: Boolean by mutableStateOf(true)
    override var backgroundImage: Int? by mutableStateOf(null)

    private var actions: FlorisScreenActions = @Composable { }
    private var bottomBar: FlorisScreenBottomBar = @Composable { }
    private var content: FlorisScreenContent = @Composable { }
    private var fab: FlorisScreenFab = @Composable { }
    private var navigationIcon: FlorisScreenNavigationIcon = @Composable {
        val navController = LocalNavController.current
        FlorisIconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.autoMirrorForRtl(),
            icon = Icons.AutoMirrored.Filled.ArrowBack,
        )
    }

    override fun actions(actions: FlorisScreenActions) {
        this.actions = actions
    }

    override fun bottomBar(bottomBar: FlorisScreenBottomBar) {
        this.bottomBar = bottomBar
    }

    override fun content(content: FlorisScreenContent) {
        this.content = content
    }

    override fun floatingActionButton(fab: FlorisScreenFab) {
        this.fab = fab
    }

    override fun navigationIcon(navigationIcon: FlorisScreenNavigationIcon) {
        this.navigationIcon = navigationIcon
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun Render() {
        val context = LocalContext.current
        val previewFieldController = LocalPreviewFieldController.current
        val colorScheme = MaterialTheme.colorScheme

        SideEffect {
            val window = (context as Activity).window
            previewFieldController?.isVisible = previewFieldVisible
            window.statusBarColor = Color.Transparent.toArgb()
            if (AndroidVersion.ATLEAST_API29_Q) {
                window.navigationBarColor = Color.Transparent.toArgb()
                window.isNavigationBarContrastEnforced = true
            } else {
                window.navigationBarColor = colorScheme.scrim.toArgb()
            }
        }

        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

        // Settings look: a light grey page with every option in its own card (dark theme: dark grey page and cards)
        val isDarkPage = colorScheme.background.luminance() < 0.5f
        val pageColor = if (isDarkPage) Color(0xFF121212) else Color(0xFFEFEFF1)
        val cardColor = if (isDarkPage) Color(0xFF1E1E1E) else Color(0xFFF8F8FA)

        val screenGroupState = remember { PrefGroupState(contiguous = true) }
        CompositionLocalProvider(
            LocalPrefCardColor provides cardColor,
            LocalPrefGroupState provides screenGroupState,
        ) {
            val bgImage = backgroundImage
            var contentTop by remember { mutableFloatStateOf(0f) }
            Box(modifier = Modifier.fillMaxSize()) {
            if (bgImage != null) {
                ScreenPicture(bgImage, isDarkPage, contentTop)
            }
            Scaffold(
                modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                containerColor = if (bgImage != null) Color.Transparent else pageColor,
                topBar = {
                    FlorisAppBar(
                        title,
                        navigationIcon.takeIf { navigationIconVisible },
                        actions,
                        scrollBehavior,
                        containerColor = if (bgImage != null) Color.Transparent else pageColor,
                    )
                },
                bottomBar = bottomBar,
                floatingActionButton = fab,
            ) { innerPadding ->
                val scrollModifier = if (scrollable) {
                    Modifier.florisVerticalScroll()
                } else {
                    Modifier
                }
                PreferenceLayout(
                    FlorisPreferenceStore,
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxWidth()
                        .onGloballyPositioned { contentTop = it.positionInRoot().y }
                        .then(scrollModifier),
                    iconSpaceReserved = iconSpaceReserved,
                    content = content,
                )
            }
            }
        }
    }
}

/**
 * A picture behind the whole screen: its centre sits 56dp below the top of the content (behind the first row), it is
 * faded on the light page and darkened on the dark page; the rest of the page has the picture's own grey.
 */
@Composable
private fun ScreenPicture(drawableId: Int, dark: Boolean, contentTop: Float) {
    val bitmap = ImageBitmap.imageResource(drawableId)
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(if (dark) Color(0xFF333333) else Color(0xFFE8E8E8))
        val w = 640.dp.toPx()
        val h = w * bitmap.height / bitmap.width
        val left = size.width / 2f - 0.52f * w
        val top = contentTop + 56.dp.toPx() - 0.50f * h
        drawImage(
            image = bitmap,
            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
            dstSize = IntSize(w.roundToInt(), h.roundToInt()),
            alpha = if (dark) 1f else 0.55f,
            colorFilter = if (dark) ColorFilter.tint(Color.Black.copy(alpha = 0.78f), BlendMode.SrcOver) else null,
        )
    }
}
