package com.example.kirvana.feature.permissions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionsViewModelTest {

    @Test
    fun startsWithNoResults() {
        val s = PermissionsViewModel().state.value
        assertNull(s.location)
        assertNull(s.notifications)
    }

    @Test
    fun locationGrantedAndDenied() {
        val vm = PermissionsViewModel()
        vm.onLocationPermissionResult(granted = true)
        assertEquals(PermissionResult.Granted, vm.state.value.location)
        vm.onLocationPermissionResult(granted = false)
        assertEquals(PermissionResult.Denied, vm.state.value.location)
    }

    @Test
    fun locationSkipped() {
        val vm = PermissionsViewModel()
        vm.onLocationSkipped()
        assertEquals(PermissionResult.Skipped, vm.state.value.location)
    }

    @Test
    fun validZipIsStored() {
        val vm = PermissionsViewModel()
        assertTrue(vm.onZipEntered("94110"))
        assertEquals(PermissionResult.Zip("94110"), vm.state.value.location)
    }

    @Test
    fun invalidZipIsRejectedAndNothingStored() {
        val vm = PermissionsViewModel()
        assertFalse(vm.onZipEntered("9411"))
        assertFalse(vm.onZipEntered("9411a"))
        assertFalse(vm.onZipEntered("941100"))
        assertNull(vm.state.value.location)
    }

    @Test
    fun sanitizeZipKeepsFirstFiveAsciiDigits() {
        assertEquals("94110", PermissionsViewModel.sanitizeZip("94a1-10 99"))
        assertEquals("", PermissionsViewModel.sanitizeZip("abc"))
        assertEquals("23", PermissionsViewModel.sanitizeZip("１23")) // full-width digit dropped
    }

    @Test
    fun isValidZip() {
        assertTrue(PermissionsViewModel.isValidZip("00501"))
        assertFalse(PermissionsViewModel.isValidZip(""))
        assertFalse(PermissionsViewModel.isValidZip("1234"))
    }

    @Test
    fun notificationResults() {
        val vm = PermissionsViewModel()
        vm.onNotificationPermissionResult(granted = false)
        assertEquals(PermissionResult.Denied, vm.state.value.notifications)
        vm.onNotificationsSkipped()
        assertEquals(PermissionResult.Skipped, vm.state.value.notifications)
        vm.onNotificationPermissionResult(granted = true)
        assertEquals(PermissionResult.Granted, vm.state.value.notifications)
    }

    @Test
    fun notificationPermissionOnlyNeededFromApi33() {
        assertFalse(PermissionsViewModel.needsNotificationPermission(32))
        assertTrue(PermissionsViewModel.needsNotificationPermission(33))
        assertTrue(PermissionsViewModel.needsNotificationPermission(37))
    }
}
