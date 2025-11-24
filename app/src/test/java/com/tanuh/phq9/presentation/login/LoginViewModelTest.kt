package com.tanuh.phq9.presentation.login

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.tanuh.phq9.domain.usecase.LoginUserUseCase
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

@ExperimentalCoroutinesApi
class LoginViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: LoginViewModel
    private lateinit var loginUserUseCase: LoginUserUseCase
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        loginUserUseCase = mockk()
        viewModel = LoginViewModel(loginUserUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `onUsernameChange updates username state`() {
        // Given
        val newUsername = "testuser"
        
        // When
        viewModel.onUsernameChange(newUsername)
        
        // Then
        assertEquals(newUsername, viewModel.username.value)
    }

    @Test
    fun `onUsernameChange clears error`() {
        // Given
        viewModel.onError("Test error")
        
        // When
        viewModel.onUsernameChange("newuser")
        
        // Then
        assertNull(viewModel.error.value)
    }

    @Test
    fun `onPasswordChange updates password state`() {
        // Given
        val newPassword = "testpass123"
        
        // When
        viewModel.onPasswordChange(newPassword)
        
        // Then
        assertEquals(newPassword, viewModel.password.value)
    }

    @Test
    fun `onPasswordChange clears error`() {
        // Given
        viewModel.onError("Test error")
        
        // When
        viewModel.onPasswordChange("newpass")
        
        // Then
        assertNull(viewModel.error.value)
    }

    @Test
    fun `onLoginClick with empty username shows error`() {
        // Given
        viewModel.onUsernameChange("")
        viewModel.onPasswordChange("password123")
        
        // When
        viewModel.onLoginClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals("Please enter both username and password", viewModel.error.value)
        assertFalse(viewModel.loginSuccess.value)
        coVerify(exactly = 0) { loginUserUseCase(any(), any()) }
    }

    @Test
    fun `onLoginClick with empty password shows error`() {
        // Given
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("")
        
        // When
        viewModel.onLoginClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals("Please enter both username and password", viewModel.error.value)
        assertFalse(viewModel.loginSuccess.value)
    }

    @Test
    fun `onLoginClick with blank username shows error`() {
        // Given
        viewModel.onUsernameChange("   ")
        viewModel.onPasswordChange("password123")
        
        // When
        viewModel.onLoginClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals("Please enter both username and password", viewModel.error.value)
    }

    @Test
    fun `onLoginClick with valid credentials and success result updates state`() = runTest {
        // Given
        val username = "testuser"
        val password = "testpass123"
        viewModel.onUsernameChange(username)
        viewModel.onPasswordChange(password)
        
        coEvery { loginUserUseCase(username, password) } returns Result.success("user-id-123")
        
        // When
        viewModel.onLoginClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertTrue(viewModel.loginSuccess.value)
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.error.value)
        coVerify { loginUserUseCase(username, password) }
    }

    @Test
    fun `onLoginClick with invalid credentials shows error`() = runTest {
        // Given
        val username = "wronguser"
        val password = "wrongpass"
        val errorMessage = "Invalid credentials"
        viewModel.onUsernameChange(username)
        viewModel.onPasswordChange(password)
        
        coEvery { loginUserUseCase(username, password) } returns Result.failure(Exception(errorMessage))
        
        // When
        viewModel.onLoginClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertFalse(viewModel.loginSuccess.value)
        assertFalse(viewModel.isLoading.value)
        assertEquals(errorMessage, viewModel.error.value)
    }

    @Test
    fun `onLoginClick sets loading state during execution`() = runTest {
        // Given
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("testpass123")
        
        coEvery { loginUserUseCase(any(), any()) } coAnswers {
            delay(100)
            Result.success("user-id")
        }
        
        // When
        viewModel.onLoginClick()
        
        // Then - loading should be true before completion
        assertTrue(viewModel.isLoading.value)
        
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then - loading should be false after completion
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `onLoginClick trims whitespace from username`() = runTest {
        // Given
        val username = "  testuser  "
        val password = "testpass123"
        viewModel.onUsernameChange(username)
        viewModel.onPasswordChange(password)
        
        coEvery { loginUserUseCase(username.trim(), password) } returns Result.success("user-id")
        
        // When
        viewModel.onLoginClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify { loginUserUseCase(username.trim(), password) }
    }

    @Test
    fun `onError sets error state and stops loading`() {
        // Given
        val errorMessage = "Network error"
        
        // When
        viewModel.onError(errorMessage)
        
        // Then
        assertEquals(errorMessage, viewModel.error.value)
        assertFalse(viewModel.isLoading.value)
    }
}
