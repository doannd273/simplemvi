package com.example.simplemvi.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import com.example.simplemvi.config.AppEnvironment
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber

@Composable
fun ExpandableCard(
    title: String,
    body: String,
) {
    // State đơn giản phục vụ UI Logic Nội bộ
    var expanded by remember { mutableStateOf(false) }
    Card(onClick = { expanded = !expanded }) {
        Column {
            Text(text = title)
            if (expanded) {
                Text(text = body)
            }
        }
    }
}

/**
 * nếu logic UI hơi phức tạm và rối có th tạo một Plain State Holder để quản lí State ví dụ app State
 * ViewmoDel là State holer là cấp độ màn hình do android cung cấp
 *
 * tuyệt đối không truyền State từ composable vào Viewmodel hoặc context vào viewmodel
 *
 * viewmodel sống lâu hơn composable, fragment => gây memory leak khá nhiều,
 * không nên truyền context từ fragment vào adapter
 */

/**
 * Logcat demo:
 *
 * - Home, hoặc Back từ root launcher Activity trên Android 12+: Activity xuống dưới STARTED.
 *   collectAsStateWithLifecycle dừng collect, collectAsState vẫn collect khi composition còn sống.
 * - Nếu Back pop destination/finish Activity thật sự: composition bị dispose, cả hai đều dừng.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
) {
    // val sateLiveData by viewModel.stateLiveDate.observeAsState()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()

    val lifecycleAwareTick by rememberTickerFlow("collectAsStateWithLifecycle")
        .collectAsStateWithLifecycle(initialValue = 0)
    val composeOnlyTick by rememberTickerFlow("collectAsState")
        .collectAsState(initial = 0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = state.text,
            style = MaterialTheme.typography.headlineSmall,
        )

        Text(
            text = "Lifecycle hiện tại: $lifecycleState",
            style = MaterialTheme.typography.bodyMedium,
        )

        EnvironmentCard(
            environment = AppEnvironment.name,
            backendBaseUrl = AppEnvironment.backendBaseUrl,
        )

        CollectorCard(
            title = "collectAsStateWithLifecycle",
            tick = lifecycleAwareTick,
            behavior = "Dừng collect khi Lifecycle dưới STARTED, resume thì collect lại.",
        )

        CollectorCard(
            title = "collectAsState",
            tick = composeOnlyTick,
            behavior = "Không tự dừng theo Lifecycle; còn trong composition thì còn collect.",
        )

        CountdownTimberCard(
            initialSeconds = 10,
            lifecycleState = lifecycleState,
        )
    }
}

@Composable
private fun EnvironmentCard(
    environment: String,
    backendBaseUrl: String,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Environment: $environment",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = backendBaseUrl,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun CollectorCard(
    title: String,
    tick: Int,
    behavior: String,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Tick: $tick",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = behavior,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun rememberTickerFlow(label: String): Flow<Int> = remember(label) {
    flow {
        var tick = 0
        Timber.tag(HOME_SCREEN_LOG_TAG).d("%s START collecting", label)
        try {
            while (true) {
                Timber.tag(HOME_SCREEN_LOG_TAG).d("%s emit %s", label, tick)
                emit(tick)
                tick++
                delay(1_000)
            }
        } finally {
            Timber.tag(HOME_SCREEN_LOG_TAG).d("%s STOP collecting", label)
        }
    }
}

@Composable
private fun CountdownTimberCard(
    initialSeconds: Int,
    lifecycleState: Lifecycle.State,
    modifier: Modifier = Modifier,
) {
    var secondsLeft by rememberSaveable { mutableIntStateOf(initialSeconds) }
    val isStarted = lifecycleState.isAtLeast(Lifecycle.State.STARTED)

    LaunchedEffect(isStarted, initialSeconds) {
        if (!isStarted) {
            Timber.tag(HOME_SCREEN_LOG_TAG).d("Countdown PAUSE at %s", secondsLeft)
            return@LaunchedEffect
        }

        Timber.tag(HOME_SCREEN_LOG_TAG).d("Countdown START/RESUME at %s", secondsLeft)

        while (secondsLeft > 0) {
            Timber.tag(HOME_SCREEN_LOG_TAG).d("Countdown TICK: %s", secondsLeft)
            delay(1_000)
            secondsLeft--
        }

        Timber.tag(HOME_SCREEN_LOG_TAG).d("Countdown DONE")
    }

    DisposableEffect(Unit) {
        onDispose {
            Timber.tag(HOME_SCREEN_LOG_TAG).d("Countdown DISPOSE")
        }
    }

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Countdown Timber",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "$secondsLeft giây",
                style = MaterialTheme.typography.headlineMedium,
            )
        }
    }
}

private const val HOME_SCREEN_LOG_TAG = "HomeScreen"
