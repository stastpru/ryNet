@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)

package dev.yzewe.rynet.ui

import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.core.VectorConverter
import androidx.compose.ui.composed
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.widthIn
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import dev.yzewe.rynet.core.Native
import dev.yzewe.rynet.data.Hwid
import dev.yzewe.rynet.data.PingMode
import dev.yzewe.rynet.data.RoutingMode
import dev.yzewe.rynet.data.ServerInfo
import dev.yzewe.rynet.data.ServerSort
import dev.yzewe.rynet.data.ServerView
import dev.yzewe.rynet.data.LiveChip
import dev.yzewe.rynet.data.Settings
import dev.yzewe.rynet.data.Group
import dev.yzewe.rynet.data.Profile
import dev.yzewe.rynet.data.SubClient
import dev.yzewe.rynet.plural
import dev.yzewe.rynet.tr
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SettingsPage(val icon: ImageVector, val shape: RoundedPolygon) {
    Network(Glyph.Route, MaterialShapes.Sunny),
    Servers(Glyph.Grid, MaterialShapes.Cookie9Sided),
    Ping(Glyph.Bolt, MaterialShapes.Cookie6Sided),
    Auto(Glyph.Auto, MaterialShapes.Cookie9Sided),
    Subscription(Glyph.Link, MaterialShapes.Clover4Leaf),
    App(Glyph.Palette, RoundedHexagon);

    val title: String
        get() = when (this) {
            Network -> tr("Сеть", "Network")
            Servers -> tr("Серверы", "Servers")
            Ping -> tr("Пинг и проверка", "Ping and checks")
            Auto -> tr("Автовыбор", "Auto select")
            Subscription -> tr("Подписки", "Subscriptions")
            App -> tr("Приложение", "App")
        }

    val summary: String
        get() = when (this) {
            Network -> tr("Маршрутизация, DNS, обход блокировок", "Routing, DNS, anti-censorship")
            Servers -> tr("Вид списка и сортировка", "List view and sorting")
            Ping -> tr("Способ замера, контроль связи", "Measure method, connection monitor")
            Auto -> tr("Лучший сервер, белые списки", "Best server, whitelists")
            Subscription -> tr("Автообновление, клиент, HWID", "Auto-update, client, HWID")
            App -> tr("Оформление, работа в фоне, резервная копия", "Look, background, backup")
        }
}

private val RoundedHexagon: RoundedPolygon = RoundedPolygon(6, rounding = CornerRounding(0.32f)).normalized()

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    version: String,
    onPage: (SettingsPage) -> Unit,
    onDiag: () -> Unit,
    onBack: () -> Unit
) {
    PageScaffold(tr("Настройки", "Settings"), onBack, bottom = 32.dp) {
        item {
            Column {
                Group(SettingsPage.entries.map { page -> Item(page.icon, page.shape, page.title, page.summary) { onPage(page) } }, circles = true)
            }
        }
        item {
            Column { Footer(version, onDiag) }
        }
    }
}

@Composable
fun SettingsTab(version: String, onPage: (SettingsPage) -> Unit, onDiag: () -> Unit, bottom: Dp, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)) {
            Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp)) {
                Text(
                    tr("Настройки", "Settings"),
                    style = MaterialTheme.typography.displaySmall,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 8.dp, top = 24.dp, bottom = 20.dp)
                )
                Column {
                    Group(SettingsPage.entries.map { page -> Item(page.icon, page.shape, page.title, page.summary) { onPage(page) } }, circles = true)
                }
            }
            Spacer(Modifier.height(40.dp))
            Spacer(Modifier.weight(1f))
            Box { FooterBand(version, onDiag, bottom) }
        }
    }
}

@Composable
private fun FooterBand(version: String, onDiag: () -> Unit, bottom: Dp) {
    val c = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val wave = 6.dp
    Column(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                val a = wave.toPx()
                val n = (size.width / 80.dp.toPx()).roundToInt().coerceAtLeast(3)
                val len = size.width / n
                val path = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, a)
                    var x = 0f
                    while (x <= size.width) {
                        lineTo(x, a - a * cos(x / len * 6.2831855f))
                        x += 2f
                    }
                    lineTo(size.width, a - a * cos(size.width / len * 6.2831855f))
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(path, c.surfaceContainerLow)
            }
            .focusProperties { canFocus = false }
            .combinedClickable(
                interactionSource = null,
                indication = null,
                onClick = {},
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDiag()
                }
            )
            .padding(top = wave * 2 + 24.dp, bottom = bottom + 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ryNet", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, color = c.primary, maxLines = 1)
        Text(
            tr("Версия $version", "Version $version"),
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsPageScreen(
    page: SettingsPage,
    settings: Settings,
    defaultHwid: String,
    onChange: (Settings) -> Unit,
    onOpen: (Screen) -> Unit,
    onBack: () -> Unit
) {
    var hwidDialog by remember { mutableStateOf(false) }
    var sendDialog by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    var promotionAllowed by remember { mutableStateOf(true) }
    if (android.os.Build.VERSION.SDK_INT >= Settings.LIVE_UPDATE_SDK) {
        androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
            promotionAllowed = runCatching { ctx.getSystemService(android.app.NotificationManager::class.java).canPostPromotedNotifications() }.getOrDefault(true)
            onPauseOrDispose {}
        }
    }
    PageScaffold(page.title, onBack = onBack) {
        item {
            Column {
                when (page) {
                    SettingsPage.Servers -> ServersGroup(settings, onChange)

                    SettingsPage.Network -> {
                        RoutingGroup(settings, onChange, onOpen)
                        NetworkGroup(settings, onChange)
                    }

                    SettingsPage.Ping -> {
                        PingGroup(settings, onChange)
                        HealthGroup(settings, onChange)
                    }

                    SettingsPage.Auto -> AutoGroup(settings, onChange)

                    SettingsPage.Subscription -> {
                        Header(tr("Обновление", "Updates"))
                        Group(
                            listOf(
                                Item(
                                    Glyph.Refresh,
                                    MaterialShapes.Cookie9Sided,
                                    tr("Автообновление", "Auto-update"),
                                    tr("Обновлять подписки в фоне", "Refresh subscriptions in the background"),
                                    settings.autoUpdate
                                ) { onChange(settings.copy(autoUpdate = !settings.autoUpdate)) },
                                Item(
                                    Glyph.Bell,
                                    MaterialShapes.Cookie6Sided,
                                    tr("Уведомления об обновлении", "Update notifications"),
                                    tr("Показывать число серверов после обновления", "Show server count after an update"),
                                    settings.refreshNotices
                                ) { onChange(settings.copy(refreshNotices = !settings.refreshNotices)) }
                            )
                        )
                        SubClientBlock(settings.subClient, settings.subHeaders) { client, headers -> onChange(settings.copy(subClient = client, subHeaders = headers)) }
                        Group(
                            items = listOf(
                                Item(
                                    Glyph.Send,
                                    MaterialShapes.Cookie7Sided,
                                    tr("Отправлять HWID", "Send HWID"),
                                    tr("Передавать ID устройства для учёта лимита подключений", "Send device ID to track connection limits"),
                                    settings.sendHwid
                                ) { onChange(settings.copy(sendHwid = !settings.sendHwid)) },
                                Item(
                                    Glyph.Smartphone,
                                    MaterialShapes.Square,
                                    "HWID",
                                    settings.hwid.ifBlank { tr("$defaultHwid · по\u00A0умолчанию", "$defaultHwid · default") }
                                ) { hwidDialog = true }
                            )
                        )
                    }

                    SettingsPage.App -> {
                        Group(
                            listOf(
                                Item(Glyph.Palette, MaterialShapes.Flower, tr("Оформление", "Appearance"), tr("Тема, цвета и иконка", "Theme, colors and icon")) {
                                    ctx.startActivity(SettingsActivity.appearance(ctx))
                                }
                            )
                        )
                        Header(tr("Работа", "Behavior"))
                        Group(
                            top = {
                                DropdownChecks(
                                    Glyph.TimerOff,
                                    tr("Автопауза и отключение", "Auto-pause and disconnect"),
                                    listOf(VPN_OFF_WIFI, VPN_OFF_LOCK),
                                    setOfNotNull(VPN_OFF_WIFI.takeIf { settings.wifiPause }, VPN_OFF_LOCK.takeIf { settings.lockOff }),
                                    { if (it == VPN_OFF_WIFI) tr("Пауза в Wi-Fi", "Pause on Wi-Fi") else tr("Через 30 мин без экрана", "30 min after screen off") },
                                    none = tr("Никогда", "Never")
                                ) { o, on -> onChange(if (o == VPN_OFF_WIFI) settings.copy(wifiPause = on) else settings.copy(lockOff = on)) }
                            },
                            items = listOfNotNull(
                                Item(
                                    Glyph.Power,
                                    MaterialShapes.Gem,
                                    tr("Автоподключение при запуске", "Auto-connect on launch"),
                                    tr("Включать VPN сразу после перезагрузки телефона", "Connect VPN right after phone reboot"),
                                    settings.autostart
                                ) { onChange(settings.copy(autostart = !settings.autostart)) },
                                Item(
                                    Glyph.Awake,
                                    MaterialShapes.Cookie6Sided,
                                    tr("Не засыпать в\u00A0фоне", "Stay awake in background"),
                                    tr("Связь при выключенном экране, выше расход батареи", "Keeps connection off-screen, higher battery drain"),
                                    settings.background
                                ) { onChange(settings.copy(background = !settings.background)) },
                                Item(
                                    Glyph.Remote,
                                    MaterialShapes.Burst,
                                    tr("Внешнее управление", "External control"),
                                    tr("Tasker и MacroDroid смогут включать и выключать VPN", "Tasker and MacroDroid can turn the VPN on and off"),
                                    settings.remoteControl
                                ) { onChange(settings.copy(remoteControl = !settings.remoteControl)) },
                                Item(
                                    Glyph.Upload,
                                    MaterialShapes.Gem,
                                    tr("Отправка логов", "Send logs"),
                                    tr("Подробные отчёты помогут быстрее исправлять ошибки", "Detailed reports help fix bugs faster"),
                                    settings.sendLogs
                                ) { if (settings.sendLogs) onChange(settings.sendingLogs(false)) else sendDialog = true }
                            )
                        )
                        Header(tr("Уведомление", "Notification"))
                        Group(
                            items = listOfNotNull(
                                Item(
                                    Glyph.Bell,
                                    MaterialShapes.Cookie7Sided,
                                    tr("Подробное уведомление", "Detailed notification"),
                                    tr("Скорость и трафик прямо в уведомлении", "Speed and traffic right in the notification"),
                                    settings.notifyDetails
                                ) { onChange(settings.copy(notifyDetails = !settings.notifyDetails)) },
                                Item(
                                    Glyph.Timer,
                                    MaterialShapes.Cookie9Sided,
                                    tr("Live Update", "Live Update"),
                                    tr("Показатель подключения в строке состояния", "Connection info in the status bar"),
                                    settings.liveUpdate
                                ) { onChange(settings.copy(liveUpdate = !settings.liveUpdate)) }.takeIf { android.os.Build.VERSION.SDK_INT >= Settings.LIVE_UPDATE_SDK },
                                Item(
                                    Glyph.TimerOff,
                                    MaterialShapes.Cookie9Sided,
                                    tr("Live Update выключен в системе", "Live Update is off in system settings"),
                                    tr("Нажмите, чтобы разрешить его для ryNet", "Tap to allow it for ryNet"),
                                    action = true
                                ) {
                                    runCatching {
                                        ctx.startActivity(
                                            Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, ctx.packageName)
                                        )
                                    }
                                }.takeIf { android.os.Build.VERSION.SDK_INT >= Settings.LIVE_UPDATE_SDK && settings.liveUpdate && !promotionAllowed }
                            ),
                            after = {
                                if (android.os.Build.VERSION.SDK_INT >= Settings.LIVE_UPDATE_SDK) {
                                    Reveal(settings.liveUpdate) {
                                        SegmentDivider()
                                        LiveChipPreview(settings.liveChip) { onChange(settings.copy(liveChip = it)) }
                                    }
                                }
                            }
                        )
                        BackupSection(onImported = onChange)
                        UpdateSection()
                    }
                }
            }
        }
    }
    if (sendDialog) SendLogsDialog(onConfirm = { onChange(settings.sendingLogs(true)) }, onDismiss = { sendDialog = false })
    if (hwidDialog) {
        HwidDialog(settings.hwid, defaultHwid, onDismiss = { hwidDialog = false }) {
            onChange(settings.copy(hwid = it))
            hwidDialog = false
        }
    }
}

private const val VPN_OFF_WIFI = 1

private const val VPN_OFF_LOCK = 2

@Composable
internal fun RoutingGroup(settings: Settings, onChange: (Settings) -> Unit, onOpen: (Screen) -> Unit) {
    val count = settings.rules.size + settings.sets.size + settings.userRules.lines().count { it.isNotBlank() && !it.trim().startsWith("#") }
    ChoiceBlock(
        tr("Маршрутизация", "Routing"),
        RoutingMode.selectable,
        settings.routing,
        { it.title },
        { it.summary }
    ) { onChange(settings.copy(routing = it)) }
    Group(
        listOf(
            Item(
                Glyph.Edit,
                MaterialShapes.Pill,
                tr("Правила", "Rules"),
                when {
                    count > 0 -> plural(count, "правило", "правила", "правил", "rule")
                    settings.routing == RoutingMode.Direct -> tr("Какие сайты и приложения идут через VPN", "Which sites and apps use the VPN")
                    else -> tr("Свои правила для сайтов и приложений", "Custom rules for sites and apps")
                }
            ) { onOpen(Screen.Rules) }
        )
    )
}

@Composable
private fun ServersGroup(settings: Settings, onChange: (Settings) -> Unit) {
    ServersPreview(settings)
    ChoiceBlock(tr("Вид списка", "List view"), ServerView.entries, settings.view, { it.title }) { onChange(settings.copy(view = it)) }
    val width = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
    val shown = settings.grid.takeIf { it.fixed(width) != null } ?: dev.yzewe.rynet.data.ServerGrid.entries.first { it.columns == adaptiveColumns(width) }
    ChoiceBlock(tr("Колонки", "Columns"), dev.yzewe.rynet.data.ServerGrid.entries.filter { it.columns != null && (it.columns < 3 || width >= 560) }, shown, { it.title }) { onChange(settings.copy(grid = it)) }
    Group(
        items = listOf(
            Item(
                Glyph.Flag,
                MaterialShapes.Pill,
                tr("Флаг по IP выхода", "Flag by exit IP"),
                tr("Определяется через внешний сервис, точнее названия", "Detected via an external service, more accurate than the name"),
                settings.exitFlags
            ) { onChange(settings.copy(exitFlags = !settings.exitFlags)) }
        )
    )
    ChoiceBlock(tr("Сортировка", "Sorting"), ServerSort.entries, settings.sort, { it.title }) { onChange(settings.copy(sort = it)) }
    ChoiceBlock(tr("Подпись в карточке", "Card caption"), ServerInfo.entries, settings.serverInfo, { it.title }) { onChange(settings.copy(serverInfo = it)) }
}

@Composable
private fun SubClientBlock(client: SubClient, headers: String, onChange: (SubClient, String) -> Unit) {
    var text by rememberSaveable { mutableStateOf(headers) }
    val latest by rememberUpdatedState(onChange)
    LaunchedEffect(text) {
        if (text == headers) return@LaunchedEffect
        delay(400)
        latest(SubClient.Custom, text.trim())
    }
    ChoiceBlock(
        tr("Клиент подписки", "Subscription client"),
        SubClient.entries,
        client,
        { it.title },
        extra = { m ->
            Reveal(m == SubClient.Custom) {
                TextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("User-Agent: Happ/4.3.0\nX-Client: ryNet", fontFamily = FontFamily.Monospace) },
                    minLines = 2,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    shape = RoundedCornerShape(Segments.Outer),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.card,
                        unfocusedContainerColor = MaterialTheme.colorScheme.card
                    ),
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp).remoteField(RoundedCornerShape(Segments.Outer))
                )
            }
        }
    ) { latest(it, text.trim()) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Footer(version: String, onDiag: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 40.dp, bottom = 8.dp)
            .focusProperties { canFocus = false }
            .combinedClickable(
                interactionSource = null,
                indication = null,
                onClick = {},
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDiag()
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(Modifier.fillMaxWidth(0.5f).height(12.dp)) {
            val a = size.height * 0.3f
            val len = size.width / 6f
            val mid = size.height / 2
            val path = Path().apply {
                moveTo(0f, mid)
                var x = 0f
                while (x <= size.width) {
                    lineTo(x, mid + a * sin(x / len * 6.2831855f))
                    x += 1.5f
                }
            }
            drawPath(path, c.outline, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "ryNet $version",
            style = MaterialTheme.typography.labelMedium,
            color = c.onSurfaceVariant
        )
    }
}

private val PreviewServers by lazy {
    listOf(
        Profile("fi", "Финляндия", "\uD83C\uDDEB\uD83C\uDDEE", Group.Main, "REALITY", true, emptyList(), description = tr("Хельсинки", "Helsinki")),
        Profile("nl", "Нидерланды", "\uD83C\uDDF3\uD83C\uDDF1", Group.Main, "XHTTP", true, emptyList(), description = tr("Амстердам", "Amsterdam")),
        Profile("de", "Германия", "\uD83C\uDDE9\uD83C\uDDEA", Group.Main, "gRPC", true, emptyList(), description = tr("Франкфурт", "Frankfurt")),
        Profile("se", "Швеция", "\uD83C\uDDF8\uD83C\uDDEA", Group.Main, "Hysteria 2", true, emptyList(), description = tr("Стокгольм", "Stockholm"))
    )
}

private val PreviewPings = mapOf("fi" to 91, "nl" to 48, "de" to 120, "se" to 63)

@Composable
private fun ServersPreview(settings: Settings) {
    val c = MaterialTheme.colorScheme
    fun order(list: List<Profile>) = when (settings.sort) {
        ServerSort.Ping -> list.sortedBy { PreviewPings[it.remarks] }
        ServerSort.Name -> list.sortedBy { it.name }
        else -> list
    }
    val groups = listOf(order(PreviewServers.take(2)), order(PreviewServers.drop(2)))
    val single = order(PreviewServers)
    val grouped = settings.view == ServerView.Groups
    val titles = listOf(tr("Основные", "Main"), tr("Резерв", "Reserve"))
    val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 16.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(c.surfaceContainerLow)
            .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())
            .padding(12.dp)
    ) {
        val cols = adaptiveColumns((maxWidth + 24.dp).value.toInt(), settings.grid.fixed(androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp))
        androidx.compose.ui.layout.Layout(
            content = {
                titles.forEachIndexed { i, t ->
                    val shown by androidx.compose.animation.core.animateFloatAsState(if (grouped) 1f else 0f, fade, label = "previewHeader")
                    Text(
                        "$t · ${groups[i].size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.primary,
                        modifier = Modifier.layoutId("h$i").graphicsLayer { alpha = shown }.padding(start = 4.dp, top = 4.dp, bottom = 8.dp)
                    )
                }
                for (p in PreviewServers) {
                    androidx.compose.runtime.key(p.remarks) {
                        Box(Modifier.layoutId(p.remarks).glide()) {
                            androidx.compose.animation.Crossfade(settings.serverInfo, animationSpec = fade, label = "previewInfo") { info ->
                                ServerTile(p, PreviewPings[p.remarks], null, p.remarks == "nl", cols == 1, info, Modifier.focusProperties { canFocus = false }) {}
                            }
                        }
                    }
                }
            }
        ) { measurables, cons ->
            val gap = 8.dp.roundToPx()
            val colW = (cons.maxWidth - gap * (cols - 1)) / cols
            val heads = measurables.filter { (it.layoutId as String).startsWith("h") }.map { it.measure(androidx.compose.ui.unit.Constraints(maxWidth = cons.maxWidth)) }
            val tiles = measurables.filter { !(it.layoutId as String).startsWith("h") }.associate { it.layoutId as String to it.measure(androidx.compose.ui.unit.Constraints.fixedWidth(colW)) }
            val tileH = tiles.values.maxOf { it.height }
            val headY = IntArray(heads.size)
            val at = HashMap<String, IntOffset>()
            var y = 0
            groups.forEachIndexed { g, list ->
                headY[g] = y
                y += heads[g].height
                list.chunked(cols).forEach { row ->
                    row.forEachIndexed { i, p -> if (grouped) at[p.remarks] = IntOffset(i * (colW + gap), y) }
                    y += tileH + gap
                }
            }
            val rows = (single.size + cols - 1) / cols
            val total = if (grouped) y - gap else rows * (tileH + gap) - gap
            if (!grouped) single.forEachIndexed { i, p -> at[p.remarks] = IntOffset((i % cols) * (colW + gap), (i / cols) * (tileH + gap)) }
            layout(cons.maxWidth, total) {
                heads.forEachIndexed { g, h -> h.placeRelative(0, headY[g]) }
                tiles.forEach { (id, t) -> t.placeRelative(at[id] ?: IntOffset.Zero) }
            }
        }
    }
}

private fun Modifier.glide(): Modifier = composed {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val scope = rememberCoroutineScope()
    var target by remember { mutableStateOf<IntOffset?>(null) }
    val anim = remember { mutableStateOf<androidx.compose.animation.core.Animatable<IntOffset, androidx.compose.animation.core.AnimationVector2D>?>(null) }
    onPlaced { target = it.positionInParent().round() }.offset {
        val t = target ?: return@offset IntOffset.Zero
        val a = anim.value ?: androidx.compose.animation.core.Animatable(t, IntOffset.VectorConverter).also { anim.value = it }
        if (a.targetValue != t) scope.launch { a.animateTo(t, spec) }
        a.value - t
    }
}

@Composable
private fun LiveChipPreview(chip: LiveChip, onSelect: (LiveChip) -> Unit) {
    val c = MaterialTheme.colorScheme
    val view = LocalView.current
    var open by remember { mutableStateOf(false) }
    val turn by androidx.compose.animation.core.animateFloatAsState(if (open) 180f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "liveTurn")
    GroupCard {
        Box {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("09:06", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"), color = c.onSurface)
                Spacer(Modifier.width(10.dp))
                Box {
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(c.primary)
                            .clickable {
                                view.haptic(Haptic.Tap)
                                open = true
                            }
                            .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())
                            .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(androidx.compose.ui.res.painterResource(dev.yzewe.rynet.R.drawable.ic_shield), null, tint = c.onPrimary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        androidx.compose.animation.AnimatedContent(chip, label = "liveChip") { k ->
                            Text(k.example, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"), color = c.onPrimary)
                        }
                        Spacer(Modifier.width(4.dp))
                        Icon(Glyph.ArrowDown, null, tint = c.onPrimary, modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = turn })
                    }
                    PickMenu(open, LiveChip.entries, { it == chip }, { it.title }, { it.example }, ::liveChipIcon, onDismiss = { open = false }) {
                        open = false
                        if (it != chip) onSelect(it)
                    }
                }
                Spacer(Modifier.weight(1f))
                Icon(Glyph.Wifi, null, tint = c.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Icon(Glyph.Battery, null, tint = c.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
        }
    }
}

private fun liveChipIcon(k: LiveChip) = when (k) {
    LiveChip.Timer -> Glyph.Timer
    LiveChip.Flag -> Glyph.Flag
    LiveChip.Ping -> Glyph.Ping
    LiveChip.Traffic -> Glyph.Data
    LiveChip.Connections -> Glyph.Lan
}
