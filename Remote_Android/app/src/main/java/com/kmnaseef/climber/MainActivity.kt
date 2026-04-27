package com.kmnaseef.climber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.kmnaseef.climber.ui.screen.ControlScreen
import com.kmnaseef.climber.ui.theme.ClimberTheme
import com.kmnaseef.climber.vm.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val vm : MainViewModel by viewModels()

        setContent {
            ClimberTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ControlScreen(
                        modifier = Modifier.padding(innerPadding),
                        verticalValue = vm.verticalValue,
                        horizontalValue = vm.horizontalValue,
                        setVerticalValue = { verticalValue ->
                            vm.verticalValue = verticalValue
                        } ,
                        setHorizontalValue = { horizontalValue ->
                            vm.horizontalValue = horizontalValue
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ClimberTheme {
        Greeting("Android")
    }
}