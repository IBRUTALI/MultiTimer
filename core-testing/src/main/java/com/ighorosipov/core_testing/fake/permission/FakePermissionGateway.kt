package com.ighorosipov.core_testing.fake.permission

import com.ighorosipov.domain.permission.PermissionGateway

class FakePermissionGateway : PermissionGateway {
    var hasPermission = true

    override fun hasNotificationPermission(): Boolean = hasPermission
}