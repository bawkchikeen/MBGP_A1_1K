package com.nyp.scaffoldingapp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlinx.coroutines.launch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.ui.fruit.FruitDetail
import com.nyp.scaffoldingapp.ui.fruit.FruitOfTheDay
import com.nyp.scaffoldingapp.ui.fruit.FruitRankings
import com.nyp.scaffoldingapp.ui.pages.*
import com.nyp.scaffoldingapp.ui.theme.ScaffoldingTheme
import com.nyp.scaffoldingapp.ui.user.UserScreen
import com.nyp.scaffoldingapp.ui.pages.AppSettings

/**
 * The four bottom tabs. An enum keeps the list in one place — add a tab here
 * and the navigation bar updates itself.
 */
enum class Tab(
    val label: String,
    @DrawableRes val icon: Int? = null,
    val vector: ImageVector? = null
) {
    PAGE1("FruitOTD", R.drawable.ic_home),
    PAGE2("2", R.drawable.ic_email),
    PAGE3("3", R.drawable.ic_list),
    PAGE4("4", R.drawable.ic_star),
    PAGE5("Settings", vector = Icons.Default.Settings)
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ScaffoldingTheme {
                AppScaffold()
            }
        }
    }
}

//@Composable
//fun AppScaffold() {
//    // rememberSaveable, not remember: the selected tab must survive a rotation.
//    var selectedTab by rememberSaveable { mutableStateOf(Tab.PAGE1) }
//
//    Scaffold(
//        bottomBar = {
//            NavigationBar {
//                Tab.entries.forEach { tab ->
//                    NavigationBarItem(
//                        selected = selectedTab == tab,
//                        onClick = { selectedTab = tab },
//                        icon = {
//                            if (tab.vector != null) {
//                                Icon(imageVector = tab.vector, contentDescription = tab.label)
//                            } else {
//                                Icon(painter = painterResource(tab.icon!!), contentDescription = tab.label)
//                            }
//                        },
//                        label = { Text(tab.label) }
//                    )
//                }
//            }
//        }
//    ) { padding ->
//        // Use the padding Scaffold gives you, or your content hides behind
//        // the navigation bar.
//        Box(Modifier.padding(padding).fillMaxSize()) {
//            when (selectedTab) {
//                Tab.PAGE1 -> Page1()
//                Tab.PAGE2 -> Page2()
//                Tab.PAGE3 -> UserScreen()
//                Tab.PAGE4 -> Page4()
//                Tab.PAGE5 -> Page5()
//            }
//        }
//    }
//}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold() {
    var selectedTab by rememberSaveable { mutableStateOf(Tab.PAGE1) }
    var selectedFruitId by rememberSaveable { mutableStateOf<Int?>(null) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(260.dp)) {
                Text(
                    "Menu",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(24.dp)
                )
                Tab.entries.forEach { tab ->
                    NavigationDrawerItem(
                        selected = selectedTab == tab,
                        onClick = {
                            selectedTab = tab
                            selectedFruitId = null
                            scope.launch { drawerState.close() }
                        },
                        icon = { TabIcon(tab) },
                        label = { Text(tab.label) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    expandedHeight = 32.dp,
                    title = { Text(selectedTab.label, style = MaterialTheme.typography.titleMedium) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open menu")
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (selectedTab) {
                    Tab.PAGE1 -> FruitOfTheDay()
                    Tab.PAGE2 -> {
                        val id = selectedFruitId
                        if (id == null) {
                            FruitRankings(onFruitClick = { selectedFruitId = it })
                        } else {
                            FruitDetail(fruitId = id, onBack = { selectedFruitId = null })
                        }
                    }
                    Tab.PAGE3 -> UserScreen()
                    Tab.PAGE4 -> Page4()
                    Tab.PAGE5 -> Page5()
                }
            }
        }
    }
}

@Composable
private fun TabIcon(tab: Tab) {
    if (tab.vector != null) {
        Icon(imageVector = tab.vector, contentDescription = tab.label, modifier = Modifier.size(24.dp))
    } else {
        Icon(painter = painterResource(tab.icon!!), contentDescription = tab.label, modifier = Modifier.size(24.dp))
    }
}
