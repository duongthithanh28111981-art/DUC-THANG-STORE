package com.ducthang.shop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ducthang.shop.data.Prefs
import com.ducthang.shop.ui.components.*
import com.ducthang.shop.ui.theme.*
import com.ducthang.shop.util.Booster
import com.ducthang.shop.util.TouchTuner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DucThangTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = OffWhite
                ) {
                    KeyGate {
                        HomeScreen()
                    }
                }
            }
        }
    }
}

// ================= KEY SYSTEM =================

@Composable
fun KeyGate(
    content: @Composable () -> Unit
) {
    var unlocked by remember { mutableStateOf(false) }

    var key by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    if (unlocked) {
        content()
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OffWhite)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "DUC THANG SHOP",
                fontWeight = FontWeight.Bold,
                color = RedPrimary,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "KEY AUTHENTICATION",
                color = Color.Gray
            )

            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = key,
                onValueChange = { key = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nhập Key của bạn") },
                singleLine = true,
                enabled = !loading
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    if (key.isBlank()) {
                        message = "Vui lòng nhập Key!"
                        return@Button
                    }

                    loading = true
                    message = ""

                    scope.launch {
                        val result = validateKey(key.trim())

                        loading = false

                        if (result.first) {
                            unlocked = true
                        } else {
                            message = result.second
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RedPrimary
                ),
                enabled = !loading
            ) {
                Text(
                    if (loading) "ĐANG KIỂM TRA..."
                    else "XÁC NHẬN KEY"
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = message,
                color = Color.Red,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "DUC THANG SHOP • KEY SYSTEM",
                color = Color.Gray,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

// ================= SERVER VALIDATION =================

suspend fun validateKey(key: String): Pair<Boolean, String> {

    return withContext(Dispatchers.IO) {

        var connection: HttpURLConnection? = null

        try {
            connection = URL(
                "https://duc-thang-key-server1.onrender.com/validate"
            ).openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            val body = JSONObject()
                .put("key", key)
                .toString()

            connection.outputStream.use {
                it.write(body.toByteArray(Charsets.UTF_8))
            }

            val code = connection.responseCode

            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = stream?.bufferedReader()?.use {
                it.readText()
            } ?: ""

            if (response.isBlank()) {
                return@withContext Pair(
                    false,
                    "Server không trả về dữ liệu."
                )
            }

            val json = JSONObject(response)

            val valid =
                json.optBoolean("valid", false) ||
                json.optBoolean("success", false) ||
                json.optBoolean("ok", false)

            val status = json.optString("status")
                .lowercase()

            val accepted = code in 200..299 && (
                valid ||
                status == "valid" ||
                status == "active" ||
                status == "success"
            )

            val errorMessage = json.optString(
                "message",
                "Key không hợp lệ hoặc đã hết hạn."
            )

            Pair(
                accepted,
                if (accepted) "Key hợp lệ" else errorMessage
            )

        } catch (e: Exception) {

            Pair(
                false,
                "Không thể kết nối server. Hãy thử lại!"
            )

        } finally {
            connection?.disconnect()
        }
    }
}

// ================= MAIN HOME SCREEN =================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {

    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val prefs = remember { Prefs(context) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var touchOpt by remember { mutableStateOf(prefs.touchOpt) }
    var sensitiveOpt by remember { mutableStateOf(prefs.sensitiveOpt) }
    var touchCenter by remember { mutableStateOf(prefs.touchCenter) }
    var smoothScreen by remember { mutableStateOf(prefs.smoothScreen) }
    var drag60 by remember { mutableStateOf(prefs.drag60) }
    var stabilizer by remember { mutableStateOf(prefs.touchStabilizer) }
    var smooth50 by remember { mutableStateOf(prefs.smooth50) }
    var selectedGame by remember { mutableStateOf(prefs.selectedGame) }
    var touchName by remember { mutableStateOf(prefs.touchName) }

    fun applyAll() {

        if (drag60) {
            TouchTuner.applyDrag60(0.6f)
        }

        if (smooth50 && activity != null) {
            TouchTuner.applySmooth50(activity)
        }

        if (stabilizer) {
            TouchTuner.applyStabilizer(1.5f)
        }

        if (touchCenter) {
            TouchTuner.applyCenter(context)
        }
    }

    LaunchedEffect(drag60, smooth50, stabilizer, touchCenter) {
        applyAll()
    }

    Scaffold(
        containerColor = OffWhite,

        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },

        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "DUC THANG SHOP",
                            fontWeight = FontWeight.Bold,
                            color = White
                        )

                        Text(
                            text = "Tối ưu Touch & độ mượt màn hình",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFCDD2)
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RedPrimary
                )
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Tối ưu cảm ứng",
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )

            SwitchRow(
                title = "Tối ưu Touch",
                subtitle = "Giảm độ trễ chạm",
                checked = touchOpt,
                onCheckedChange = {
                    touchOpt = it
                    prefs.touchOpt = it
                }
            )

            SwitchRow(
                title = "Tối ưu nhạy màn",
                subtitle = "Tối ưu thao tác cảm ứng",
                checked = sensitiveOpt,
                onCheckedChange = {
                    sensitiveOpt = it
                    prefs.sensitiveOpt = it
                }
            )

            SwitchRow(
                title = "Căn giữa cảm ứng",
                subtitle = "Hiệu chỉnh offset màn hình",
                checked = touchCenter,
                onCheckedChange = {
                    touchCenter = it
                    prefs.touchCenter = it
                }
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Làm mượt màn hình",
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )

            SwitchRow(
                title = "Smooth Screen",
                subtitle = "Tùy chọn hiển thị giao diện",
                checked = smoothScreen,
                onCheckedChange = {
                    smoothScreen = it
                    prefs.smoothScreen = it
                }
            )

            SwitchRow(
                title = "Smooth 50%",
                subtitle = "Tùy chọn tinh chỉnh cảm ứng",
                checked = smooth50,
                onCheckedChange = {
                    smooth50 = it
                    prefs.smooth50 = it
                }
            )

            SwitchRow(
                title = "Touch Stabilizer",
                subtitle = "Tùy chọn ổn định thao tác chạm",
                checked = stabilizer,
                onCheckedChange = {
                    stabilizer = it
                    prefs.touchStabilizer = it
                }
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Tinh chỉnh kéo",
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )

            SwitchRow(
                title = "Drag 60%",
                subtitle = "Tùy chọn touch slop",
                checked = drag60,
                onCheckedChange = {
                    drag60 = it
                    prefs.drag60 = it
                }
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Chọn trò chơi",
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardPinkBg)
                    .padding(16.dp)
            ) {

                GamePicker(
                    games = listOf(
                        "Free Fire VN",
                        "Free Fire",
                        "Free Fire Max"
                    ),

                    selected = selectedGame,

                    onSelect = {
                        selectedGame = it
                        prefs.selectedGame = it
                    }
                )

                Spacer(Modifier.height(12.dp))

                NameInput(
                    value = touchName,
                    onValueChange = {
                        touchName = it
                        prefs.touchName = it
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {

                RoundButton(
                    label = "⚡",
                    onClick = {
                        val freed = Booster.killBackground(context)

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (freed > 0) {
                                    "Đã giải phóng thêm $freed% RAM"
                                } else {
                                    "RAM đã ở mức tối ưu"
                                }
                            )
                        }
                    }
                )

                RoundButton(
                    label = "✔",
                    onClick = {
                        applyAll()

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Đã lưu cài đặt cho $selectedGame"
                            )
                        }
                    }
                )
            }

            Text(
                text = "Các tùy chọn chỉ tác động trong phạm vi ứng dụng cho phép. Không thể trực tiếp thay đổi phần cứng cảm ứng hoặc can thiệp tiến trình game khác.",

                style = MaterialTheme.typography.labelSmall,

                color = Color(0xFF888888),

                modifier = Modifier
                    .padding(
                        top = 16.dp,
                        bottom = 32.dp
                    )
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}
