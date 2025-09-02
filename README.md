# Scala Dependency Injection Patterns Sample

このプロジェクトは、Scalaにおける様々なDependency Injection（依存性注入）パターンのサンプル実装を提供します。

## 実装されているDIパターン

### 1. Constructor Injection
最も一般的なDIパターンで、依存関係をコンストラクタで注入します。

**特徴:**
- 明示的で理解しやすい
- テストしやすい
- 依存関係が明確

**実装場所:** `patterns/ConstructorInjection.scala`

### 2. Trait-based DI
Scalaのtraitを使用してミックスインベースのDIを実現します。

**特徴:**
- Scalaらしいアプローチ
- 柔軟な組み合わせが可能
- コンパイル時の型安全性

**実装場所:** `patterns/TraitBasedDI.scala`

### 3. Reader Monad
関数型プログラミングのアプローチで、依存関係を環境として扱います。

**特徴:**
- 純粋関数として実装可能
- 操作の合成が容易
- モナディックな操作チェーン

**実装場所:** `patterns/ReaderMonadDI.scala`

## プロジェクト構造

```
src/
├── main/scala/com/example/di/
│   ├── models/
│   │   └── User.scala           # ドメインモデル
│   ├── services/
│   │   ├── DatabaseService.scala # データベースサービス
│   │   ├── EmailService.scala    # メールサービス
│   │   └── UserService.scala     # ユーザーサービス
│   ├── patterns/
│   │   ├── ConstructorInjection.scala # Constructor DIパターン
│   │   ├── TraitBasedDI.scala         # Trait-based DIパターン
│   │   └── ReaderMonadDI.scala        # Reader Monad DIパターン
│   └── Main.scala               # デモアプリケーション
└── test/scala/com/example/di/
    ├── ConstructorInjectionTest.scala # Constructor DIのテスト
    ├── TraitBasedDITest.scala         # Trait-based DIのテスト
    └── ReaderMonadDITest.scala        # Reader Monad DIのテスト
```

## 実行方法

### アプリケーションの実行
```bash
sbt run
```

### テストの実行
```bash
# 全テストを実行
sbt test

# 特定のテストクラスを実行
sbt "testOnly com.example.di.ConstructorInjectionTest"
sbt "testOnly com.example.di.TraitBasedDITest"
sbt "testOnly com.example.di.ReaderMonadDITest"
```

## 各パターンの使用例

### Constructor Injection
```scala
import com.example.di.patterns.ConstructorInjectionContainer
import com.example.di.models.CreateUserRequest

val userService = ConstructorInjectionContainer.createDefaultUserService()
val user = userService.registerUser(CreateUserRequest("John", "john@example.com"))
```

### Trait-based DI
```scala
import com.example.di.patterns.DevelopmentApp
import com.example.di.models.CreateUserRequest

val user = DevelopmentApp.userService.registerUser(
  CreateUserRequest("Jane", "jane@example.com")
)
```

### Reader Monad
```scala
import com.example.di.patterns.{ReaderDIApp, UserServiceReaderOps}
import com.example.di.models.CreateUserRequest

val userOperation = UserServiceReaderOps.registerUser(
  CreateUserRequest("Bob", "bob@example.com")
)
val user = ReaderDIApp.runInDevelopment(userOperation)
```

## 依存関係

- Scala 3.3.1
- Cats Core & Cats Effect (関数型プログラミング)
- ScalaTest (テスト)
- ScalaMock (モック)
- Logback (ログ)

## 各パターンの比較

| パターン | 学習コスト | 柔軟性 | テスト容易性 | Scalaらしさ |
|----------|------------|---------|--------------|-------------|
| Constructor Injection | 低 | 中 | 高 | 中 |
| Trait-based DI | 中 | 高 | 高 | 高 |
| Reader Monad | 高 | 高 | 高 | 高 |

## 推奨事項

- **シンプルなアプリケーション:** Constructor Injection
- **中〜大規模アプリケーション:** Trait-based DI
- **関数型プログラミング重視:** Reader Monad
- **テスト重視:** どのパターンでも良好なテスト容易性
