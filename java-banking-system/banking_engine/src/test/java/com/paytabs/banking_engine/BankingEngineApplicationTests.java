package com.paytabs.banking_engine;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"banking.card.hmac-key=0123456789abcdef0123456789abcdef"
})
class BankingEngineApplicationTests {

	@Test
	void contextLoads() {
	}

}
