# CODEBASE.md: NetPulse Semantic Digest

> **Notice**: AI-optimized semantic index. Do not write narrative prose. Keep token density high.

## 1. System Topology & Data Flow
```text
Entrypoint ──> CLI/Parser ──> Domain Logic ──> Infra/IO
```

## 2. Global Constraints & Architecture Patterns
- **Primary Language**: Kotlin / Android (Gradle)
- **Architectural Paradigm**: Role-based (domain/, infra/, api/cli/, tui/)
- **Hard Constraints**: <400 lines/file, <60 lines/fn, zero production unwrap(), 0 warnings.
- **Target Distribution**: Linux x86_64 standalone binary

## 3. Module & Interface Skeleton

### `app/src/main/java/com/netpulse/app/MainActivity.kt` (Role: general, Lines: 144)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/MainActivity.kt
- **Imports**: import android.Manifest, import android.content.Intent, import android.content.pm.PackageManager, import android.os.Build, import android.os.Bundle, import android.util.Log, import androidx.activity.ComponentActivity, import androidx.activity.compose.rememberLauncherForActivityResult, import androidx.activity.compose.setContent, import androidx.activity.enableEdgeToEdge, import androidx.activity.result.contract.ActivityResultContracts, import androidx.compose.foundation.layout.fillMaxSize, import androidx.compose.foundation.layout.padding, import androidx.compose.material.icons.Icons, import androidx.compose.material.icons.rounded.BatteryChargingFull, import androidx.compose.material.icons.rounded.Settings, import androidx.compose.material.icons.rounded.Speed, import androidx.compose.material3.ExperimentalMaterial3Api, import androidx.compose.material3.Icon, import androidx.compose.material3.MaterialTheme, import androidx.compose.material3.NavigationBar, import androidx.compose.material3.NavigationBarItem, import androidx.compose.material3.Scaffold, import androidx.compose.material3.Text, import androidx.compose.material3.TopAppBar, import androidx.compose.material3.TopAppBarDefaults, import androidx.compose.runtime.Composable, import androidx.compose.runtime.LaunchedEffect, import androidx.compose.runtime.getValue, import androidx.compose.runtime.mutableIntStateOf, import androidx.compose.runtime.saveable.rememberSaveable, import androidx.compose.runtime.setValue, import androidx.compose.ui.Modifier, import androidx.compose.ui.graphics.vector.ImageVector, import androidx.core.content.ContextCompat, import androidx.lifecycle.lifecycleScope, import com.netpulse.app.core.Constants, import com.netpulse.app.core.recoverMonitoringFailure, import com.netpulse.app.service.NetPulseService, import com.netpulse.app.ui.guide.BatteryGuideRoute, import com.netpulse.app.ui.home.HomeRoute, import com.netpulse.app.ui.settings.SettingsRoute, import com.netpulse.app.ui.theme.NetPulseTheme, import kotlinx.coroutines.launch
- **Types & Enums**:
  ```kotlin
  class MainActivity : ComponentActivity()
  private enum class NavTab(val title: String, val icon: ImageVector)
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onCreate(savedInstanceState: Bundle?)
  override fun onStart()
  ```

### `app/src/main/java/com/netpulse/app/NetPulseApp.kt` (Role: general, Lines: 43)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/NetPulseApp.kt
- **Imports**: import android.app.Application, import com.netpulse.app.core.NetworkMonitor, import com.netpulse.app.data.repository.PreferencesRepositoryImpl, import com.netpulse.app.data.repository.UsageRepositoryImpl, import com.netpulse.app.data.source.LocalDataStore, import com.netpulse.app.data.source.TetheringStatsProvider, import com.netpulse.app.domain.repository.PreferencesRepository, import com.netpulse.app.domain.repository.UsageRepository, import com.netpulse.app.service.SpeedNotificationManager
- **Types & Enums**:
  ```kotlin
  class NetPulseApp : Application()
  companion object
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onCreate()
  ```

### `app/src/main/java/com/netpulse/app/core/BatteryOptimizer.kt` (Role: general, Lines: 97)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/core/BatteryOptimizer.kt
- **Imports**: import android.content.Context, import android.content.Intent, import android.net.Uri, import android.os.Build, import android.os.PowerManager, import android.provider.Settings, import com.netpulse.app.core.Constants.SAMSUNG_DEVICE_CARE_PACKAGE, import com.netpulse.app.core.Constants.SAMSUNG_SMART_MANAGER_PACKAGE
- **Types & Enums**:
  ```kotlin
  enum class BatteryExemptionResult
  object BatteryOptimizer
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun isIgnoringBatteryOptimizations(context: Context): Boolean
  fun requestIgnoreBatteryOptimizations(context: Context): BatteryExemptionResult
  fun openSamsungDeviceCare(context: Context): Boolean
  fun openAppDetailsSettings(context: Context)
  fun isSamsungDevice(): Boolean
  ```

### `app/src/main/java/com/netpulse/app/core/Constants.kt` (Role: general, Lines: 16)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/core/Constants.kt
- **Types & Enums**:
  ```kotlin
  object Constants
  ```

### `app/src/main/java/com/netpulse/app/core/MonitoringRecovery.kt` (Role: general, Lines: 36)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/core/MonitoringRecovery.kt
- **Imports**: import kotlinx.coroutines.CancellationException, import kotlinx.coroutines.delay, import kotlinx.coroutines.flow.Flow, import kotlinx.coroutines.flow.retryWhen, import java.io.IOException
- **Public Functions & Signatures**:
  ```kotlin
  internal suspend fun recoverMonitoringFailure(
  internal fun <T> Flow<T>.retryMonitoringFailures(onFailure: (Throwable) -> Unit): Flow<T>
  ```

### `app/src/main/java/com/netpulse/app/core/NetworkMonitor.kt` (Role: general, Lines: 165)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/core/NetworkMonitor.kt
- **Imports**: import android.content.BroadcastReceiver, import android.content.Context, import android.content.Intent, import android.content.IntentFilter, import android.net.ConnectivityManager, import android.net.Network, import android.net.NetworkCapabilities, import android.net.NetworkRequest, import android.util.Log, import kotlinx.coroutines.channels.awaitClose, import kotlinx.coroutines.Dispatchers, import kotlinx.coroutines.flow.Flow, import kotlinx.coroutines.flow.callbackFlow, import kotlinx.coroutines.flow.conflate, import kotlinx.coroutines.flow.flowOn, import kotlinx.coroutines.flow.map, import java.net.NetworkInterface
- **Types & Enums**:
  ```kotlin
  enum class ActiveNetworkType
  data class NetworkConnection(
  class NetworkMonitor(private val context: Context)
  companion object
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun observeConnection(): Flow<NetworkConnection> = callbackFlow<Unit>
  override fun onAvailable(network: Network)
  override fun onLost(network: Network)
  override fun onCapabilitiesChanged(
  override fun onReceive(c: Context?, intent: Intent?)
  fun isTetheringActive(): Boolean = getActiveTetheredInterfaces().isNotEmpty()
  fun getActiveTetheredInterfaces(): List<String>
  fun getCurrentConnection(): NetworkConnection
  ```

### `app/src/main/java/com/netpulse/app/core/SpeedFormatter.kt` (Role: general, Lines: 88)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/core/SpeedFormatter.kt
- **Imports**: import java.util.Locale
- **Types & Enums**:
  ```kotlin
  object SpeedFormatter
  data class FormattedSpeed(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun formatSpeed(bytesPerSec: Long, inBits: Boolean = false): FormattedSpeed
  fun formatDataUsage(bytes: Long): String
  ```

### `app/src/main/java/com/netpulse/app/core/TelemetryManager.kt` (Role: general, Lines: 19)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/core/TelemetryManager.kt
- **Imports**: import com.netpulse.app.domain.model.SpeedSnapshot, import kotlinx.coroutines.flow.MutableStateFlow, import kotlinx.coroutines.flow.StateFlow, import kotlinx.coroutines.flow.asStateFlow
- **Types & Enums**:
  ```kotlin
  object TelemetryManager
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun updateSpeed(snapshot: SpeedSnapshot)
  fun reset()
  ```

### `app/src/main/java/com/netpulse/app/data/repository/PreferencesRepositoryImpl.kt` (Role: general, Lines: 56)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/data/repository/PreferencesRepositoryImpl.kt
- **Imports**: import com.netpulse.app.data.source.LocalDataStore, import com.netpulse.app.domain.model.MeterPreferences, import com.netpulse.app.domain.repository.PreferencesRepository, import kotlinx.coroutines.flow.Flow
- **Types & Enums**:
  ```kotlin
  class PreferencesRepositoryImpl(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override suspend fun getPreferences(): MeterPreferences
  override suspend fun updatePreferences(transform: (MeterPreferences) -> MeterPreferences)
  override suspend fun setServiceEnabled(enabled: Boolean)
  override suspend fun setShowNotification(show: Boolean)
  override suspend fun setFloatingOverlayEnabled(enabled: Boolean)
  override suspend fun setUnitInBits(inBits: Boolean)
  override suspend fun setShowUploadSpeed(show: Boolean)
  override suspend fun setShowStatusBarIcon(show: Boolean)
  override suspend fun setPauseWhenScreenOff(pause: Boolean)
  override suspend fun setMonitorWhenTethering(monitor: Boolean)
  override suspend fun setStartOnBoot(start: Boolean)
  ```

### `app/src/main/java/com/netpulse/app/data/repository/UsageRepositoryImpl.kt` (Role: general, Lines: 36)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/data/repository/UsageRepositoryImpl.kt
- **Imports**: import com.netpulse.app.data.source.LocalDataStore, import com.netpulse.app.domain.model.DailyUsage, import com.netpulse.app.domain.model.UsageHistory, import com.netpulse.app.domain.repository.UsageRepository, import kotlinx.coroutines.flow.Flow
- **Types & Enums**:
  ```kotlin
  class UsageRepositoryImpl(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun observeTodayUsage(): Flow<DailyUsage>
  override suspend fun recordUsage(mobileDelta: Long, wifiDelta: Long, hotspotDelta: Long)
  override suspend fun syncHotspotUsage(accurateHotspotBytes: Long)
  override suspend fun resetTodayUsage()
  override fun observeUsageHistory(): Flow<UsageHistory>
  ```

### `app/src/main/java/com/netpulse/app/data/source/DayKeys.kt` (Role: general, Lines: 121)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/data/source/DayKeys.kt
- **Imports**: import kotlinx.coroutines.delay, import kotlinx.coroutines.flow.Flow, import kotlinx.coroutines.flow.distinctUntilChanged, import kotlinx.coroutines.flow.flow, import java.time.Instant, import java.time.LocalDate, import java.time.ZoneId, import java.time.format.DateTimeFormatter
- **Types & Enums**:
  ```kotlin
  internal object DayKeys
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun keyFor(nowMs: Long, zone: ZoneId): String
  fun dayKeyTicker(
  fun keysToPrune(
  fun parseKey(key: String): LocalDate? = parseKeyDate(key)
  fun dateOfUsageKey(key: String): LocalDate? = usageKeyDate(key)
  ```

### `app/src/main/java/com/netpulse/app/data/source/LocalDataStore.kt` (Role: general, Lines: 265)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/data/source/LocalDataStore.kt
- **Imports**: import android.content.Context, import android.util.Log, import androidx.datastore.core.DataStore, import androidx.datastore.preferences.core.Preferences, import androidx.datastore.preferences.core.MutablePreferences, import androidx.datastore.preferences.core.booleanPreferencesKey, import androidx.datastore.preferences.core.edit, import androidx.datastore.preferences.core.floatPreferencesKey, import androidx.datastore.preferences.core.longPreferencesKey, import androidx.datastore.preferences.core.stringPreferencesKey, import androidx.datastore.preferences.preferencesDataStore, import com.netpulse.app.core.Constants, import com.netpulse.app.core.retryMonitoringFailures, import com.netpulse.app.domain.model.DailyUsage, import com.netpulse.app.domain.model.MeterPreferences, import com.netpulse.app.domain.model.UsageHistory, import com.netpulse.app.domain.model.UsageRange, import kotlinx.coroutines.ExperimentalCoroutinesApi, import kotlinx.coroutines.flow.Flow, import kotlinx.coroutines.flow.first, import kotlinx.coroutines.flow.flatMapLatest, import kotlinx.coroutines.flow.map, import java.time.ZoneId, import java.time.format.DateTimeFormatter
- **Types & Enums**:
  ```kotlin
  class LocalDataStore(private val context: Context)
  private object PrefKeys
  ```
- **Public Functions & Signatures**:
  ```kotlin
  suspend fun getMeterPreferences(): MeterPreferences
  suspend fun updateMeterPreferences(transform: (MeterPreferences) -> MeterPreferences)
  fun getTodayKey(): String = DayKeys.keyFor(System.currentTimeMillis(), ZoneId.systemDefault())
  fun observeDailyUsage(): Flow<DailyUsage>
  fun observeUsageHistory(): Flow<UsageHistory>
  suspend fun addUsage(
  suspend fun resetUsage(dateKey: String = getTodayKey())
  suspend fun syncHotspotUsage(
  ```

### `app/src/main/java/com/netpulse/app/data/source/TetheringStatsProvider.kt` (Role: general, Lines: 57)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/data/source/TetheringStatsProvider.kt
- **Imports**: import android.app.AppOpsManager, import android.app.usage.NetworkStats, import android.app.usage.NetworkStatsManager, import android.content.Context, import android.net.ConnectivityManager, import android.os.Process, import java.time.LocalDate, import java.time.ZoneId
- **Types & Enums**:
  ```kotlin
  class TetheringStatsProvider(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun hasPermission(): Boolean
  fun queryTodayTetheringBytes(zoneId: ZoneId = ZoneId.systemDefault()): Long
  ```

### `app/src/main/java/com/netpulse/app/data/source/TrafficDataSource.kt` (Role: general, Lines: 198)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/data/source/TrafficDataSource.kt
- **Imports**: import android.net.TrafficStats, import android.os.SystemClock, import com.netpulse.app.domain.model.SpeedSnapshot
- **Types & Enums**:
  ```kotlin
  data class TrafficDelta(
  class TrafficDataSource(
  private data class TetherDelta(val rxDelta: Long, val txDelta: Long)
  interface TrafficStatsProvider
  object SystemTrafficStatsProvider : TrafficStatsProvider
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun reset()
  fun catchUp()
  fun sample(): SpeedSnapshot
  fun peekDelta(): TrafficDelta = TrafficDelta(pendingRxDelta, pendingTxDelta, pendingHotspotDelta)
  fun consumeDelta(): TrafficDelta
  fun getTotalRxBytes(): Long
  fun getTotalTxBytes(): Long
  fun getElapsedRealtimeMs(): Long
  fun getInterfaceRxBytes(iface: String): Long = 0L
  fun getInterfaceTxBytes(iface: String): Long = 0L
  override fun getTotalRxBytes(): Long = TrafficStats.getTotalRxBytes()
  override fun getTotalTxBytes(): Long = TrafficStats.getTotalTxBytes()
  override fun getElapsedRealtimeMs(): Long = SystemClock.elapsedRealtime()
  override fun getInterfaceRxBytes(iface: String): Long = TrafficStats.getRxBytes(iface)
  override fun getInterfaceTxBytes(iface: String): Long = TrafficStats.getTxBytes(iface)
  ```

### `app/src/main/java/com/netpulse/app/data/source/UsageAggregator.kt` (Role: general, Lines: 85)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/data/source/UsageAggregator.kt
- **Imports**: import com.netpulse.app.domain.model.DailyUsage, import com.netpulse.app.domain.model.UsageHistory, import com.netpulse.app.domain.model.UsageRange, import java.time.temporal.ChronoUnit
- **Types & Enums**:
  ```kotlin
  internal object UsageAggregator
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun aggregate(
  fun seedLifetime(days: Collection<DailyUsage>): UsageRange
  fun reducedLifetime(lifetime: UsageRange, removed: UsageRange): UsageRange = UsageRange(
  ```

### `app/src/main/java/com/netpulse/app/domain/model/DailyUsage.kt` (Role: domain, Lines: 10)
- **Responsibility**: Core domain logic in app/src/main/java/com/netpulse/app/domain/model/DailyUsage.kt
- **Types & Enums**:
  ```kotlin
  data class DailyUsage(
  ```

### `app/src/main/java/com/netpulse/app/domain/model/MeterPreferences.kt` (Role: domain, Lines: 14)
- **Responsibility**: Core domain logic in app/src/main/java/com/netpulse/app/domain/model/MeterPreferences.kt
- **Types & Enums**:
  ```kotlin
  data class MeterPreferences(
  ```

### `app/src/main/java/com/netpulse/app/domain/model/SpeedSnapshot.kt` (Role: domain, Lines: 21)
- **Responsibility**: Core domain logic in app/src/main/java/com/netpulse/app/domain/model/SpeedSnapshot.kt
- **Types & Enums**:
  ```kotlin
  data class SpeedSnapshot(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun displayBytesPerSec(includeUpload: Boolean): Long
  ```

### `app/src/main/java/com/netpulse/app/domain/model/UsageHistory.kt` (Role: domain, Lines: 52)
- **Responsibility**: Core domain logic in app/src/main/java/com/netpulse/app/domain/model/UsageHistory.kt
- **Types & Enums**:
  ```kotlin
  data class UsageRange(
  companion object
  data class UsageHistory(
  companion object
  ```
- **Public Functions & Signatures**:
  ```kotlin
  operator fun plus(other: UsageRange): UsageRange = UsageRange(
  fun atLeast(other: UsageRange): UsageRange = UsageRange(
  ```

### `app/src/main/java/com/netpulse/app/domain/repository/PreferencesRepository.kt` (Role: domain, Lines: 19)
- **Responsibility**: Core domain logic in app/src/main/java/com/netpulse/app/domain/repository/PreferencesRepository.kt
- **Imports**: import com.netpulse.app.domain.model.MeterPreferences, import kotlinx.coroutines.flow.Flow
- **Types & Enums**:
  ```kotlin
  interface PreferencesRepository
  ```
- **Public Functions & Signatures**:
  ```kotlin
  suspend fun getPreferences(): MeterPreferences
  suspend fun updatePreferences(transform: (MeterPreferences) -> MeterPreferences)
  suspend fun setServiceEnabled(enabled: Boolean)
  suspend fun setShowNotification(show: Boolean)
  suspend fun setFloatingOverlayEnabled(enabled: Boolean)
  suspend fun setUnitInBits(inBits: Boolean)
  suspend fun setShowUploadSpeed(show: Boolean)
  suspend fun setShowStatusBarIcon(show: Boolean)
  suspend fun setPauseWhenScreenOff(pause: Boolean)
  suspend fun setMonitorWhenTethering(monitor: Boolean)
  suspend fun setStartOnBoot(start: Boolean)
  ```

### `app/src/main/java/com/netpulse/app/domain/repository/UsageRepository.kt` (Role: domain, Lines: 13)
- **Responsibility**: Core domain logic in app/src/main/java/com/netpulse/app/domain/repository/UsageRepository.kt
- **Imports**: import com.netpulse.app.domain.model.DailyUsage, import com.netpulse.app.domain.model.UsageHistory, import kotlinx.coroutines.flow.Flow
- **Types & Enums**:
  ```kotlin
  interface UsageRepository
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun observeTodayUsage(): Flow<DailyUsage>
  suspend fun recordUsage(mobileDelta: Long, wifiDelta: Long, hotspotDelta: Long = 0L)
  suspend fun syncHotspotUsage(accurateHotspotBytes: Long)
  suspend fun resetTodayUsage()
  fun observeUsageHistory(): Flow<UsageHistory>
  ```

### `app/src/main/java/com/netpulse/app/service/BootReceiver.kt` (Role: general, Lines: 38)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/BootReceiver.kt
- **Imports**: import android.content.BroadcastReceiver, import android.content.Context, import android.content.Intent, import android.util.Log, import com.netpulse.app.NetPulseApp, import com.netpulse.app.core.Constants, import com.netpulse.app.core.recoverMonitoringFailure, import kotlinx.coroutines.CoroutineScope, import kotlinx.coroutines.Dispatchers, import kotlinx.coroutines.launch
- **Types & Enums**:
  ```kotlin
  class BootReceiver : BroadcastReceiver()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onReceive(context: Context, intent: Intent?)
  ```

### `app/src/main/java/com/netpulse/app/service/FloatingOverlayManager.kt` (Role: general, Lines: 168)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/FloatingOverlayManager.kt
- **Imports**: import android.annotation.SuppressLint, import android.content.Context, import android.graphics.Color, import android.graphics.PixelFormat, import android.graphics.drawable.GradientDrawable, import android.os.Build, import android.os.Handler, import android.os.Looper, import android.provider.Settings, import android.util.Log, import android.view.Gravity, import android.view.MotionEvent, import android.view.View, import android.view.WindowManager, import android.widget.TextView, import com.netpulse.app.domain.model.SpeedSnapshot
- **Types & Enums**:
  ```kotlin
  class FloatingOverlayManager(private val context: Context)
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun dispose()
  fun canDrawOverlays(): Boolean = Settings.canDrawOverlays(context)
  fun syncVisibility(shouldShow: Boolean, alpha: Float)
  fun show(alpha: Float = 0.85f)
  fun updateSpeed(
  fun hide()
  ```

### `app/src/main/java/com/netpulse/app/service/NetPulseService.kt` (Role: general, Lines: 314)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/NetPulseService.kt
- **Imports**: import android.app.Service, import android.content.Context, import android.content.Intent, import android.content.pm.ServiceInfo, import android.os.Build, import android.os.IBinder, import android.os.PowerManager, import android.os.SystemClock, import android.util.Log, import com.netpulse.app.NetPulseApp, import com.netpulse.app.core.Constants, import com.netpulse.app.core.TelemetryManager, import com.netpulse.app.core.recoverMonitoringFailure, import com.netpulse.app.core.retryMonitoringFailures, import com.netpulse.app.data.source.TrafficDataSource, import com.netpulse.app.domain.model.DailyUsage, import com.netpulse.app.domain.model.MeterPreferences, import com.netpulse.app.domain.model.SpeedSnapshot, import kotlinx.coroutines.CoroutineScope, import kotlinx.coroutines.Dispatchers, import kotlinx.coroutines.SupervisorJob, import kotlinx.coroutines.cancel, import kotlinx.coroutines.flow.combine, import kotlinx.coroutines.launch, import kotlinx.coroutines.withContext
- **Types & Enums**:
  ```kotlin
  class NetPulseService : Service()
  private companion object
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onCreate()
  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int
  override fun onDestroy()
  override fun onBind(intent: Intent?): IBinder? = null
  ```

### `app/src/main/java/com/netpulse/app/service/NetPulseTileService.kt` (Role: general, Lines: 69)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/NetPulseTileService.kt
- **Imports**: import android.content.Intent, import android.service.quicksettings.Tile, import android.service.quicksettings.TileService, import android.util.Log, import com.netpulse.app.NetPulseApp, import com.netpulse.app.core.Constants, import com.netpulse.app.core.recoverMonitoringFailure, import kotlinx.coroutines.CoroutineScope, import kotlinx.coroutines.Dispatchers, import kotlinx.coroutines.SupervisorJob, import kotlinx.coroutines.cancel, import kotlinx.coroutines.launch
- **Types & Enums**:
  ```kotlin
  class NetPulseTileService : TileService()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onStartListening()
  override fun onClick()
  override fun onDestroy()
  ```

### `app/src/main/java/com/netpulse/app/service/OverlayLabel.kt` (Role: general, Lines: 28)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/OverlayLabel.kt
- **Imports**: import com.netpulse.app.core.SpeedFormatter
- **Types & Enums**:
  ```kotlin
  internal object OverlayLabel
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun format(
  ```

### `app/src/main/java/com/netpulse/app/service/PollingLoop.kt` (Role: general, Lines: 43)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/PollingLoop.kt
- **Imports**: import com.netpulse.app.core.recoverMonitoringFailure, import kotlinx.coroutines.currentCoroutineContext, import kotlinx.coroutines.delay, import kotlinx.coroutines.flow.MutableStateFlow, import kotlinx.coroutines.flow.collectLatest, import kotlinx.coroutines.isActive, import kotlinx.coroutines.flow.update
- **Types & Enums**:
  ```kotlin
  internal class PollingLoop(
  private data class State(val active: Boolean = false, val generation: Long = 0L)
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun setActive(value: Boolean)
  fun stop()
  suspend fun run(onResume: suspend (reset: Boolean) -> Unit, tick: suspend () -> Unit)
  ```

### `app/src/main/java/com/netpulse/app/service/PollingPolicy.kt` (Role: general, Lines: 23)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/PollingPolicy.kt
- **Public Functions & Signatures**:
  ```kotlin
  internal fun shouldPoll(
  ```

### `app/src/main/java/com/netpulse/app/service/ScreenStateReceiver.kt` (Role: general, Lines: 43)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/ScreenStateReceiver.kt
- **Imports**: import android.content.BroadcastReceiver, import android.content.Context, import android.content.Intent, import android.content.IntentFilter
- **Types & Enums**:
  ```kotlin
  class ScreenStateReceiver(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onReceive(context: Context?, intent: Intent?)
  fun register(context: Context)
  fun unregister(context: Context)
  ```

### `app/src/main/java/com/netpulse/app/service/SpeedIconGenerator.kt` (Role: general, Lines: 77)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/SpeedIconGenerator.kt
- **Imports**: import android.graphics.Bitmap, import android.graphics.Canvas, import android.graphics.Color, import android.graphics.Paint, import android.graphics.Rect, import android.graphics.Typeface, import com.netpulse.app.core.FormattedSpeed
- **Types & Enums**:
  ```kotlin
  object SpeedIconGenerator
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun generateSpeedBitmap(speed: FormattedSpeed): Bitmap
  ```

### `app/src/main/java/com/netpulse/app/service/SpeedIconLabel.kt` (Role: general, Lines: 63)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/SpeedIconLabel.kt
- **Imports**: import kotlin.math.roundToInt
- **Types & Enums**:
  ```kotlin
  internal object SpeedIconLabel
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun compact(value: String, unit: String): String
  ```

### `app/src/main/java/com/netpulse/app/service/SpeedNotificationManager.kt` (Role: general, Lines: 128)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/SpeedNotificationManager.kt
- **Imports**: import android.app.Notification, import android.app.NotificationChannel, import android.app.NotificationManager, import android.app.PendingIntent, import android.content.Context, import android.content.Intent, import androidx.core.app.NotificationCompat, import androidx.core.graphics.drawable.IconCompat, import com.netpulse.app.MainActivity, import com.netpulse.app.R, import com.netpulse.app.core.Constants, import com.netpulse.app.core.SpeedFormatter, import com.netpulse.app.domain.model.DailyUsage, import com.netpulse.app.domain.model.SpeedSnapshot
- **Types & Enums**:
  ```kotlin
  class SpeedNotificationManager(private val context: Context)
  companion object
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun buildNotification(
  fun buildServiceNotification(): Notification = baseBuilder()
  fun updateNotification(notification: Notification)
  fun createNotificationChannel(context: Context)
  ```

### `app/src/main/java/com/netpulse/app/service/UsageAttribution.kt` (Role: general, Lines: 68)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/UsageAttribution.kt
- **Imports**: import com.netpulse.app.core.ActiveNetworkType
- **Types & Enums**:
  ```kotlin
  internal sealed interface UsageAttribution
  data class Record(
  data object Hold : UsageAttribution
  data object Drop : UsageAttribution
  ```
- **Public Functions & Signatures**:
  ```kotlin
  internal fun attributeUsage(
  ```

### `app/src/main/java/com/netpulse/app/service/UsageCommit.kt` (Role: general, Lines: 15)
- **Responsibility**: Core general logic in app/src/main/java/com/netpulse/app/service/UsageCommit.kt
- **Imports**: import kotlinx.coroutines.NonCancellable, import kotlinx.coroutines.currentCoroutineContext, import kotlinx.coroutines.ensureActive, import kotlinx.coroutines.withContext
- **Public Functions & Signatures**:
  ```kotlin
  internal suspend fun commitUsage(write: suspend () -> Unit, consume: () -> Unit)
  ```

### `app/src/main/java/com/netpulse/app/ui/components/SettingToggleRow.kt` (Role: tui, Lines: 62)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/components/SettingToggleRow.kt
- **Imports**: import androidx.compose.foundation.clickable, import androidx.compose.foundation.layout.Column, import androidx.compose.foundation.layout.Row, import androidx.compose.foundation.layout.Spacer, import androidx.compose.foundation.layout.fillMaxWidth, import androidx.compose.foundation.layout.padding, import androidx.compose.foundation.layout.size, import androidx.compose.foundation.layout.width, import androidx.compose.material3.Icon, import androidx.compose.material3.MaterialTheme, import androidx.compose.material3.Switch, import androidx.compose.material3.Text, import androidx.compose.runtime.Composable, import androidx.compose.ui.Alignment, import androidx.compose.ui.Modifier, import androidx.compose.ui.graphics.vector.ImageVector, import com.netpulse.app.ui.theme.Dimens
- **Public Functions & Signatures**:
  ```kotlin
  fun SettingToggleRow(
  ```

### `app/src/main/java/com/netpulse/app/ui/components/SpeedGaugeCard.kt` (Role: tui, Lines: 110)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/components/SpeedGaugeCard.kt
- **Imports**: import androidx.compose.foundation.layout.Arrangement, import androidx.compose.foundation.layout.Column, import androidx.compose.foundation.layout.Row, import androidx.compose.foundation.layout.Spacer, import androidx.compose.foundation.layout.fillMaxWidth, import androidx.compose.foundation.layout.height, import androidx.compose.foundation.layout.padding, import androidx.compose.foundation.layout.size, import androidx.compose.foundation.layout.width, import androidx.compose.foundation.shape.RoundedCornerShape, import androidx.compose.material.icons.Icons, import androidx.compose.material.icons.rounded.ArrowDownward, import androidx.compose.material.icons.rounded.ArrowUpward, import androidx.compose.material3.Card, import androidx.compose.material3.CardDefaults, import androidx.compose.material3.Icon, import androidx.compose.material3.MaterialTheme, import androidx.compose.material3.Text, import androidx.compose.runtime.Composable, import androidx.compose.ui.Alignment, import androidx.compose.ui.Modifier, import androidx.compose.ui.graphics.Color, import androidx.compose.ui.graphics.vector.ImageVector, import androidx.compose.ui.text.style.TextOverflow, import com.netpulse.app.core.FormattedSpeed, import com.netpulse.app.ui.theme.Dimens, import com.netpulse.app.ui.theme.SpeedDownloadGreen, import com.netpulse.app.ui.theme.SpeedUploadBlue
- **Public Functions & Signatures**:
  ```kotlin
  fun SpeedGaugeCard(
  ```

### `app/src/main/java/com/netpulse/app/ui/components/StatusHeader.kt` (Role: tui, Lines: 103)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/components/StatusHeader.kt
- **Imports**: import androidx.compose.foundation.background, import androidx.compose.foundation.layout.Arrangement, import androidx.compose.foundation.layout.Box, import androidx.compose.foundation.layout.Row, import androidx.compose.foundation.layout.Spacer, import androidx.compose.foundation.layout.fillMaxWidth, import androidx.compose.foundation.layout.padding, import androidx.compose.foundation.layout.size, import androidx.compose.foundation.layout.width, import androidx.compose.foundation.shape.RoundedCornerShape, import androidx.compose.material.icons.Icons, import androidx.compose.material.icons.rounded.CheckCircle, import androidx.compose.material.icons.rounded.PauseCircle, import androidx.compose.material.icons.rounded.SignalCellularAlt, import androidx.compose.material.icons.rounded.SignalCellularOff, import androidx.compose.material.icons.rounded.Wifi, import androidx.compose.material3.Icon, import androidx.compose.material3.MaterialTheme, import androidx.compose.material3.Text, import androidx.compose.runtime.Composable, import androidx.compose.ui.Alignment, import androidx.compose.ui.Modifier, import androidx.compose.ui.graphics.vector.ImageVector, import com.netpulse.app.core.ActiveNetworkType, import com.netpulse.app.ui.theme.Dimens
- **Public Functions & Signatures**:
  ```kotlin
  fun StatusHeader(
  ```

### `app/src/main/java/com/netpulse/app/ui/components/UsageSummaryCard.kt` (Role: tui, Lines: 171)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/components/UsageSummaryCard.kt
- **Imports**: import androidx.compose.foundation.layout.Arrangement, import androidx.compose.foundation.layout.Column, import androidx.compose.foundation.layout.Row, import androidx.compose.foundation.layout.Spacer, import androidx.compose.foundation.layout.fillMaxWidth, import androidx.compose.foundation.layout.height, import androidx.compose.foundation.layout.padding, import androidx.compose.foundation.layout.size, import androidx.compose.foundation.layout.width, import androidx.compose.foundation.shape.RoundedCornerShape, import androidx.compose.material.icons.Icons, import androidx.compose.material.icons.rounded.DataUsage, import androidx.compose.material.icons.rounded.SignalCellularAlt, import androidx.compose.material.icons.rounded.Wifi, import androidx.compose.material3.Card, import androidx.compose.material3.CardDefaults, import androidx.compose.material3.FilterChip, import androidx.compose.material3.Icon, import androidx.compose.material3.MaterialTheme, import androidx.compose.material3.Text, import androidx.compose.runtime.Composable, import androidx.compose.ui.Alignment, import androidx.compose.ui.Modifier, import androidx.compose.ui.graphics.vector.ImageVector, import com.netpulse.app.core.SpeedFormatter, import com.netpulse.app.domain.model.UsageHistory, import com.netpulse.app.domain.model.UsageRange, import com.netpulse.app.ui.home.UsageWindow, import com.netpulse.app.ui.theme.Dimens
- **Public Functions & Signatures**:
  ```kotlin
  fun UsageSummaryCard(
  ```

### `app/src/main/java/com/netpulse/app/ui/guide/BatteryGuideContent.kt` (Role: tui, Lines: 75)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/guide/BatteryGuideContent.kt
- **Types & Enums**:
  ```kotlin
  data class BatteryGuideStep(
  data class BatteryGuideContent(
  object BatteryGuideTexts
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun forDevice(isSamsungDevice: Boolean): BatteryGuideContent
  ```

### `app/src/main/java/com/netpulse/app/ui/guide/BatteryGuideRoute.kt` (Role: tui, Lines: 52)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/guide/BatteryGuideRoute.kt
- **Imports**: import androidx.compose.runtime.Composable, import androidx.compose.runtime.getValue, import androidx.compose.runtime.mutableStateOf, import androidx.compose.runtime.remember, import androidx.compose.runtime.setValue, import androidx.compose.ui.Modifier, import androidx.compose.ui.platform.LocalContext, import androidx.lifecycle.Lifecycle, import androidx.lifecycle.compose.LocalLifecycleOwner, import androidx.compose.runtime.DisposableEffect, import androidx.lifecycle.LifecycleEventObserver, import com.netpulse.app.core.BatteryOptimizer
- **Public Functions & Signatures**:
  ```kotlin
  fun BatteryGuideRoute(
  ```

### `app/src/main/java/com/netpulse/app/ui/guide/BatteryGuideScreen.kt` (Role: tui, Lines: 214)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/guide/BatteryGuideScreen.kt
- **Imports**: import androidx.compose.foundation.layout.Arrangement, import androidx.compose.foundation.layout.Column, import androidx.compose.foundation.layout.PaddingValues, import androidx.compose.foundation.layout.Row, import androidx.compose.foundation.layout.Spacer, import androidx.compose.foundation.layout.fillMaxSize, import androidx.compose.foundation.layout.fillMaxWidth, import androidx.compose.foundation.layout.height, import androidx.compose.foundation.layout.padding, import androidx.compose.foundation.layout.size, import androidx.compose.foundation.layout.width, import androidx.compose.foundation.lazy.LazyColumn, import androidx.compose.foundation.lazy.itemsIndexed, import androidx.compose.foundation.shape.RoundedCornerShape, import androidx.compose.material.icons.Icons, import androidx.compose.material.icons.rounded.BatteryChargingFull, import androidx.compose.material.icons.rounded.Check, import androidx.compose.material.icons.rounded.Info, import androidx.compose.material.icons.rounded.SettingsApplications, import androidx.compose.material.icons.rounded.Shield, import androidx.compose.material3.Button, import androidx.compose.material3.Card, import androidx.compose.material3.CardDefaults, import androidx.compose.material3.Icon, import androidx.compose.material3.MaterialTheme, import androidx.compose.material3.OutlinedButton, import androidx.compose.material3.Text, import androidx.compose.runtime.Composable, import androidx.compose.ui.Alignment, import androidx.compose.ui.Modifier, import androidx.compose.ui.graphics.vector.ImageVector, import com.netpulse.app.ui.theme.Dimens
- **Public Functions & Signatures**:
  ```kotlin
  fun BatteryGuideScreen(
  ```

### `app/src/main/java/com/netpulse/app/ui/home/HomeRoute.kt` (Role: tui, Lines: 28)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/home/HomeRoute.kt
- **Imports**: import androidx.compose.runtime.Composable, import androidx.compose.runtime.getValue, import androidx.compose.ui.Modifier, import androidx.lifecycle.compose.LifecycleResumeEffect, import androidx.lifecycle.compose.collectAsStateWithLifecycle, import androidx.lifecycle.viewmodel.compose.viewModel
- **Public Functions & Signatures**:
  ```kotlin
  fun HomeRoute(
  ```

### `app/src/main/java/com/netpulse/app/ui/home/HomeScreen.kt` (Role: tui, Lines: 221)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/home/HomeScreen.kt
- **Imports**: import androidx.compose.foundation.layout.Arrangement, import androidx.compose.foundation.layout.Column, import androidx.compose.foundation.layout.PaddingValues, import androidx.compose.foundation.layout.Row, import androidx.compose.foundation.layout.Spacer, import androidx.compose.foundation.layout.fillMaxSize, import androidx.compose.foundation.layout.fillMaxWidth, import androidx.compose.foundation.layout.height, import androidx.compose.foundation.layout.padding, import androidx.compose.foundation.layout.size, import androidx.compose.foundation.layout.width, import androidx.compose.foundation.lazy.LazyColumn, import androidx.compose.foundation.shape.RoundedCornerShape, import androidx.compose.material.icons.Icons, import androidx.compose.material.icons.rounded.BatteryAlert, import androidx.compose.material.icons.rounded.NotificationsActive, import androidx.compose.material.icons.rounded.PowerSettingsNew, import androidx.compose.material3.Button, import androidx.compose.material3.ButtonDefaults, import androidx.compose.material3.Card, import androidx.compose.material3.CardDefaults, import androidx.compose.material3.Icon, import androidx.compose.material3.MaterialTheme, import androidx.compose.material3.Text, import androidx.compose.runtime.Composable, import androidx.compose.ui.Alignment, import androidx.compose.ui.Modifier, import androidx.compose.ui.graphics.vector.ImageVector, import com.netpulse.app.ui.components.SpeedGaugeCard, import com.netpulse.app.ui.components.StatusHeader, import com.netpulse.app.ui.components.UsageSummaryCard, import com.netpulse.app.ui.theme.BatteryWarningOrange, import com.netpulse.app.ui.theme.Dimens
- **Public Functions & Signatures**:
  ```kotlin
  fun HomeScreen(
  ```

### `app/src/main/java/com/netpulse/app/ui/home/HomeUiState.kt` (Role: tui, Lines: 26)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/home/HomeUiState.kt
- **Imports**: import com.netpulse.app.core.ActiveNetworkType, import com.netpulse.app.core.FormattedSpeed, import com.netpulse.app.domain.model.UsageHistory
- **Types & Enums**:
  ```kotlin
  enum class UsageWindow(val label: String)
  data class HomeUiState(
  ```

### `app/src/main/java/com/netpulse/app/ui/home/HomeViewModel.kt` (Role: tui, Lines: 170)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/home/HomeViewModel.kt
- **Imports**: import android.Manifest, import android.app.Application, import android.content.Intent, import android.content.pm.PackageManager, import android.net.Uri, import android.os.Build, import android.provider.Settings, import androidx.core.app.NotificationManagerCompat, import androidx.core.content.ContextCompat, import androidx.lifecycle.AndroidViewModel, import androidx.lifecycle.viewModelScope, import com.netpulse.app.NetPulseApp, import com.netpulse.app.core.BatteryOptimizer, import com.netpulse.app.core.Constants, import com.netpulse.app.core.SpeedFormatter, import com.netpulse.app.core.TelemetryManager, import com.netpulse.app.domain.model.MeterPreferences, import com.netpulse.app.service.NetPulseService, import kotlinx.coroutines.flow.MutableStateFlow, import kotlinx.coroutines.flow.StateFlow, import kotlinx.coroutines.flow.asStateFlow, import kotlinx.coroutines.flow.combine, import kotlinx.coroutines.flow.update, import kotlinx.coroutines.launch
- **Types & Enums**:
  ```kotlin
  sealed interface HomeEvent
  data class ToggleService(val enabled: Boolean) : HomeEvent
  data object RequestBatteryExemption : HomeEvent
  data object RequestNotificationPermission : HomeEvent
  data class SelectUsageWindow(val window: UsageWindow) : HomeEvent
  class HomeViewModel(application: Application) : AndroidViewModel(application)
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun refreshPermissions()
  fun onEvent(event: HomeEvent)
  ```

### `app/src/main/java/com/netpulse/app/ui/settings/SettingsRoute.kt` (Role: tui, Lines: 28)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/settings/SettingsRoute.kt
- **Imports**: import androidx.compose.runtime.Composable, import androidx.compose.runtime.getValue, import androidx.compose.ui.Modifier, import androidx.lifecycle.compose.LifecycleResumeEffect, import androidx.lifecycle.compose.collectAsStateWithLifecycle, import androidx.lifecycle.viewmodel.compose.viewModel
- **Public Functions & Signatures**:
  ```kotlin
  fun SettingsRoute(
  ```

### `app/src/main/java/com/netpulse/app/ui/settings/SettingsScreen.kt` (Role: tui, Lines: 142)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/settings/SettingsScreen.kt
- **Imports**: import androidx.compose.foundation.layout.Arrangement, import androidx.compose.foundation.layout.PaddingValues, import androidx.compose.foundation.layout.fillMaxSize, import androidx.compose.foundation.layout.fillMaxWidth, import androidx.compose.foundation.layout.padding, import androidx.compose.foundation.lazy.LazyColumn, import androidx.compose.material.icons.Icons, import androidx.compose.material.icons.rounded.BatterySaver, import androidx.compose.material.icons.rounded.Layers, import androidx.compose.material.icons.rounded.Notifications, import androidx.compose.material.icons.rounded.Power, import androidx.compose.material.icons.rounded.Speed, import androidx.compose.material.icons.rounded.SwapVert, import androidx.compose.material.icons.rounded.WifiTethering, import androidx.compose.material3.MaterialTheme, import androidx.compose.material3.OutlinedButton, import androidx.compose.material3.Text, import androidx.compose.runtime.Composable, import androidx.compose.ui.Modifier, import com.netpulse.app.ui.components.SettingToggleRow, import com.netpulse.app.ui.theme.Dimens
- **Public Functions & Signatures**:
  ```kotlin
  fun SettingsScreen(
  ```

### `app/src/main/java/com/netpulse/app/ui/settings/SettingsUiState.kt` (Role: tui, Lines: 8)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/settings/SettingsUiState.kt
- **Imports**: import com.netpulse.app.domain.model.MeterPreferences
- **Types & Enums**:
  ```kotlin
  data class SettingsUiState(
  ```

### `app/src/main/java/com/netpulse/app/ui/settings/SettingsViewModel.kt` (Role: tui, Lines: 97)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/settings/SettingsViewModel.kt
- **Imports**: import android.app.Application, import android.content.Intent, import android.net.Uri, import android.provider.Settings, import androidx.lifecycle.AndroidViewModel, import androidx.lifecycle.viewModelScope, import com.netpulse.app.NetPulseApp, import kotlinx.coroutines.flow.MutableStateFlow, import kotlinx.coroutines.flow.StateFlow, import kotlinx.coroutines.flow.asStateFlow, import kotlinx.coroutines.flow.update, import kotlinx.coroutines.launch
- **Types & Enums**:
  ```kotlin
  sealed interface SettingsEvent
  data class ToggleNotification(val enabled: Boolean) : SettingsEvent
  data class ToggleStatusBarIcon(val enabled: Boolean) : SettingsEvent
  data class ToggleUploadSpeed(val enabled: Boolean) : SettingsEvent
  data class ToggleUnitInBits(val inBits: Boolean) : SettingsEvent
  data class TogglePauseScreenOff(val pause: Boolean) : SettingsEvent
  data class ToggleMonitorWhenTethering(val enabled: Boolean) : SettingsEvent
  data class ToggleStartOnBoot(val start: Boolean) : SettingsEvent
  data class ToggleFloatingOverlay(val enabled: Boolean) : SettingsEvent
  data object ResetTodayUsage : SettingsEvent
  data object RefreshPermissions : SettingsEvent
  class SettingsViewModel(application: Application) : AndroidViewModel(application)
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun refreshPermissions()
  fun onEvent(event: SettingsEvent)
  ```

### `app/src/main/java/com/netpulse/app/ui/theme/Color.kt` (Role: tui, Lines: 20)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/theme/Color.kt
- **Imports**: import androidx.compose.ui.graphics.Color

### `app/src/main/java/com/netpulse/app/ui/theme/Dimens.kt` (Role: tui, Lines: 26)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/theme/Dimens.kt
- **Imports**: import androidx.compose.ui.unit.dp
- **Types & Enums**:
  ```kotlin
  object Dimens
  ```

### `app/src/main/java/com/netpulse/app/ui/theme/Theme.kt` (Role: tui, Lines: 67)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/theme/Theme.kt
- **Imports**: import android.os.Build, import androidx.compose.foundation.isSystemInDarkTheme, import androidx.compose.material3.MaterialTheme, import androidx.compose.material3.darkColorScheme, import androidx.compose.material3.dynamicDarkColorScheme, import androidx.compose.material3.dynamicLightColorScheme, import androidx.compose.material3.lightColorScheme, import androidx.compose.runtime.Composable, import androidx.compose.ui.graphics.Color, import androidx.compose.ui.platform.LocalContext
- **Public Functions & Signatures**:
  ```kotlin
  fun NetPulseTheme(
  ```

### `app/src/main/java/com/netpulse/app/ui/theme/Type.kt` (Role: tui, Lines: 64)
- **Responsibility**: Core tui logic in app/src/main/java/com/netpulse/app/ui/theme/Type.kt
- **Imports**: import androidx.compose.material3.Typography, import androidx.compose.ui.text.TextStyle, import androidx.compose.ui.text.font.FontFamily, import androidx.compose.ui.text.font.FontWeight, import androidx.compose.ui.unit.sp

## 4. Execution Lifecycle Trace
1. **Startup**: Entrypoint parses CLI flags & dispatches command.
2. **Execution**: Core domain logic processes inputs and evaluates rules.
3. **Persistence / I/O**: Domain logic calls infra for disk/terminal I/O.
4. **Exit**: Graceful termination with standard exit codes.

## 5. Build, Test & Lint Gates (Not Runtime Verification)
```bash
./gradlew :app:compileDebugKotlin --no-daemon
./gradlew testDebugUnitTest --no-daemon
./gradlew lint --no-daemon
# Gates only; verify changed behavior by running the app/binary/UI.
```
