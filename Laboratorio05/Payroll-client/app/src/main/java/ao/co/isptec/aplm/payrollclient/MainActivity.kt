package ao.co.isptec.aplm.payrollclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ao.co.isptec.aplm.payrollclient.ui.PayrollScreen
import ao.co.isptec.aplm.payrollclient.ui.theme.PayrollClientTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PayrollClientTheme {
                PayrollScreen()
            }
        }
    }
}
