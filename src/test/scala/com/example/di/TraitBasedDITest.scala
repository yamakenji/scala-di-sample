package com.example.di

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import com.example.di.models.{User, CreateUserRequest}
import com.example.di.patterns.*

class TraitBasedDITest extends AnyFlatSpec with Matchers {
  
  "TraitBasedDI" should "work with test configuration" in {
    // Given
    val request = CreateUserRequest("Test User", "test@example.com")
    
    // When
    val result = TestApp.userService.createUser(request)
    
    // Then
    result.name shouldEqual "Test User"
    result.email shouldEqual "test@example.com"
  }
  
  it should "allow flexible configuration mixing" in {
    // Given - カスタム構成でアプリを作成
    val customApp = new UserServiceComponent with MockDatabaseComponent with ConsoleEmailComponent {}
    val request = CreateUserRequest("Custom User", "custom@example.com")
    
    // When
    val result = customApp.userService.registerUser(request)
    
    // Then
    result.name shouldEqual "Custom User"
    result.id shouldEqual 999L // MockDatabaseService の特徴
  }
  
  it should "work with factory pattern" in {
    // Given
    val factory = new TraitBasedDIFactory()
    val app = factory.createTestApp()
    val request = CreateUserRequest("Factory User", "factory@example.com")
    
    // When
    val result = app.userService.createUser(request)
    
    // Then
    result.name shouldEqual "Factory User"
  }
  
  "Different environments" should "use different implementations" in {
    // Given
    val request = CreateUserRequest("Multi Env User", "multienv@example.com")
    
    // When & Then
    val prodUser = ProductionApp.userService.createUser(request)
    val devUser = DevelopmentApp.userService.createUser(request)
    val testUser = TestApp.userService.createUser(request)
    
    // 全て同じユーザー情報だが、異なる実装を使用
    prodUser.name shouldEqual request.name
    devUser.name shouldEqual request.name
    testUser.name shouldEqual request.name
    
    // TestAppのMockServiceは固定IDを返す
    testUser.id shouldEqual 999L
  }
}
