package uk.ac.mmu.game;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "game.menu.enabled=false")
class GameApplicationTests {

	@Test
	void contextLoads() {
	}

}
