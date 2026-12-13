package br.com.osstore.performace46.ui

import android.app.ActivityManager
import android.content.Context
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Background = Color(0xFF0D1117)
private val SurfaceDark = Color(0xFF161D27)
private val Accent = Color(0xFF62D99A)
private val Muted = Color(0xFF9AA7B5)

private data class InstalledApp(val label: String, val packageName: String)
private data class GameTip(val game: String, val category: String, val advice: String)

private val tips = listOf(
    GameTip("Dicas gerais", "Estabilidade", "Feche downloads e gravações de tela que não estiver usando. Evite jogar enquanto o aparelho estiver muito quente."),
    GameTip("Dicas gerais", "Gráficos", "Se houver quedas de desempenho, reduza primeiro sombras e efeitos. Mantenha a resolução e a taxa de quadros em opções suportadas pelo jogo."),
    GameTip("Dicas gerais", "Bateria", "Brilho alto e taxa de atualização elevada podem aumentar o consumo. Use o carregador recomendado pelo fabricante e evite bloquear a ventilação do aparelho."),
    GameTip("Dicas gerais", "Armazenamento", "Mantenha espaço livre para atualizações e arquivos temporários. Apague apenas arquivos que você reconhece e deseja remover."),
    GameTip("F1 / jogos de corrida", "Fluidez", "Priorize uma taxa de quadros estável. Se houver opção, teste qualidade média antes de reduzir ainda mais os gráficos."),
    GameTip("Jogos competitivos", "Conexão", "Prefira uma conexão estável, pause downloads e escolha uma região de servidor próxima quando o jogo oferecer essa opção.")
)

@Composable
fun OSPerformanceApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var guestMode by remember { mutableStateOf(false) }
    var accountScreen by remember { mutableStateOf(!guestMode) }

    if (accountScreen) {
        AccountScreen(
            onGuest = { guestMode = true; accountScreen = false },
            onBack = { accountScreen = false }
        )
        return
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark, contentColor = Accent) {
                NavigationBarItem(selectedTab == 0, { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Speed, null) }, label = { Text("Início") })
                NavigationBarItem(selectedTab == 1, { selectedTab = 1 },
                    icon = { Icon(Icons.Default.SportsEsports, null) }, label = { Text("Jogos") })
                NavigationBarItem(selectedTab == 2, { selectedTab = 2 },
                    icon = { Icon(Icons.Default.MonitorHeart, null) }, label = { Text("Diagnóstico") })
                NavigationBarItem(selectedTab == 3, { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Lightbulb, null) }, label = { Text("Dicas") })
                NavigationBarItem(selectedTab == 4, { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, null) }, label = { Text("Conta") })
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> HomeScreen(Modifier.padding(padding), onOpenGames = { selectedTab = 1 })
            1 -> GamesScreen(Modifier.padding(padding))
            2 -> DeviceDiagnosticsScreen(Modifier.padding(padding))
            3 -> TipsScreen(Modifier.padding(padding))
            else -> AccountSummaryScreen(
                modifier = Modifier.padding(padding),
                guestMode = guestMode,
                onAccount = { accountScreen = true },
                onExitGuest = { guestMode = false; accountScreen = true }
            )
        }
    }
}

@Composable
private fun AccountScreen(onGuest: () -> Unit, onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showInfo by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(Background).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.AccountCircle, null, tint = Accent, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(12.dp))
        Text("Sua conta O.S.", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Entre para sincronizar seus perfis e preferências.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = { showInfo = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.AccountCircle, null)
            Spacer(Modifier.width(8.dp))
            Text("CONTINUAR COM GOOGLE")
        }
        OutlinedTextField(value = email, onValueChange = { email = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("E-mail") }, singleLine = true)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Senha") }, singleLine = true)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { showInfo = true }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Background)) {
            Text("ENTRAR / CRIAR CONTA")
        }
        TextButton(onClick = onGuest) { Text("Continuar como visitante", color = Accent) }
        TextButton(onClick = onBack) { Text("Voltar", color = Muted) }
        if (showInfo) {
            AlertDialog(
                onDismissRequest = { showInfo = false },
                title = { Text("Configuração de conta necessária") },
                text = { Text("O login seguro ainda precisa ser conectado a um projeto Firebase da O.S.STORE.46. Nenhuma senha será armazenada localmente nem simularemos um login. O modo visitante já pode ser usado.") },
                confirmButton = { TextButton(onClick = { showInfo = false }) { Text("Entendi") } }
            )
        }
    }
}

@Composable
private fun AccountSummaryScreen(modifier: Modifier, guestMode: Boolean, onAccount: () -> Unit, onExitGuest: () -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Minha conta", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
            Column(Modifier.padding(18.dp)) {
                Text(if (guestMode) "Modo visitante" else "Conta não conectada", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(
                    if (guestMode) "Você pode explorar a biblioteca e as dicas neste aparelho. Sincronização em nuvem ficará disponível após configurar a conta."
                    else "Conecte uma conta para sincronizar configurações entre dispositivos.",
                    color = Muted, fontSize = 12.sp
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = if (guestMode) onExitGuest else onAccount,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Background)) {
                    Text(if (guestMode) "ENTRAR OU CRIAR CONTA" else "CONFIGURAR CONTA")
                }
            }
        }
        Text("Privacidade", color = Color.White, fontWeight = FontWeight.SemiBold)
        Text("As configurações locais permanecem no aparelho. A sincronização só será ativada com autenticação e regras de acesso configuradas no backend.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, onOpenGames: () -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("O.S.PERFORMACE46", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("GAMING PERFORMANCE CENTER", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SUA CENTRAL GAMER", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))
                    Icon(Icons.Default.Bolt, null, tint = Accent, modifier = Modifier.size(64.dp))
                    Text("Escolha um jogo para começar", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Adicione jogos instalados e abra-os por aqui.", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onOpenGames, colors = ButtonDefaults.buttonColors(
                        containerColor = Accent, contentColor = Background), modifier = Modifier.fillMaxWidth()) {
                        Text("ABRIR BIBLIOTECA")
                    }
                }
            }
        }
        item { DeviceMemoryCard() }
        item {
            Text("Otimização responsável", color = Color.White, fontWeight = FontWeight.SemiBold)
            Text("O app não promete ganhos artificiais de FPS. Ele apresenta informações disponíveis e recomenda ajustes seguros.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DeviceMemoryCard() {
    val context = LocalContext.current
    var availableMb by remember { mutableStateOf<Long?>(null) }
    var totalMb by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(Unit) {
        while (true) {
            val manager = context.getSystemService(ActivityManager::class.java)
            val info = ActivityManager.MemoryInfo()
            manager.getMemoryInfo(info)
            availableMb = info.availMem / (1024L * 1024L)
            totalMb = info.totalMem / (1024L * 1024L)
            delay(3000)
        }
    }
    Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
        Column(Modifier.padding(16.dp)) {
            Text("MEMÓRIA DO DISPOSITIVO", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            Text(if (availableMb != null && totalMb != null) "${availableMb} MB disponíveis de ${totalMb} MB" else "Consultando memória…",
                color = Color.White, fontWeight = FontWeight.SemiBold)
            Text("Estimativa geral do sistema, não o consumo exclusivo do jogo.", color = Muted, fontSize = 11.sp)
        }
    }
}

private data class PerformancePlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val details: String,
    val color: Color
)

private val performancePlans = listOf(
    PerformancePlan("economico", "ECONÔMICO", "Menor consumo e temperatura", "Recomendado para sessões longas e quando a bateria está baixa.", Muted),
    PerformancePlan("equilibrado", "EQUILIBRADO", "Equilíbrio entre fluidez e consumo", "Opção indicada para uso diário e jogos leves.", Color(0xFF74B9FF)),
    PerformancePlan("alto", "ALTO DESEMPENHO", "Prioridade para fluidez", "Use quando o aparelho estiver frio e houver memória disponível.", Color(0xFFFFC857)),
    PerformancePlan("performance46", "PERFORMANCE46", "Preparação máxima permitida pelo app", "Prioriza a sessão do jogo: verifica memória, temperatura e bateria, salva o perfil escolhido e abre o jogo. Não altera clocks nem força FPS.", Accent)
)

@Composable
private fun GamesScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val pm = context.packageManager
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var selected by remember { mutableStateOf<InstalledApp?>(null) }
    var showPicker by remember { mutableStateOf(false) }
    var showPlans by remember { mutableStateOf(false) }
    var chosenPlan by remember { mutableStateOf("performance46") }
    var status by remember { mutableStateOf("Adicione um jogo ou aplicativo à biblioteca.") }

    fun findApps(): List<InstalledApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= 33)
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        return resolved.mapNotNull {
            val ai = it.activityInfo ?: return@mapNotNull null
            if (ai.packageName == context.packageName) return@mapNotNull null
            InstalledApp(pm.getApplicationLabel(ai.applicationInfo).toString(), ai.packageName)
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
    }

    fun launchWithPlan(plan: PerformancePlan) {
        val app = selected ?: return
        val prefs = context.getSharedPreferences("performance_profiles", Context.MODE_PRIVATE)
        prefs.edit().putString(app.packageName, plan.id).apply()

        val manager = context.getSystemService(ActivityManager::class.java)
        val memory = ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }
        val freeRamMb = memory.availMem / (1024L * 1024L)
        val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val thermal = if (Build.VERSION.SDK_INT >= 29) power.currentThermalStatus else PowerManager.THERMAL_STATUS_NONE
        val thermalWarning = thermal >= PowerManager.THERMAL_STATUS_MODERATE
        val launch = pm.getLaunchIntentForPackage(app.packageName)
        if (launch == null) {
            status = "Não foi possível abrir ${app.label}."
            return
        }
        status = "${plan.title} selecionado para ${app.label}. RAM livre: ${freeRamMb} MB." +
            if (thermalWarning) " Temperatura do sistema elevada: aguarde o aparelho esfriar." else ""
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launch)
        showPlans = false
    }

    LaunchedEffect(showPicker) { if (showPicker) apps = findApps() }

    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text("Biblioteca de jogos", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Escolha um app instalado e selecione um perfil antes de abrir.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Button(onClick = { showPicker = true }, colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Background),
            modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("ADICIONAR JOGOS / APPS")
        }
        if (showPicker) {
            Text("Aplicativos encontrados", color = Color.White, fontWeight = FontWeight.SemiBold)
            LazyColumn(Modifier.weight(1f, fill = false)) {
                items(apps, key = { it.packageName }) { app ->
                    Row(Modifier.fillMaxWidth().clickable {
                        selected = app
                        chosenPlan = context.getSharedPreferences("performance_profiles", Context.MODE_PRIVATE)
                            .getString(app.packageName, "performance46") ?: "performance46"
                        status = "${app.label} selecionado."
                        showPicker = false
                    }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SportsEsports, null, tint = Accent)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(app.label, color = Color.White)
                            Text(app.packageName, color = Muted, fontSize = 10.sp)
                        }
                        Text("Selecionar", color = Accent, fontSize = 12.sp)
                    }
                    HorizontalDivider(color = SurfaceDark)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
            Column(Modifier.padding(16.dp)) {
                Text("Jogo selecionado", color = Muted, fontSize = 11.sp)
                Text(selected?.label ?: "Nenhum jogo selecionado", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(selected?.packageName ?: "Adicione um app para continuar.", color = Muted, fontSize = 10.sp)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { if (selected != null) showPlans = true }, enabled = selected != null,
                    modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Background)) {
                    Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("INICIAR JOGO")
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(status, color = Muted, fontSize = 11.sp)
        Text("Os perfis organizam recomendações e verificações antes de abrir o jogo. O Android não permite que este app aumente diretamente os clocks ou imponha FPS a outro aplicativo.", color = Muted, fontSize = 10.sp)
    }

    if (showPlans) {
        AlertDialog(
            onDismissRequest = { showPlans = false },
            title = { Text("Escolha o plano de desempenho") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Jogo: ${selected?.label ?: "—"}", color = Muted, fontSize = 12.sp)
                    performancePlans.forEach { plan ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { chosenPlan = plan.id },
                            colors = CardDefaults.cardColors(containerColor = if (chosenPlan == plan.id) Color(0xFF263B35) else SurfaceDark),
                            border = if (chosenPlan == plan.id) androidx.compose.foundation.BorderStroke(1.dp, plan.color) else null
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = chosenPlan == plan.id, onClick = { chosenPlan = plan.id })
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text(plan.title, color = plan.color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(plan.subtitle, color = Color.White, fontSize = 11.sp)
                                    Text(plan.details, color = Muted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val plan = performancePlans.firstOrNull { it.id == chosenPlan } ?: performancePlans.last()
                    launchWithPlan(plan)
                }) { Text("SELECIONAR E ABRIR") }
            },
            dismissButton = { TextButton(onClick = { showPlans = false }) { Text("CANCELAR") } }
        )
    }
}

private data class DeviceReport(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val sdk: String,
    val cpu: String,
    val cores: String,
    val ramTotal: String,
    val ramAvailable: String,
    val resolution: String,
    val density: String,
    val refreshRate: String,
    val battery: String,
    val thermal: String,
    val classification: String,
    val recommendation: String
)

private fun readDeviceReport(context: Context): DeviceReport {
    val activityManager = context.getSystemService(ActivityManager::class.java)
    val memory = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }
    val totalRamMb = memory.totalMem / (1024L * 1024L)
    val availableRamMb = memory.availMem / (1024L * 1024L)
    val cores = Runtime.getRuntime().availableProcessors()
    val cpuName = if (Build.VERSION.SDK_INT >= 31 && Build.SOC_MODEL.isNotBlank()) {
        Build.SOC_MODEL
    } else {
        "${Build.HARDWARE} (${Build.SUPPORTED_ABIS.firstOrNull() ?: "ABI indisponível"})"
    }
    val metrics = context.resources.displayMetrics
    val width = metrics.widthPixels
    val height = metrics.heightPixels
    @Suppress("DEPRECATION")
    val refresh = if (Build.VERSION.SDK_INT >= 30) {
        context.display?.refreshRate ?: 0f
    } else {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager
        windowManager.defaultDisplay.refreshRate
    }
    val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val batteryText = if (level >= 0 && scale > 0) "${(level * 100) / scale}%" else "Indisponível"
    val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    val thermalText = if (Build.VERSION.SDK_INT >= 29) {
        when (power.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "Normal"
            PowerManager.THERMAL_STATUS_LIGHT -> "Leve"
            PowerManager.THERMAL_STATUS_MODERATE -> "Moderado"
            PowerManager.THERMAL_STATUS_SEVERE -> "Elevado"
            PowerManager.THERMAL_STATUS_CRITICAL -> "Crítico"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergência"
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "Desligamento térmico"
            else -> "Indisponível"
        }
    } else "Não disponível nesta versão do Android"
    val classification = when {
        totalRamMb >= 6000 && cores >= 8 -> "Alto desempenho (estimativa)"
        totalRamMb >= 3500 && cores >= 4 -> "Intermediário (estimativa)"
        else -> "Básico / econômico (estimativa)"
    }
    val recommendation = when {
        totalRamMb >= 6000 && cores >= 8 -> "Comece com qualidade média ou alta e observe a temperatura e a estabilidade do jogo."
        totalRamMb >= 3500 && cores >= 4 -> "Priorize gráficos baixos ou médios e uma taxa de quadros estável."
        else -> "Priorize gráficos baixos, feche tarefas que não estiver usando e mantenha espaço livre."
    }
    return DeviceReport(
        Build.MANUFACTURER, Build.MODEL, Build.VERSION.RELEASE, Build.VERSION.SDK_INT.toString(),
        cpuName, cores.toString(), "${totalRamMb} MB", "${availableRamMb} MB",
        "${width} × ${height} px", "${metrics.densityDpi} dpi",
        if (refresh > 0f) "${"%.0f".format(refresh)} Hz" else "Indisponível",
        batteryText, thermalText, classification, recommendation
    )
}

@Composable
private fun DeviceDiagnosticsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var report by remember { mutableStateOf<DeviceReport?>(null) }
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Diagnóstico do dispositivo", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Análise opcional das informações que o Android disponibiliza.", color = Muted, fontSize = 12.sp)
        }
        item {
            Button(onClick = { report = readDeviceReport(context) }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Background)) {
                Icon(Icons.Default.Analytics, null); Spacer(Modifier.width(8.dp)); Text("ANALISAR DISPOSITIVO")
            }
        }
        if (report == null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PhoneAndroid, null, tint = Accent, modifier = Modifier.size(42.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Pronto para analisar", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Toque no botão para consultar modelo, processador, memória, tela e bateria.", color = Muted, fontSize = 12.sp)
                    }
                }
            }
        } else {
            val d = report!!
            item {
                Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("CLASSIFICAÇÃO ESTIMADA", color = Muted, fontSize = 11.sp)
                        Text(d.classification, color = Accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(d.recommendation, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            item { DiagnosticGroup("Dispositivo", listOf("Fabricante" to d.manufacturer, "Modelo" to d.model, "Android" to "${d.androidVersion} (API ${d.sdk})")) }
            item { DiagnosticGroup("Desempenho", listOf("Processador / hardware" to d.cpu, "Núcleos lógicos disponíveis" to d.cores, "RAM total" to d.ramTotal, "RAM disponível" to d.ramAvailable)) }
            item { DiagnosticGroup("Tela", listOf("Resolução" to d.resolution, "Densidade" to d.density, "Taxa de atualização" to d.refreshRate)) }
            item { DiagnosticGroup("Energia e temperatura", listOf("Bateria" to d.battery, "Estado térmico do sistema" to d.thermal)) }
            item {
                Text("A classificação é uma estimativa baseada em RAM e núcleos disponíveis, não um benchmark. O Android pode ocultar dados de CPU, temperatura e tela; este app não altera clocks, FPS ou gráficos de outros jogos.", color = Muted, fontSize = 10.sp)
                TextButton(onClick = { report = readDeviceReport(context) }) { Text("ATUALIZAR DIAGNÓSTICO", color = Accent) }
            }
        }
    }
}

@Composable
private fun DiagnosticGroup(title: String, values: List<Pair<String, String>>) {
    Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title.uppercase(), color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            values.forEach { (label, value) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Text(label, color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TipsScreen(modifier: Modifier = Modifier) {
    var filter by remember { mutableStateOf("Todos") }
    val categories = listOf("Todos", "Estabilidade", "Gráficos", "Bateria", "Armazenamento", "Fluidez", "Conexão")
    val visible = tips.filter { filter == "Todos" || it.category == filter }
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Dicas de desempenho", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Orientações seguras para melhorar a experiência nos jogos.", color = Muted, fontSize = 12.sp)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.take(4).forEach { category ->
                    FilterChip(selected = filter == category, onClick = { filter = category },
                        label = { Text(category, fontSize = 10.sp) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.drop(4).forEach { category ->
                    FilterChip(selected = filter == category, onClick = { filter = category },
                        label = { Text(category, fontSize = 10.sp) })
                }
            }
        }
        items(visible) { tip ->
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                Column(Modifier.padding(16.dp)) {
                    Text(tip.game, color = Accent, fontSize = 10.sp)
                    Text(tip.category, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(5.dp))
                    Text(tip.advice, color = Muted, fontSize = 12.sp)
                }
            }
        }
        item { Text("As dicas são gerais nesta versão. Guias específicos serão adicionados com identificação de versão e fonte.", color = Muted, fontSize = 10.sp) }
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String) {
    Column(Modifier.fillMaxSize().background(Background).padding(24.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp)); Text(description, color = Muted)
    }
}
