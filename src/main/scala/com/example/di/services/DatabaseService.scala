package com.example.di.services

import com.example.di.models.{User, CreateUserRequest}

// データベース操作のインターフェース
trait DatabaseService {
  def findUserById(id: Long): Option[User]
  def createUser(request: CreateUserRequest): User
  def findAllUsers(): List[User]
}

// インメモリ実装
class InMemoryDatabaseService extends DatabaseService {
  private var users: Map[Long, User] = Map(
    1L -> User(1L, "John Doe", "john@example.com"),
    2L -> User(2L, "Jane Smith", "jane@example.com")
  )
  private var nextId: Long = 3L

  override def findUserById(id: Long): Option[User] = {
    println(s"[DB] Finding user with id: $id")
    users.get(id)
  }

  override def createUser(request: CreateUserRequest): User = {
    val user = User(nextId, request.name, request.email)
    users = users + (nextId -> user)
    nextId += 1
    println(s"[DB] Created user: $user")
    user
  }

  override def findAllUsers(): List[User] = {
    println("[DB] Finding all users")
    users.values.toList
  }
}

// モック実装（テスト用）
class MockDatabaseService extends DatabaseService {
  override def findUserById(id: Long): Option[User] = {
    println(s"[MOCK DB] Finding user with id: $id")
    Some(User(id, s"Mock User $id", s"mock$id@example.com"))
  }

  override def createUser(request: CreateUserRequest): User = {
    val user = User(999L, request.name, request.email)
    println(s"[MOCK DB] Created user: $user")
    user
  }

  override def findAllUsers(): List[User] = {
    println("[MOCK DB] Finding all users")
    List(
      User(1L, "Mock User 1", "mock1@example.com"),
      User(2L, "Mock User 2", "mock2@example.com")
    )
  }
}
