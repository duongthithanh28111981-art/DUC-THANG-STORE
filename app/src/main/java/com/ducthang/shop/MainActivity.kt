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
import androidx.compose.ui.unit.dp
import com.ducthang.shop.data.Prefs
import com.ducthang.shop.ui.components.*
import com.ducthang.shop.ui.theme.*
import com.ducthang.shop.util.Booster
import com.ducthang.shop.util.TouchTuner
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DucThangTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = OffWhite
                ) {
                    HomeScreen()
                }
            }
        }
    }
}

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
                "Tối ưu Touch",
                "Giảm độ trễ chạm",
                touchOpt
            ) {
                touchOpt = it
                prefs.touchOpt = it
            }

            SwitchRow(
                "Tối ưu nhạy màn",
                "Tối ưu thao tác cảm ứng",
                sensitiveOpt
            ) {
                sensitiveOpt = it
                prefs.sensitiveOpt = it
            }

            SwitchRow(
                "Căn giữa cảm ứng",
                "Hiệu chỉnh offset màn hình",
                touchCenter
            ) {
                touchCenter = it
                prefs.touchCenter = it
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Làm mượt màn hình",
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )

            SwitchRow(
                "Smooth Screen",
                "Tùy chọn hiển thị giao diện",
                smoothScreen
            ) {
                smoothScreen = it
                prefs.smoothScreen = it
            }

            SwitchRow(
                "Smooth 50%",
                "Tùy chọn tinh chỉnh cảm ứng",
                smooth50
            ) {
                smooth50 = it
                prefs.smooth50 = it
            }

            SwitchRow(
                "Touch Stabilizer",
                "Tùy chọn ổn định thao tác chạm",
                stabilizer
            ) {
                stabilizer = it
                prefs.touchStabilizer = it
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Tinh chỉnh kéo",
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )

            SwitchRow(
                "Drag 60%",
                "Tùy chọn touch slop",
                drag60
            ) {
                drag60 = it
                prefs.drag60 = it
            }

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
                    selected = selectedGame
                ) {
                    selectedGame = it
                    prefs.selectedGame = it
                }

                Spacer(Modifier.height(12.dp))

                NameInput(touchName) {
                    touchName = it
                    prefs.touchName = it
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {

                RoundButton("⚡") {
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

                RoundButton("✔") {
                    applyAll()

                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "Đã lưu cài đặt cho $selectedGame"
                        )
                    }
                }
            }

            Text(
                text = "Các tùy chọn chỉ tác động trong phạm vi ứng dụng cho phép. Không thể trực tiếp thay đổi phần cứng cảm ứng hoặc can thiệp tiến trình game khác.",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF888888),
                modifier = Modifier
                    .padding(top = 16.dp, bottom = 32.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}
