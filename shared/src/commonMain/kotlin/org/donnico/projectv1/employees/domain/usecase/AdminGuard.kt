package org.donnico.projectv1.employees.domain.usecase

import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.employees.domain.model.EmployeeRules

internal fun AuthRepository.requireAdmin() {
    check(currentUser.value?.isAdmin == true) { EmployeeRules.ADMIN_ONLY_MESSAGE }
}
