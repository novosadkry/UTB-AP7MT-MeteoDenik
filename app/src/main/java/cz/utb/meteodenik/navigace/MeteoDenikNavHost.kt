package cz.utb.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.utb.meteodenik.ui.detail.DetailObrazovka
import cz.utb.meteodenik.ui.mesta.SeznamMestObrazovka
import cz.utb.meteodenik.ui.provider.ProviderTestObrazovka

@Composable
fun MeteoDenikNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Seznam) {
        composable<Seznam> {
            SeznamMestObrazovka(
                onMestoKliknuto = { id ->
                    navController.navigate(Detail(mestoId = id)) {
                        launchSingleTop = true
                    }
                },
                onProviderTest = { navController.navigate(ProviderTest) { launchSingleTop = true } }
            )
        }
        composable<ProviderTest> { ProviderTestObrazovka() }
        composable<Detail> {
            DetailObrazovka(
                onZpet = { navController.popBackStack() }
            )
        }
    }
}
