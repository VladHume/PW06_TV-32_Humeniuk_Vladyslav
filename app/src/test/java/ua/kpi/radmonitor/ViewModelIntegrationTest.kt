package ua.kpi.radmonitor

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ua.kpi.radmonitor.domain.Measurement
import ua.kpi.radmonitor.viewmodel.MonitorViewModel

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24, 34])
class ViewModelIntegrationTest {
    private lateinit var store: ViewModelStore
    private lateinit var vm: MonitorViewModel

    @Before fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.deleteDatabase("monitor.db")
        listOf("auth", "demo-api", "settings").forEach {
            app.getSharedPreferences(it, 0).edit().clear().commit()
        }
        store = ViewModelStore()
        vm = ViewModelProvider(store, ViewModelProvider.AndroidViewModelFactory(app))[MonitorViewModel::class.java]
    }
    @After fun tearDown() { store.clear(); Dispatchers.resetMain() }
    private suspend fun completed() {
        withTimeout(10000) { while (vm.busy.value) delay(10) }
    }
    @Test fun invalidLoginDoesNotCreateSession() {
        vm.login("invalid", "short")
        assertNull(vm.session.value)
        assertEquals("Введіть коректний email", vm.message.value)
        assertFalse(vm.busy.value)
    }
    @Test fun viewerCannotWriteAndOperatorCanPersist() = runBlocking {
        vm.login("viewer@demo.ua", "Demo12345"); completed()
        assertEquals("viewer", vm.session.value?.role)
        val m = Measurement(id = "rgr-test")
        vm.save(m)
        assertTrue(vm.repository.records.first().isEmpty())
        assertEquals("Лише оператор може змінювати записи", vm.message.value)
        vm.logout()
        vm.login("operator@demo.ua", "Demo12345"); completed()
        vm.save(m); completed()
        assertEquals(m, vm.repository.records.first().single())
        assertEquals(1, vm.history(m.id).first().size)
        vm.delete(m); completed()
        assertTrue(vm.repository.records.first().isEmpty())
    }
    @Test fun expiredRemoteSessionClearsUiAndAllowsNewLogin() = runBlocking {
        vm.login("operator@demo.ua", "Demo12345"); completed()
        vm.repository.mock.scenario = "Сеанс завершено"
        vm.sync(); completed()
        assertNull(vm.session.value)
        assertEquals("Невірні дані входу або сеанс завершено", vm.message.value)
        vm.login("viewer@demo.ua", "Demo12345"); completed()
        assertEquals("viewer", vm.session.value?.role)
        assertFalse(vm.busy.value)
    }
}
