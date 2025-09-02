package com.example.di

import com.example.di.models.CreateUserRequest
import com.example.di.patterns.*

/**
 * 各種DIパターンのデモンストレーション
 */
object Main extends App {
  
  println("=== Scala Dependency Injection Patterns Demo ===\n")
  
  val userRequest = CreateUserRequest("Alice Johnson", "alice@example.com")
  
  // 1. Constructor Injection パターン
  println("1. Constructor Injection Pattern:")
  println("-" * 40)
  
  val constructorService = ConstructorInjectionContainer.createDefaultUserService()
  val constructorUser = constructorService.registerUser(userRequest)
  println(s"Created user with Constructor DI: ${constructorUser.name}")
  
  val foundUser = constructorService.getUserById(constructorUser.id)
  println(s"Found user: $foundUser")
  println()
  
  // 2. Trait-based DI パターン
  println("2. Trait-based DI Pattern:")
  println("-" * 40)
  
  val traitUser = DevelopmentApp.userService.registerUser(
    CreateUserRequest("Bob Wilson", "bob@example.com")
  )
  println(s"Created user with Trait DI: ${traitUser.name}")
  
  val allUsers = DevelopmentApp.userService.getAllUsers()
  println(s"All users count: ${allUsers.length}")
  println()
  
  // 3. Reader Monad パターン
  println("3. Reader Monad Pattern:")
  println("-" * 40)
  
  import UserServiceReaderOps.*
  
  // シングル操作
  val readerUser = ReaderDIApp.runInDevelopment(
    registerUser(CreateUserRequest("Charlie Brown", "charlie@example.com"))
  )
  println(s"Created user with Reader DI: ${readerUser.name}")
  
  // 複合操作
  val allUsersReader = ReaderDIApp.runInDevelopment(getAllUsers())
  println(s"All users from Reader DI: ${allUsersReader.length}")
  
  // 高度な操作：全ユーザーに通知
  val notificationResults = ReaderDIApp.runInDevelopment(
    notifyAllUsers("System maintenance scheduled for tonight")
  )
  println(s"Notification sent to ${notificationResults.count(identity)} users")
  println()
  
  // 4. 各パターンの比較
  println("4. Pattern Comparison:")
  println("-" * 40)
  
  println("Constructor Injection:")
  println("  - 最も一般的で理解しやすい")
  println("  - 明示的な依存関係")
  println("  - テストしやすい")
  
  println("\nTrait-based DI:")
  println("  - Scalaらしい approach")
  println("  - ミックスインによる柔軟な組み合わせ")
  println("  - コンパイル時の型安全性")
  
  println("\nReader Monad:")
  println("  - 関数型プログラミングアプローチ")
  println("  - 操作の合成が容易")
  println("  - 純粋関数として実装可能")
  
  println("\n=== Demo Complete ===")
}
