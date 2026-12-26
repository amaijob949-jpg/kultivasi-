package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppScreen
import com.example.model.OverlayTab
import com.example.ui.screens.CharacterCreatorScreen
import com.example.ui.screens.DialogueDialog
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.RpgOverlaySheet
import com.example.ui.theme.XianxiaTheme
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XianxiaTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val saveSlots by viewModel.saveSlots.collectAsStateWithLifecycle()

                Box(modifier = Modifier.fillMaxSize()) {
                    when (uiState.screen) {
                        AppScreen.MAIN_MENU -> {
                            MainMenuScreen(
                                hasAnySave = uiState.hasAnySave,
                                saveSlots = saveSlots,
                                onNewGame = { viewModel.openCharacterCreator() },
                                onContinue = { viewModel.continueLatestGame() },
                                onLoadSlot = { viewModel.loadSlot(it) },
                                onDeleteSlot = { viewModel.deleteSlot(it) },
                                onOpenSettings = { viewModel.openOverlay(OverlayTab.SETTINGS) },
                                onExit = { finish() },
                            )
                        }
                        AppScreen.CHARACTER_CREATOR -> {
                            CharacterCreatorScreen(
                                onBack = { viewModel.backToMainMenu() },
                                onCreate = { appearance -> viewModel.startNewGame(appearance) },
                            )
                        }
                        AppScreen.GAMEPLAY -> {
                            GameplayScreen(
                                state = uiState,
                                viewModel = viewModel,
                            )
                        }
                    }

                    // Active RPG Overlay Drawer or Settings modal
                    val overlay = uiState.activeOverlay
                    if (overlay != null) {
                        RpgOverlaySheet(
                            activeTab = overlay,
                            state = uiState,
                            saveSlots = saveSlots,
                            viewModel = viewModel,
                            inGameplay = uiState.screen == AppScreen.GAMEPLAY,
                            onClose = { viewModel.openOverlay(null) },
                        )
                    }

                    // Branching NPC Dialogue Dialog
                    val dialogue = uiState.activeDialogue
                    if (dialogue != null) {
                        DialogueDialog(
                            dialogue = dialogue,
                            affinity = uiState.snapshot.npcAffinity[dialogue.npc.id] ?: 0,
                            onSelectChoice = { viewModel.selectDialogueChoice(it) },
                            onClose = { viewModel.closeDialogue() },
                        )
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPause()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResume()
    }
}
