package pl.kacper.misterski.rangestats.core.testing.fake

import pl.kacper.misterski.rangestats.core.domain.enums.AppPermission
import pl.kacper.misterski.rangestats.core.domain.enums.PermissionStatus
import pl.kacper.misterski.rangestats.core.domain.repository.PermissionRepository

class FakePermissionRepository : PermissionRepository {
    val statuses = mutableMapOf<AppPermission, PermissionStatus>()

    override suspend fun getStatus(permission: AppPermission): PermissionStatus =
        statuses[permission] ?: PermissionStatus.DENIED
}
