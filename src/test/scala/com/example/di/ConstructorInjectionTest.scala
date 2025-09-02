package com.example.di

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import com.example.di.models.{User, CreateUserRequest}
import com.example.di.patterns.ConstructorInjectionContainer
import com.example.di.services.{MockDatabaseService, MockEmailService}

class ConstructorInjectionTest extends AnyFlatSpec with Matchers {
  
  "ConstructorInjectionUserService" should "create user successfully" in {
    // Given
    val userService = ConstructorInjectionContainer.createTestUserService()
    val request = CreateUserRequest("Test User", "test@example.com")
    
    // When
    val result = userService.createUser(request)
    
    // Then
    result.name shouldEqual "Test User"
    result.email shouldEqual "test@example.com"
  }
  
  it should "get user by id" in {
    // Given
    val userService = ConstructorInjectionContainer.createTestUserService()
    
    // When
    val result = userService.getUserById(1L)
    
    // Then
    result shouldBe defined
    result.get.id shouldEqual 1L
  }
  
  it should "register user and send emails" in {
    // Given
    val mockDb = new MockDatabaseService()
    val mockEmail = new MockEmailService()
    val userService = ConstructorInjectionContainer.createUserService(mockDb, mockEmail)
    val request = CreateUserRequest("New User", "new@example.com")
    
    // When
    val result = userService.registerUser(request)
    
    // Then
    result.name shouldEqual "New User"
    result.email shouldEqual "new@example.com"
    
    // メールが送信されたことを確認
    mockEmail.sentEmails should have length 2
    mockEmail.sentEmails.head._1.email shouldEqual "new@example.com"
    mockEmail.sentEmails.head._2 shouldEqual "Welcome"
  }
  
  it should "get all users" in {
    // Given
    val userService = ConstructorInjectionContainer.createTestUserService()
    
    // When
    val result = userService.getAllUsers()
    
    // Then
    result should not be empty
    result should have length 2
  }
}
