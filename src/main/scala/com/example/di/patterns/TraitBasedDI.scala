package com.example.di.patterns

import com.example.di.models.{User, CreateUserRequest}
import com.example.di.services.{DatabaseService, EmailService, UserService}

/**
 * Trait-based DI パターン
 * Scalaのtraitを使って依存関係を組み合わせる
 * ミックスインによる柔軟な組み合わせが可能
 */

// 依存関係を定義するtrait
trait DatabaseComponent {
  def databaseService: DatabaseService
}

trait EmailComponent {
  def emailService: EmailService
}

// UserServiceの実装をtraitとして定義
trait UserServiceComponent {
  this: DatabaseComponent with EmailComponent =>
  
  lazy val userService: UserService = new UserServiceImpl()
  
  private class UserServiceImpl extends UserService {
    override def getUserById(id: Long): Option[User] = {
      println(s"[Trait DI] Getting user by id: $id")
      databaseService.findUserById(id)
    }

    override def createUser(request: CreateUserRequest): User = {
      println(s"[Trait DI] Creating user: ${request.name}")
      databaseService.createUser(request)
    }

    override def getAllUsers(): List[User] = {
      println("[Trait DI] Getting all users")
      databaseService.findAllUsers()
    }

    override def registerUser(request: CreateUserRequest): User = {
      println(s"[Trait DI] Registering user: ${request.name}")
      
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
}

// 具体的な実装を提供するtrait
trait InMemoryDatabaseComponent extends DatabaseComponent {
  import com.example.di.services.InMemoryDatabaseService
  
  override lazy val databaseService: DatabaseService = new InMemoryDatabaseService()
}

trait ConsoleDatabaseComponent extends DatabaseComponent {
  import com.example.di.services.InMemoryDatabaseService
  
  override lazy val databaseService: DatabaseService = new InMemoryDatabaseService()
}

trait ConsoleEmailComponent extends EmailComponent {
  import com.example.di.services.ConsoleEmailService
  
  override lazy val emailService: EmailService = new ConsoleEmailService()
}

trait SmtpEmailComponent extends EmailComponent {
  import com.example.di.services.SmtpEmailService
  
  override lazy val emailService: EmailService = new SmtpEmailService()
}

trait MockDatabaseComponent extends DatabaseComponent {
  import com.example.di.services.MockDatabaseService
  
  override lazy val databaseService: DatabaseService = new MockDatabaseService()
}

trait MockEmailComponent extends EmailComponent {
  import com.example.di.services.MockEmailService
  
  override lazy val emailService: EmailService = new MockEmailService()
}

// 実際のアプリケーション構成
object ProductionApp extends UserServiceComponent
  with InMemoryDatabaseComponent
  with SmtpEmailComponent

object DevelopmentApp extends UserServiceComponent
  with InMemoryDatabaseComponent
  with ConsoleEmailComponent

object TestApp extends UserServiceComponent
  with MockDatabaseComponent
  with MockEmailComponent

// より柔軟な構成を可能にするファクトリパターン
class TraitBasedDIFactory {
  def createProductionApp(): UserServiceComponent with InMemoryDatabaseComponent with SmtpEmailComponent = {
    new UserServiceComponent with InMemoryDatabaseComponent with SmtpEmailComponent {}
  }
  
  def createDevelopmentApp(): UserServiceComponent with InMemoryDatabaseComponent with ConsoleEmailComponent = {
    new UserServiceComponent with InMemoryDatabaseComponent with ConsoleEmailComponent {}
  }
  
  def createTestApp(): UserServiceComponent with MockDatabaseComponent with MockEmailComponent = {
    new UserServiceComponent with MockDatabaseComponent with MockEmailComponent {}
  }
}
