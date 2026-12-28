package org.donnico.projectv1.ui

import kotlinx.coroutines.runBlocking
import org.donnico.projectv1.auth.data.datasource.DemoAccounts
import org.donnico.projectv1.auth.data.datasource.UserLocalDataSource
import org.koin.core.context.GlobalContext

fun seedTestUsers() = runBlocking {
    val users = GlobalContext.get().get<UserLocalDataSource>()
    DemoAccounts.all.forEach { users.insert(it.user, it.password) }
}
