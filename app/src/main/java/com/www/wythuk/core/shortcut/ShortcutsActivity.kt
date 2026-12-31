package com.www.wythuk.core.shortcut

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.www.wythuk.core.lock.AppLockManager
import com.www.wythuk.core.lock.PinGateActivity
import com.www.wythuk.core.orchestration.ShortcutCoordinator
import com.www.wythuk.di.Scope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.core.qualifier.named

class ShortcutsActivity : ComponentActivity() {

    private val shortcutCoordinator: ShortcutCoordinator by inject()

    private val appLockManager: AppLockManager by inject()

    private val applicationScope: CoroutineScope by inject(named(Scope.APPLICATION))

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        // Stays open while the lock setting is read, so the PIN screen can still be started
        lifecycleScope.launch {
            if (appLockManager.isQuickControlLockRequired()) {
                startActivity(
                    PinGateActivity.intent(
                        this@ShortcutsActivity,
                        PinGateActivity.Action.SHORTCUT,
                        forwarded = intent,
                    ),
                )
            } else {
                val shortcut = intent
                applicationScope.launch { shortcutCoordinator.handle(shortcut) }
            }
            finish()
        }
    }
}
