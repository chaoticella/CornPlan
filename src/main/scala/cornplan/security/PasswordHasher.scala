package cornplan.security

import java.security.{MessageDigest, SecureRandom}
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {

  private val Iterations = 100000
  private val KeyLengthBits = 256
  private val SaltLengthBytes = 16
  private val TokenLengthBytes = 32
  private val Algorithm = "PBKDF2WithHmacSHA256"

  private val random = new SecureRandom()

  def hashPassword(password: String): String = {
    val salt = new Array[Byte](SaltLengthBytes)
    random.nextBytes(salt)
    val hash = pbkdf2(password, salt, Iterations)
    s"pbkdf2$$$Iterations$$${base64(salt)}$$${base64(hash)}"
  }

  def verifyPassword(password: String, storedHash: String): Boolean = {
    storedHash.split("\\$", -1).toList match {
      case "pbkdf2" :: iterationsText :: saltText :: hashText :: Nil =>
        scala.util.Try {
          val iterations = iterationsText.toInt
          val salt = Base64.getDecoder.decode(saltText)
          val expected = Base64.getDecoder.decode(hashText)
          val actual = pbkdf2(password, salt, iterations)
          MessageDigest.isEqual(expected, actual)
        }.getOrElse(false)
      case _ => false
    }
  }

  def generateSessionToken(): String = {
    val bytes = new Array[Byte](TokenLengthBytes)
    random.nextBytes(bytes)
    Base64.getUrlEncoder.withoutPadding().encodeToString(bytes)
  }

  def hashToken(token: String): String = {
    val digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes("UTF-8"))
    digest.map(b => f"${b & 0xff}%02x").mkString
  }

  private def pbkdf2(password: String, salt: Array[Byte], iterations: Int): Array[Byte] = {
    val spec = new PBEKeySpec(password.toCharArray, salt, iterations, KeyLengthBits)
    try {
      SecretKeyFactory.getInstance(Algorithm).generateSecret(spec).getEncoded
    } finally {
      spec.clearPassword()
    }
  }

  private def base64(bytes: Array[Byte]): String =
    Base64.getEncoder.encodeToString(bytes)
}
