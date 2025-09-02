package com.example.di.patterns

import com.example.di.models.{User, CreateUserRequest}
import com.example.di.services.{DatabaseService, EmailService, UserService}

/**
 * Constructor Injection パターン
 * 依存関係をコンストラクタで注入する最も一般的なDIパターン
 */
class ConstructorInjectionUserService(
  private val databaseService: DatabaseService,
  private val emailService: EmailService
) extends UserService {

  override def getUserById(id: Long): Option[User] = {
    println(s"[Constructor DI] Getting user by id: $id")
    databaseService.findUserById(id)
  }

  override def createUser(request: CreateUserRequest): User = {
    println(s"[Constructor DI] Creating user: ${request.name}")
    databaseService.createUser(request)
  }

  override def getAllUsers(): List[User] = {
    println("[Constructor DI] Getting all users")
    databaseService.findAllUsers()
  }

  override def registerUser(request: CreateUserRequest): User = {
    println(s"[Constructor DI] Registering user: ${request.name}")
    
    // ユーザーを作成
    val user = databaseService.createUser(request)
    
    // ウェルカムメールを送信
    emailService.sendWelcomeEmail(user)
    
    // 管理者に通知
    emailService.sendNotification(
      User(0L, "Admin", "admin@example.com"), 
      s"New user registered: ${user.name}"
    )
    
    user
  }
}

/**
 * DIコンテナのシンプルな実装
 * 依存関係の構築と管理を行う
 */
object ConstructorInjectionContainer {
  // サービスのインスタンスを作成
  def createUserService(
    databaseService: DatabaseService,
    emailService: EmailService
  ): UserService = {
    new ConstructorInjectionUserService(databaseService, emailService)
  }
  
  // デフォルト設定でのサービス作成
  def createDefaultUserService(): UserService = {
    import com.example.di.services.{InMemoryDatabaseService, ConsoleEmailService}
    
    val dbService = new InMemoryDatabaseService()
    val emailService = new ConsoleEmailService()
    
    createUserService(dbService, emailService)
  }
  
  // テスト用設定でのサービス作成
  def createTestUserService(): UserService = {
    import com.example.di.services.{MockDatabaseService, MockEmailService}
    
    val dbService = new MockDatabaseService()
    val emailService = new MockEmailService()
    
    createUserService(dbService, emailService)
  }
}
