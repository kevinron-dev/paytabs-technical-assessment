package security

import (
	"crypto/sha256"
	"crypto/subtle"
	"encoding/hex"
)

func HashPIN(pin string) string {
	hash := sha256.Sum256([]byte(pin))
	return hex.EncodeToString(hash[:])
}

func VerifyPIN(pin string, storedHash string) bool {
	providedHash := HashPIN(pin)

	return subtle.ConstantTimeCompare(
		[]byte(providedHash),
		[]byte(storedHash),
	) == 1
}
