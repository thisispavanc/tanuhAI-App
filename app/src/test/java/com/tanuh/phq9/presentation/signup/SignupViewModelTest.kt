package com.tanuh.phq9.presentation.signup

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.tanuh.phq9.domain.usecase.SignupUserUseCase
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
class SignupViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: SignupViewModel
    private lateinit var signupUserUseCase: SignupUserUseCase
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        signupUserUseCase = mockk()
        viewModel = SignupViewModel(signupUserUseCase)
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
    fun `onConfirmPasswordChange updates confirmPassword state`() {
        // Given
        val confirmPassword = "testpass123"
        
        // When
        viewModel.onConfirmPasswordChange(confirmPassword)
        
        // Then
        assertEquals(confirmPassword, viewModel.confirmPassword.value)
    }

    @Test
    fun `onConfirmPasswordChange clears error`() {
        // Given
        viewModel.onError("Test error")
        
        // When
        viewModel.onConfirmPasswordChange("newpass")
        
        // Then
        assertNull(viewModel.error.value)
    }

    @Test
    fun `onSignupClick with empty username shows error`() {
        // Given
        viewModel.onUsernameChange("")
        viewModel.onPasswordChange("password123")
        viewModel.onConfirmPasswordChange("password123")
        
        // When
        viewModel.onSignupClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals("Please fill in all fields", viewModel.error.value)
        assertFalse(viewModel.signupSuccess.value)
        coVerify(exactly = 0) { signupUserUseCase(any(), any()) }
    }

    @Test
    fun `onSignupClick with empty password shows error`() {
        // Given
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("")
        viewModel.onConfirmPasswordChange("")
        
        // When
        viewModel.onSignupClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals("Please fill in all fields", viewModel.error.value)
        assertFalse(viewModel.signupSuccess.value)
    }

    @Test
    fun `onSignupClick with blank fields shows error`() {
        // Given
        viewModel.onUsernameChange("   ")
        viewModel.onPasswordChange("password123")
        viewModel.onConfirmPasswordChange("password123")
        
        // When
        viewModel.onSignupClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals("Please fill in all fields", viewModel.error.value)
    }

    @Test
    fun `onSignupClick with short password shows error`() {
        // Given
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("12345")
        viewModel.onConfirmPasswordChange("12345")
        
        // When
        viewModel.onSignupClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals("Password must be at least 6 characters", viewModel.error.value)
        assertFalse(viewModel.signupSuccess.value)
    }

    @Test
    fun `onSignupClick with mismatched passwords shows error`() {
        // Given
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("password123")
        viewModel.onConfirmPasswordChange("password456")
        
        // When
        viewModel.onSignupClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals("Passwords do not match", viewModel.error.value)
        assertFalse(viewModel.signupSuccess.value)
    }

    @Test
    fun `onSignupClick with valid data and success result updates state`() = runTest {
        // Given
        val username = "testuser"
        val password = "testpass123"
        viewModel.onUsernameChange(username)
        viewModel.onPasswordChange(password)
        viewModel.onConfirmPasswordChange(password)
        
        coEvery { signupUserUseCase(username, password) } returns Result.success("user-id-123")
        
        // When
        viewModel.onSignupClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertTrue(viewModel.signupSuccess.value)
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.error.value)
        coVerify { signupUserUseCase(username, password) }
    }

    @Test
    fun `onSignupClick with duplicate username shows error`() = runTest {
        // Given
        val username = "existinguser"
        val password = "testpass123"
        val errorMessage = "Username already exists"
        viewModel.onUsernameChange(username)
        viewModel.onPasswordChange(password)
        viewModel.onConfirmPasswordChange(password)
        
        coEvery { signupUserUseCase(username, password) } returns Result.failure(Exception(errorMessage))
        
        // When
        viewModel.onSignupClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertFalse(viewModel.signupSuccess.value)
        assertFalse(viewModel.isLoading.value)
        assertEquals(errorMessage, viewModel.error.value)
    }

    @Test
    fun `onSignupClick sets loading state during execution`() = runTest {
        // Given
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("testpass123")
        viewModel.onConfirmPasswordChange("testpass123")
        
        coEvery { signupUserUseCase(any(), any()) } coAnswers {
            delay(100)
            Result.success("user-id")
        }
        
        // When
        viewModel.onSignupClick()
        
        // Then - loading should be true before completion
        assertTrue(viewModel.isLoading.value)
        
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then - loading should be false after completion
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `onSignupClick trims whitespace from username`() = runTest {
        // Given
        val username = "  testuser  "
        val password = "testpass123"
        viewModel.onUsernameChange(username)
        viewModel.onPasswordChange(password)
        viewModel.onConfirmPasswordChange(password)
        
        coEvery { signupUserUseCase(username.trim(), password) } returns Result.success("user-id")
        
        // When
        viewModel.onSignupClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify { signupUserUseCase(username.trim(), password) }
    }

    @Test
    fun `onSignupClick with exactly 6 character password succeeds`() = runTest {
        // Given
        val username = "testuser"
        val password = "123456"
        viewModel.onUsernameChange(username)
        viewModel.onPasswordChange(password)
        viewModel.onConfirmPasswordChange(password)
        
        coEvery { signupUserUseCase(username, password) } returns Result.success("user-id")
        
        // When
        viewModel.onSignupClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertTrue(viewModel.signupSuccess.value)
        coVerify { signupUserUseCase(username, password) }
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

    @Test
    fun `passwords match validation is case sensitive`() {
        // Given
        viewModel.onUsernameChange("testuser")
        viewModel.onPasswordChange("Password123")
        viewModel.onConfirmPasswordChange("password123")
        
        // When
        viewModel.onSignupClick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals("Passwords do not match", viewModel.error.value)
    }
}
