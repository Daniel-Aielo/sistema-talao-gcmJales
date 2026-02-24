package com.demo.MVPGCM;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Teste de contexto - desabilitado porque requer configuracao completa
 * incluindo banco de dados e inicializadores.
 * Execute manualmente em ambiente com PostgreSQL configurado.
 */
@SpringBootTest
@Disabled("Requer ambiente completo com PostgreSQL")
class MvpgcmApplicationTests {

	@Test
	void contextLoads() {
	}

}
