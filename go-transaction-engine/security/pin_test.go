package security

import "testing"

func TestHashPIN(t *testing.T) {
	hash := HashPIN("1234")

	expected := "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4"

	if hash != expected {
		t.Errorf("Expected %s, got %s", expected, hash)
	}
}

func TestVerifyPIN(t *testing.T) {
	hash := HashPIN("1234")

	if !VerifyPIN("1234", hash) {
		t.Error("Correct PIN should be accepted")
	}

	if VerifyPIN("9999", hash) {
		t.Error("Incorrect PIN should be rejected")
	}
}
