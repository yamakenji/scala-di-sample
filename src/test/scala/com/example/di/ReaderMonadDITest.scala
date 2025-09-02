package com.example.di

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import cats.data.Reader
import com.example.di.models.{User, CreateUserRequest}
import com.example.di.patterns.{ReaderDIApp, UserServiceReaderOps, AdvancedReaderPatterns, AppConfig}
import com.example.di.services.{MockDatabaseService, MockEmailService}

class ReaderMonadDITest extends AnyFlatSpec with Matchers {
  
  import UserServiceReaderOps.*
  
  val testConfig = AppConfig(
    databaseService = new MockDatabaseService(),
    emailService = new MockEmailService()
  )
  
  "Reader Monad DI" should "create user successfully" in {
    // Given
    val request = CreateUserRequest("Reader User", "reader@example.com")
    val userReader = createUser(request)
    
    // When
    val result = userReader.run(testConfig)
    
    // Then
    result.name shouldEqual "Reader User"
    result.email shouldEqual "reader@example.com"
    result.id shouldEqual 999L // MockDatabaseService の特徴
  }
  
  it should "get user by id" in {
    // Given
    val userReader = getUserById(1L)
    
    // When
    val result = userReader.run(testConfig)
    
    // Then
    result shouldBe defined
    result.get.id shouldEqual 1L
    result.get.name shouldEqual "Mock User 1"
  }
  
  it should "compose operations using for-comprehension" in {
    // Given
    val request = CreateUserRequest("Composed User", "composed@example.com")
    val composedOperation = for {
      user <- createUser(request)
      _ <- sendWelcomeEmail(user)
      allUsers <- getAllUsers()
    } yield (user, allUsers)
    
    // When
    val (createdUser, allUsers) = composedOperation.run(testConfig)
    
    // Then
    createdUser.name shouldEqual "Composed User"
    allUsers should have length 2
  }
  
  it should "register user and send notifications" in {
    // Given
    val mockEmail = new MockEmailService()
    val config = testConfig.copy(emailService = mockEmail)
    val request = CreateUserRequest("Registered User", "registered@example.com")
    
    // When
    val result = registerUser(request).run(config)
    
    // Then
    result.name shouldEqual "Registered User"
    mockEmail.sentEmails should have length 2
    
    // Welcome email
    mockEmail.sentEmails.head._1.email shouldEqual "registered@example.com"
    mockEmail.sentEmails.head._2 shouldEqual "Welcome"
    
    // Admin notification
    mockEmail.sentEmails(1)._1.email shouldEqual "admin@example.com"
    mockEmail.sentEmails(1)._2 should include("New user registered")
  }
  
  it should "notify all users" in {
    // Given
    val message = "Test notification"
    val notifyOperation = notifyAllUsers(message)
    
    // When
    val results = notifyOperation.run(testConfig)
    
    // Then
    results should have length 2
    results.forall(identity) shouldBe true
  }
  
  "Advanced Reader patterns" should "handle fallback logic" in {
    // Given
    val fallbackOperation = AdvancedReaderPatterns.getUserWithFallback(999L, 1L)
    
    // When
    val result = fallbackOperation.run(testConfig)
    
    // Then
    result shouldBe defined
    result.get.id shouldEqual 999L // MockService returns user with requested ID
  }
  
  it should "process batch operations" in {
    // Given
    val requests = List(
      CreateUserRequest("Batch User 1", "batch1@example.com"),
      CreateUserRequest("Batch User 2", "batch2@example.com"),
      CreateUserRequest("Batch User 3", "batch3@example.com")
    )
    val batchOperation = AdvancedReaderPatterns.processBatchUserRegistration(requests)
    
    // When
    val results = batchOperation.run(testConfig)
    
    // Then
    results should have length 3
    results.map(_.name) shouldEqual List("Batch User 1", "Batch User 2", "Batch User 3")
  }
  
  "ReaderDIApp helpers" should "run with different configurations" in {
    // Given
    val request = CreateUserRequest("Config User", "config@example.com")
    val userReader = createUser(request)
    
    // When & Then
    val testResult = ReaderDIApp.runInTest(userReader)
    val devResult = ReaderDIApp.runInDevelopment(userReader)
    
    testResult.name shouldEqual "Config User"
    devResult.name shouldEqual "Config User"
    
    // 異なる設定により異なるIDが生成される可能性
    testResult.id shouldEqual 999L // Mock implementation
    devResult.id should be > 0L // InMemory implementation
  }
}
