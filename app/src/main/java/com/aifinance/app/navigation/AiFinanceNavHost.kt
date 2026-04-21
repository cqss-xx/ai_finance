package com.aifinance.app.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import com.aifinance.feature.add_transaction.navigation.addTransactionScreen
import com.aifinance.feature.category_management.navigation.categoryManagementScreen
import com.aifinance.feature.home.ASSET_MANAGEMENT_ROUTE
import com.aifinance.feature.home.ADD_ASSET_ACCOUNT_ROUTE
import com.aifinance.feature.home.ADD_ASSET_DETAIL_ROUTE
import com.aifinance.feature.home.EDIT_ASSET_ACCOUNT_ROUTE
import com.aifinance.feature.home.AddAssetAccountScreen
import com.aifinance.feature.home.AddAssetDetailScreen
import com.aifinance.feature.home.AssetManagementScreen
import com.aifinance.feature.home.EditAssetAccountScreen
import com.aifinance.feature.home.ImportExportScreen // 导入新界面
import com.aifinance.feature.home.BillImportScreen // 💡 需新建此组件
import com.aifinance.feature.home.AlipayImportScreen // 💡 需新建此组件
import com.aifinance.feature.home.addAssetDetailRoute
import com.aifinance.feature.home.editAssetAccountRoute
import com.aifinance.feature.home.navigation.HOME_ROUTE
import com.aifinance.feature.home.navigation.homeScreen
import com.aifinance.feature.scheduled.navigation.navigateToScheduledTransactionAdd
import com.aifinance.feature.scheduled.navigation.scheduledTransactionAddScreen
import com.aifinance.feature.scheduled.navigation.scheduledTransactionScreen
import com.aifinance.feature.statistics.navigation.navigateToStatistics
import com.aifinance.feature.settings.navigation.settingsScreen
import com.aifinance.feature.statistics.navigation.statisticsScreen
import com.aifinance.feature.transactions.navigation.TRANSACTIONS_ROUTE
import com.aifinance.feature.transactions.navigation.calendarTransactionsScreen
import com.aifinance.feature.transactions.navigation.navigateToTransactionDetail
import com.aifinance.feature.transactions.navigation.transactionDetailScreen
import com.aifinance.feature.transactions.navigation.transactionsScreen

// 定义导入导出路由常量
const val IMPORT_EXPORT_ROUTE = "import_export_route"
const val BILL_IMPORT_ROUTE = "bill_import_route"
const val ALIPAY_IMPORT_ROUTE = "alipay_import_route"

@Composable
fun AiFinanceNavHost(
    navController: NavHostController,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = HOME_ROUTE,
        modifier = modifier,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        homeScreen(
            onOpenDrawer = onOpenDrawer,
            onNavigateToAssetManagement = {
                navController.navigate(ASSET_MANAGEMENT_ROUTE)
            },
            onNavigateToStatistics = {
                navController.navigateToStatistics()
            },
            onNavigateToTransactionDetail = { transactionId ->
                navController.navigateToTransactionDetail(transactionId)
            },
            // 在 homeScreen 的回调中处理侧边栏点击“导入导出”的动作
            onNavigateToImportExport = {
                navController.navigate(IMPORT_EXPORT_ROUTE)
            }
        )

        // 1. 导入导出主页
        composable(IMPORT_EXPORT_ROUTE) {
            ImportExportScreen(
                onBack = { navController.popBackStack() },
                onNavigateToImport = { navController.navigate(BILL_IMPORT_ROUTE) }, // 💡 点击账单导入跳转
                onNavigateToExport = { /* TODO */ }
            )
        }

        // 2. 选择账单来源页面
        composable(BILL_IMPORT_ROUTE) {
            BillImportScreen(
                onBack = { navController.popBackStack() },
                onSelectAlipay = { navController.navigate(ALIPAY_IMPORT_ROUTE) } // 💡 点击支付宝跳转
            )
        }

        // 3. 支付宝导入执行页面
        composable(ALIPAY_IMPORT_ROUTE) {
            AlipayImportScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(ASSET_MANAGEMENT_ROUTE) {
            AssetManagementScreen(
                onBack = { navController.popBackStack() },
                onAddAccount = { navController.navigate(ADD_ASSET_ACCOUNT_ROUTE) },
                onAccountClick = { accountId ->
                    navController.navigate(editAssetAccountRoute(accountId))
                }
            )
        }

        composable(ADD_ASSET_ACCOUNT_ROUTE) {
            AddAssetAccountScreen(
                onBack = { navController.popBackStack() },
                onPresetClick = { presetKey ->
                    navController.navigate(addAssetDetailRoute(presetKey))
                }
            )
        }

        composable(
            route = ADD_ASSET_DETAIL_ROUTE,
            arguments = listOf(navArgument("presetKey") { type = NavType.StringType }),
        ) { backStackEntry ->
            val presetKey = backStackEntry.arguments?.getString("presetKey") ?: "custom_asset"
            AddAssetDetailScreen(
                presetKey = presetKey,
                onBack = { navController.popBackStack() },
                onSaved = {
                    navController.popBackStack(ASSET_MANAGEMENT_ROUTE, inclusive = false)
                }
            )
        }

        composable(
            route = EDIT_ASSET_ACCOUNT_ROUTE,
            arguments = listOf(navArgument("accountId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val accountId = backStackEntry.arguments?.getString("accountId") ?: ""
            EditAssetAccountScreen(
                accountId = accountId,
                onBack = { navController.popBackStack() },
                onSaved = {
                    navController.popBackStack(ASSET_MANAGEMENT_ROUTE, inclusive = false)
                }
            )
        }

        transactionsScreen(
            onNavigateToTransactionDetail = { transactionId ->
                navController.navigateToTransactionDetail(transactionId)
            }
        )
        calendarTransactionsScreen(
            onBack = { navController.popBackStack() },
            onNavigateToTransactionDetail = { transactionId ->
                navController.navigateToTransactionDetail(transactionId)
            },
        )
        transactionDetailScreen(
            onBack = { navController.popBackStack() },
            onSaved = { navController.popBackStack() },
        )
        statisticsScreen(onBack = { navController.popBackStack() })
        settingsScreen(onBack = { navController.popBackStack() })
        categoryManagementScreen(onBack = { navController.popBackStack() })
        scheduledTransactionScreen(
            onBack = { navController.popBackStack() },
            onNavigateToAdd = { navController.navigateToScheduledTransactionAdd() },
        )
        scheduledTransactionAddScreen(onBack = { navController.popBackStack() })
        addTransactionScreen(
            onBack = { navController.popBackStack() },
            onSuccess = { navController.popBackStack() }
        )
    }
}