package ca.rmen.android.poetassistant.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.usecases.GetRandomWordUseCase
import ca.rmen.android.poetassistant.main.reader.usecases.PrintPoemUseCase
import ca.rmen.android.poetassistant.main.ui.composables.MainScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : MainActivityImpl()
open class MainActivityImpl : AppCompatActivity() {

    @Inject
    lateinit var getRandomWordUseCase: GetRandomWordUseCase

    @Inject
    lateinit var printPoemUseCase: PrintPoemUseCase

    private val mainScreenViewModel: MainScreenViewModel by viewModels()

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_VIEW) {
            processIntent(intent)
        }
    }

    fun processIntent(intent: Intent) {
        intent.data?.let { uri ->
            mainScreenViewModel.onDeepLinkReceived(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        processIntent(intent)

        setContent {
            @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
            val isLargeScreen =
                calculateWindowSizeClass(this).widthSizeClass != WindowWidthSizeClass.Compact

            MainScreen(
                mainScreenViewModel = mainScreenViewModel,
                isLargeScreen = isLargeScreen,
                printPoemUseCase = printPoemUseCase,
                getRandomWordUseCase = getRandomWordUseCase,
                onStartActivity = { clazz ->
                    startActivity(Intent(this, clazz))
                }
            )
        }
    }
}

