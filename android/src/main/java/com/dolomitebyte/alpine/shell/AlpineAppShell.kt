package com.dolomitebyte.alpine.shell

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.AlpineBottomTabItem
import com.dolomitebyte.alpine.components.AlpineBottomTabs
import com.dolomitebyte.alpine.components.AlpineCollapsingAppBar
import com.dolomitebyte.alpine.components.alpineStatusBarsPadding
import com.dolomitebyte.alpine.components.AlpineDrawerAccountHeader
import com.dolomitebyte.alpine.components.AlpineDrawerDefaults
import com.dolomitebyte.alpine.components.AlpineDrawerFooter
import com.dolomitebyte.alpine.components.AlpineDrawerHeader
import com.dolomitebyte.alpine.components.AlpineDrawerItem
import com.dolomitebyte.alpine.components.AlpineNavigationDrawer
import com.dolomitebyte.alpine.components.AlpineText
import com.dolomitebyte.alpine.components.R
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import kotlinx.coroutines.launch

private enum class ShellPage { Tabs, Settings, MoreApps, Account, Pro, Backup }

/**
 * Finished app chrome. Apps pass [AppShellConfig] and content screens only.
 * Drawer, tabs, header, settings, backup entry, account, more apps, and banner
 * are owned here.
 */
@Composable
fun AlpineAppShell(
    config: AppShellConfig,
    selectedTabId: String,
    onTabSelected: (String) -> Unit,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    detailTitle: String? = null,
    onDetailBack: (() -> Unit)? = null,
    onForeground: (() -> Unit)? = null,
    content: @Composable (tabId: String) -> Unit,
) {
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner, onForeground) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START) onForeground?.invoke()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    AlpineTheme(darkTheme = darkTheme) {
        AlpineAppShellContent(
            config = config,
            selectedTabId = selectedTabId,
            onTabSelected = onTabSelected,
            darkTheme = darkTheme,
            modifier = modifier,
            detailTitle = detailTitle,
            onDetailBack = onDetailBack,
            content = content,
        )
    }
}

@Composable
private fun AlpineAppShellContent(
    config: AppShellConfig,
    selectedTabId: String,
    onTabSelected: (String) -> Unit,
    darkTheme: Boolean,
    modifier: Modifier,
    detailTitle: String?,
    onDetailBack: (() -> Unit)?,
    content: @Composable (tabId: String) -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val reducedMotion = rememberAlpineShellReducedMotion()
    val density = LocalDensity.current
    val tabSlidePx = with(density) { AlpineShellMotion.TabSlideDp.dp.roundToPx() }
    var page by rememberSaveable { mutableStateOf(ShellPage.Tabs) }
    val selectedTab = config.tabs.firstOrNull { it.id == selectedTabId } ?: config.tabs.first()
    val scrollOffsets = rememberShellScrollOffsets()
    val destinationKey = shellDestinationKey(
        settings = page == ShellPage.Settings || (page == ShellPage.Tabs && selectedTab.id == config.settingsTabId),
        pageName = page.name,
        tabId = selectedTab.id,
    )
    val settingsScrollState = rememberShellScrollState("settings")
    val tabScrollStates = config.tabs.associate { tab -> tab.id to rememberShellScrollState("tab:${tab.id}") }
    val pageScrollStates = ShellPage.entries.associate { entry -> entry.name to rememberShellScrollState("page:${entry.name}") }
    val scrollState = when {
        destinationKey == "settings" -> settingsScrollState
        destinationKey.startsWith("page:") -> pageScrollStates.getValue(page.name)
        else -> tabScrollStates[selectedTab.id] ?: settingsScrollState
    }
    val collapseProgress = shellCollapseProgress(scrollState, scrollOffsets.offset(destinationKey))
    val closeDrawer: () -> Unit = { scope.launch { drawerState.close() } }

    fun open(next: ShellPage) {
        page = next
        closeDrawer()
    }

    androidx.compose.runtime.LaunchedEffect(config.settingsRequest) {
        if (config.settingsRequest > 0) {
            page = ShellPage.Settings
        }
    }

    if (detailTitle != null && onDetailBack != null) {
        Column(modifier.fillMaxSize().background(colors.bg)) {
            AlpineCollapsingAppBar(
                title = detailTitle,
                collapseProgress = 1f,
                darkTheme = darkTheme,
                navigationIcon = {
                    IconButton(onClick = onDetailBack, modifier = Modifier.testTag("shell_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.alpine_nav_back), tint = colors.textPrimary)
                    }
                },
            )
            Box(Modifier.weight(1f).fillMaxWidth()) { content(selectedTab.id) }
        }
        return
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        modifier = modifier,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = AlpineDrawerDefaults.containerColor(darkTheme),
                drawerShape = RectangleShape,
                modifier = Modifier.width(AlpineDrawerDefaults.Width).fillMaxHeight(),
            ) {
                val items = config.drawerItems?.map { item ->
                    AlpineDrawerItem(item.id, item.label, item.icon, subtitle = item.subtitle)
                } ?: buildList {
                    config.tabs.filter { it.id != config.settingsTabId }.forEach { tab ->
                        add(
                            AlpineDrawerItem(
                                id = tab.id,
                                label = tab.label,
                                subtitle = tab.drawerSubtitle,
                                icon = tab.icon,
                            ),
                        )
                    }
                    config.extraMenuItems.forEach { item ->
                        add(AlpineDrawerItem(item.id, item.label, item.icon, subtitle = item.subtitle))
                    }
                    if (!config.account.cloudBackupActive && !config.account.proActive) {
                        add(
                            AlpineDrawerItem(
                                id = "backup",
                                label = stringResource(R.string.alpine_shell_backup),
                                subtitle = stringResource(R.string.alpine_shell_backup_summary),
                                icon = { tint ->
                                    Icon(
                                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_shell_backup),
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            ),
                        )
                    }
                    add(
                        AlpineDrawerItem(
                            id = "settings",
                            label = stringResource(R.string.alpine_shell_settings),
                            subtitle = stringResource(R.string.alpine_shell_settings_sub),
                            icon = { tint ->
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_shell_settings),
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        ),
                    )
                }
                AlpineNavigationDrawer(
                    items = items,
                    selectedId = config.selectedDrawerId ?: when (page) {
                        ShellPage.Settings -> "settings"
                        ShellPage.Backup -> "backup"
                        else -> selectedTab.id
                    },
                    onItemSelected = { id ->
                        val custom = config.drawerItems?.firstOrNull { it.id == id }
                        when {
                            custom != null -> {
                                custom.onClick()
                                closeDrawer()
                            }
                            id == "settings" -> open(ShellPage.Settings)
                            id == "backup" -> open(ShellPage.Backup)
                            else -> {
                                config.extraMenuItems.firstOrNull { it.id == id }?.onClick?.invoke()
                                if (config.tabs.any { it.id == id }) {
                                    page = ShellPage.Tabs
                                    onTabSelected(id)
                                }
                                closeDrawer()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize().testTag("alpine_shell_drawer"),
                    darkTheme = darkTheme,
                    header = {
                        AlpineDrawerHeader(
                            brandMark = {
                                Box(
                                    Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center,
                                ) { config.brandMark() }
                            },
                            title = config.appName,
                            onClose = closeDrawer,
                            closeContentDescription = stringResource(R.string.alpine_nav_close),
                            darkTheme = darkTheme,
                        )
                        if (config.accountHeader != null) {
                            config.accountHeader.invoke()
                        } else {
                            AlpineShellAccountBlock(
                                account = config.account,
                                darkTheme = darkTheme,
                                onSignIn = { open(ShellPage.Account) },
                                onDiscoverPro = { open(ShellPage.Pro) },
                            )
                        }
                    },
                    footer = {
                        AlpineDrawerFooter(
                            versionLabel = config.versionLabel,
                            brand = "DolomiteByte",
                            darkTheme = darkTheme,
                            moreAppsLabel = stringResource(R.string.alpine_drawer_more_apps),
                            onMoreAppsClick = { open(ShellPage.MoreApps) },
                        )
                    },
                )
            }
        },
    ) {
        Scaffold(
            containerColor = colors.bg,
            // The app bar applies the status-bar inset once. Scaffold must not
            // add the same inset again, or the header gains an empty band and
            // the large title slides under the bar.
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Column {
                    if (config.banner != null) {
                        config.banner.invoke()
                    } else if (config.showBanner && !config.bannerAdUnitId.isNullOrBlank() && !config.account.proActive) {
                        com.dolomitebyte.alpine.components.AlpineAdBannerSlot(
                            label = "",
                            actionLabel = "",
                            onAction = {},
                            darkTheme = darkTheme,
                            horizontalInset = 20.dp,
                        ) {
                            AlpineBannerSlot(config.bannerAdUnitId)
                        }
                    }
                    AlpineBottomTabs(
                        items = config.tabs.map { tab ->
                            AlpineBottomTabItem(
                                label = tab.label,
                                icon = { tint -> AlpineShellFilledTabIcon(tab.filledIcon, tint) },
                            )
                        },
                        selectedIndex = if (page == ShellPage.Tabs) {
                            config.tabs.indexOfFirst { it.id == selectedTab.id }.coerceAtLeast(0)
                        } else {
                            -1
                        },
                        onTabSelected = { index ->
                            page = ShellPage.Tabs
                            onTabSelected(config.tabs[index].id)
                        },
                        darkTheme = darkTheme,
                    )
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).background(colors.bg)) {
                val headerTitle = config.headerTitle ?: when (page) {
                    ShellPage.Settings -> stringResource(R.string.alpine_shell_settings)
                    ShellPage.MoreApps -> stringResource(R.string.alpine_drawer_more_apps)
                    ShellPage.Account -> stringResource(R.string.alpine_shell_account)
                    ShellPage.Pro -> stringResource(R.string.alpine_shell_discover_pro)
                    ShellPage.Backup -> stringResource(R.string.alpine_shell_backup)
                    ShellPage.Tabs -> selectedTab.label
                }
                val showBack = page != ShellPage.Tabs && page != ShellPage.Settings
                CompositionLocalProvider(LocalAppShellScrollState provides scrollState) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollOffsets.connection(destinationKey)),
                    ) {
                    AnimatedContent(
                        targetState = page to selectedTab.id,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (config.contentClearsHeader) {
                                    Modifier.alpineStatusBarsPadding().padding(top = 56.dp)
                                } else {
                                    Modifier
                                },
                            )
                            .testTag("alpine_shell_pager"),
                        transitionSpec = {
                            if (reducedMotion) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                val from = config.tabs.indexOfFirst { it.id == initialState.second }.coerceAtLeast(0)
                                val to = config.tabs.indexOfFirst { it.id == targetState.second }.coerceAtLeast(0)
                                val dir = if (to >= from) 1 else -1
                                (
                                    fadeIn(tween(AlpineShellMotion.TabEnterMs, AlpineShellMotion.TabEnterDelayMs)) +
                                        slideInHorizontally(
                                            tween(AlpineShellMotion.TabEnterMs, AlpineShellMotion.TabEnterDelayMs, AlpineShellMotion.Decelerate),
                                        ) { dir * tabSlidePx }
                                    ) togetherWith (
                                    fadeOut(tween(AlpineShellMotion.TabExitMs)) +
                                        slideOutHorizontally(tween(AlpineShellMotion.TabExitMs, easing = AlpineShellMotion.Accelerate)) { -dir * tabSlidePx }
                                    )
                            }
                        },
                        label = "alpineShellTab",
                    ) { (currentPage, tabId) ->
                        val pageScroll = when {
                            currentPage == ShellPage.Settings || tabId == config.settingsTabId -> settingsScrollState
                            currentPage != ShellPage.Tabs -> pageScrollStates.getValue(currentPage.name)
                            else -> tabScrollStates[tabId] ?: settingsScrollState
                        }
                        CompositionLocalProvider(LocalAppShellScrollState provides pageScroll) {
                        when (currentPage) {
                            ShellPage.Settings -> AlpineShellSettings(
                                config.copy(onOpenMoreApps = config.onOpenMoreApps ?: { page = ShellPage.MoreApps }),
                                darkTheme,
                                settingsScrollState,
                                clearHeader = !config.contentClearsHeader,
                            )
                            ShellPage.MoreApps -> config.moreApps { page = ShellPage.Tabs }
                            ShellPage.Account -> config.accountScreen { page = ShellPage.Tabs }
                            ShellPage.Pro -> config.proScreen { page = ShellPage.Tabs }
                            ShellPage.Backup -> config.backupScreen { page = ShellPage.Tabs }
                            ShellPage.Tabs -> if (tabId == config.settingsTabId) {
                                if (config.settingsContent != null) {
                                    config.settingsContent.invoke()
                                } else {
                                    AlpineShellSettings(
                                        config.copy(onOpenMoreApps = config.onOpenMoreApps ?: { page = ShellPage.MoreApps }),
                                        darkTheme,
                                        settingsScrollState,
                                        clearHeader = !config.contentClearsHeader,
                                    )
                                }
                            } else {
                                content(tabId)
                            }
                        }
                        }
                    }
                    }
                }
                AlpineCollapsingAppBar(
                    title = headerTitle,
                    collapseProgress = when {
                        showBack -> 1f
                        else -> collapseProgress
                    },
                    darkTheme = darkTheme,
                    modifier = Modifier.align(Alignment.TopCenter).testTag("alpine_shell_header"),
                    navigationIcon = {
                        if (showBack) {
                            IconButton(onClick = { page = ShellPage.Tabs }, modifier = Modifier.testTag("shell_back")) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.alpine_nav_back), tint = colors.textPrimary)
                            }
                        } else {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("open_drawer"),
                            ) {
                                Icon(Icons.Rounded.Menu, stringResource(R.string.alpine_shell_open_drawer), tint = colors.textPrimary)
                            }
                        }
                    },
                    actions = config.headerActions,
                )
            }
        }
    }

    BackHandler(enabled = drawerState.isOpen || page != ShellPage.Tabs || selectedTabId != config.tabs.first().id) {
        when {
            drawerState.isOpen -> closeDrawer()
            page != ShellPage.Tabs -> page = ShellPage.Tabs
            else -> onTabSelected(config.tabs.first().id)
        }
    }
}
