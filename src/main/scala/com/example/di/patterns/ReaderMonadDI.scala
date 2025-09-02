package com.example.di.patterns

import cats.data.Reader
import cats.implicits.*
import com.example.di.models.{User, CreateUserRequest}
import com.example.di.services.{DatabaseService, EmailService}

/**
 * Reader Monad パターン
 * 関数型プログラミングアプローチによるDI
 * 依存関係を環境として扱い、Readerモナドで管理
 */

// 依存関係を含む環境
case class AppConfig(
  databaseService: DatabaseService,
  emailService: EmailService
)

// Reader型のエイリアス
type AppReader[A] = Reader[AppConfig, A]

object UserServiceReaderOps {
  
  // 基本的なデータベース操作
  def getUserById(id: Long): AppReader[Option[User]] = Reader { config =>
    println(s"[Reader DI] Getting user by id: $id")
    config.databaseService.findUserById(id)
  }
  
  def createUser(request: CreateUserRequest): AppReader[User] = Reader { config =>
    println(s"[Reader DI] Creating user: ${request.name}")
    config.databaseService.createUser(request)
  }
  
  def getAllUsers(): AppReader[List[User]] = Reader { config =>
    println("[Reader DI] Getting all users")
    config.databaseService.findAllUsers()
  }
  
  // メール送信操作
  def sendWelcomeEmail(user: User): AppReader[Boolean] = Reader { config =>
    println(s"[Reader DI] Sending welcome email to ${user.email}")
    config.emailService.sendWelcomeEmail(user)
  }
  
  def sendNotification(user: User, message: String): AppReader[Boolean] = Reader { config =>
    println(s"[Reader DI] Sending notification to ${user.email}")
    config.emailService.sendNotification(user, message)
  }
  
  // 複合操作: ユーザー登録（複数の操作を組み合わせ）
  def registerUser(request: CreateUserRequest): AppReader[User] = for {
    user <- createUser(request)
    _ <- sendWelcomeEmail(user)
    _ <- sendNotification(
      User(0L, "Admin", "admin@example.com"),
      s"New user registered: ${user.name}"
    )
  } yield user
  
  // より複雑な操作: ユーザー一覧の取得とメール送信
  def notifyAllUsers(message: String): AppReader[List[Boolean]] = for {
    users <- getAllUsers()
    results <- users.traverse(user => sendNotification(user, message))
  } yield results
  
  // 条件付き操作
  def getUserAndNotifyIfExists(id: Long, message: String): AppReader[Option[Boolean]] = for {
    userOpt <- getUserById(id)
    result <- userOpt match {
      case Some(user) => sendNotification(user, message).map(Some(_))
      case None => Reader(_ => Option.empty[Boolean])
    }
  } yield result
}

// 実行用のヘルパーオブジェクト
object ReaderDIApp {
  import com.example.di.services.*
  
  // 本番環境設定
  def productionConfig: AppConfig = AppConfig(
    databaseService = new InMemoryDatabaseService(),
    emailService = new SmtpEmailService()
  )
  
  // 開発環境設定
  def developmentConfig: AppConfig = AppConfig(
    databaseService = new InMemoryDatabaseService(),
    emailService = new ConsoleEmailService()
  )
  
  // テスト環境設定
  def testConfig: AppConfig = AppConfig(
    databaseService = new MockDatabaseService(),
    emailService = new MockEmailService()
  )
  
  // Reader操作を実行するヘルパーメソッド
  def runWithConfig[A](reader: AppReader[A], config: AppConfig): A = {
    reader.run(config)
  }
  
  // 特定の環境での実行
  def runInProduction[A](reader: AppReader[A]): A = runWithConfig(reader, productionConfig)
  def runInDevelopment[A](reader: AppReader[A]): A = runWithConfig(reader, developmentConfig)
  def runInTest[A](reader: AppReader[A]): A = runWithConfig(reader, testConfig)
}

/**
 * Reader Monadの高度な使用例
 * 設定の部分的な依存関係や条件付きロジックを示す
 */
object AdvancedReaderPatterns {
  
  // 設定から特定の依存関係のみを取得
  def withDatabase[A](f: DatabaseService => A): AppReader[A] = Reader { config =>
    f(config.databaseService)
  }
  
  def withEmail[A](f: EmailService => A): AppReader[A] = Reader { config =>
    f(config.emailService)
  }
  
  // 条件付きサービス選択
  def getUserWithFallback(primaryId: Long, fallbackId: Long): AppReader[Option[User]] = for {
    primaryUser <- UserServiceReaderOps.getUserById(primaryId)
    result <- primaryUser match {
      case Some(user) => Reader(_ => Some(user))
      case None => UserServiceReaderOps.getUserById(fallbackId)
    }
  } yield result
  
  // バッチ処理の例
  def processBatchUserRegistration(requests: List[CreateUserRequest]): AppReader[List[User]] = {
    requests.traverse(UserServiceReaderOps.registerUser)
  }
}
