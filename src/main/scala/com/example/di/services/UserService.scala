package com.example.di.services

import com.example.di.models.{User, CreateUserRequest}

// ユーザー関連操作のインターフェース
trait UserService {
  def getUserById(id: Long): Option[User]
  def createUser(request: CreateUserRequest): User
  def getAllUsers(): List[User]
  def registerUser(request: CreateUserRequest): User
}
